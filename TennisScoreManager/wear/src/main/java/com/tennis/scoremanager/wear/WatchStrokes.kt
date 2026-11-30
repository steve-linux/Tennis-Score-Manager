// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.sqrt

/*
 * Riconoscimento dei colpi come nei braccialetti dal firmware 2.4: copia in Kotlin di swing_detector.* e
 * stroke_classifier.* (firmware/TSM_Band, a loro volta copiati da SwingSense). Tenere allineate le versioni: stesse
 * soglie, stesse feature, stesso k-NN. Gli esempi della calibrazione sono dell'orologio (gli assi del suo sensore non
 * sono quelli del braccialetto): si calibra dal telefono come un braccialetto. Kotlin puro, per i test.
 */

/** Un campione: accelerazione in g, rotazione in °/s. */
data class ImuSample(val ax: Float, val ay: Float, val az: Float, val gx: Float, val gy: Float, val gz: Float)

const val FEATURE_COUNT = 11

/** Colpi nello stesso ordine del firmware (BandProtocol.STROKE_* nel telefono). */
const val STROKE_FOREHAND = 0
const val STROKE_BACKHAND = 1
const val STROKE_SERVE = 2
const val STROKE_VOLLEY = 3
const val STROKE_COUNT = 4
const val STROKE_UNKNOWN = 0xFF

/** Un colpo finito: picco di rotazione (°/s), accelerazione massima (g) e le feature per il classificatore. */
class StrokeSwing(val peakGyro: Float, val peakAccel: Float, val features: FloatArray)

/**
 * Come swing::SwingDetector: il colpo comincia sopra [triggerDps], si segue il picco e, [postSamples] campioni
 * dopo, la finestra [picco - pre, picco + post] diventa un vettore di feature. Campioni a 100 Hz.
 */
class StrokeDetector(
    private val sampleRateHz: Float = 100f,
    private val triggerDps: Float = 400f,
    private val minPeakAccelG: Float = 2.5f,
    private val preSamples: Int = 60,
    private val postSamples: Int = 40,
    private val refractorySamples: Int = 50,
) {
    private val buf = arrayOfNulls<ImuSample>(BUF_SIZE)
    private var count = 0L
    private var inSwing = false
    private var peakIdx = 0L
    private var peakVal = 0f
    private var refractoryUntil = 0L

    fun reset() {
        count = 0; inSwing = false; peakIdx = 0; peakVal = 0f; refractoryUntil = 0
    }

    private fun at(i: Long) = buf[(i % BUF_SIZE).toInt()]!!

    /** Non null quando un colpo è completo (e abbastanza forte da essere un colpo vero). */
    fun push(s: ImuSample): StrokeSwing? {
        val idx = count++
        buf[(idx % BUF_SIZE).toInt()] = s
        val mag = norm(s.gx, s.gy, s.gz)
        if (!inSwing) {
            if (mag >= triggerDps && idx >= refractoryUntil && idx >= preSamples) {
                inSwing = true
                peakIdx = idx
                peakVal = mag
            }
            return null
        }
        if (mag > peakVal) {
            peakIdx = idx
            peakVal = mag
        }
        if (idx - peakIdx < postSamples) return null
        inSwing = false
        refractoryUntil = idx + refractorySamples
        val sw = features(peakIdx, peakVal)
        return if (sw.peakAccel >= minPeakAccelG) sw else null
    }

    // Feature come nel firmware (tutte attorno a ±1..3): postura media nei primi 200 ms (g), rotazione integrata per
    // asse (centinaia di gradi), rotazione al picco per asse (migliaia di °/s), accelerazione massima (unità di 8 g),
    // durata sopra metà soglia (unità di 0,5 s).
    private fun features(peak: Long, peakGyro: Float): StrokeSwing {
        val start = peak - preSamples
        val end = peak + postSamples
        val dt = 1f / sampleRateHz
        val postureSamples = (0.2f * sampleRateHz).toInt()
        var pax = 0f; var pay = 0f; var paz = 0f
        var rx = 0f; var ry = 0f; var rz = 0f
        var maxAcc = 0f
        var active = 0
        for (i in start..end) {
            val s = at(i)
            if (i - start < postureSamples) { pax += s.ax; pay += s.ay; paz += s.az }
            rx += s.gx * dt; ry += s.gy * dt; rz += s.gz * dt
            maxAcc = max(maxAcc, norm(s.ax, s.ay, s.az))
            if (norm(s.gx, s.gy, s.gz) > triggerDps * 0.5f) active++
        }
        val p = at(peak)
        return StrokeSwing(
            peakGyro, maxAcc,
            floatArrayOf(
                pax / postureSamples, pay / postureSamples, paz / postureSamples,
                rx / 100f, ry / 100f, rz / 100f,
                p.gx / 1000f, p.gy / 1000f, p.gz / 1000f,
                maxAcc / 8f,
                active / (0.5f * sampleRateHz),
            ),
        )
    }

    private companion object {
        const val BUF_SIZE = 128
        fun norm(x: Float, y: Float, z: Float) = sqrt(x * x + y * y + z * z)
    }
}

/**
 * Come swing::StrokeClassifier: k-NN (k = 3) sulle feature normalizzate, al massimo [MAX_PER_CLASS] esempi per colpo
 * (oltre si sostituisce il più vecchio), un colpo conta da [MIN_PER_CLASS] esempi, servono almeno due colpi; troppo
 * lontano da tutti gli esempi = sconosciuto.
 */
class StrokeClassifier {
    data class Result(val stroke: Int, val confidence: Float, val distance: Float)

    private class Example(val stroke: Int, val f: FloatArray)

    private val ex = mutableListOf<Example>()
    private val std = FloatArray(FEATURE_COUNT) { MIN_STD }

    fun add(stroke: Int, f: FloatArray) {
        if (stroke !in 0 until STROKE_COUNT || f.size != FEATURE_COUNT) return
        if (count(stroke) >= MAX_PER_CLASS) ex.removeAt(ex.indexOfFirst { it.stroke == stroke })
        ex += Example(stroke, f.copyOf())
        updateStats()
    }

    fun removeLast(): Boolean {
        if (ex.isEmpty()) return false
        ex.removeAt(ex.lastIndex)
        updateStats()
        return true
    }

    fun clear(stroke: Int) {
        ex.removeAll { it.stroke == stroke }
        updateStats()
    }

    fun count(stroke: Int): Int = ex.count { it.stroke == stroke }

    fun counts(): List<Int> = (0 until STROKE_COUNT).map(::count)

    val total: Int get() = ex.size

    val ready: Boolean get() = (0 until STROKE_COUNT).count { count(it) >= MIN_PER_CLASS } >= 2

    private fun updateStats() {
        val n = ex.size
        for (k in 0 until FEATURE_COUNT) {
            var sum = 0f; var sq = 0f
            for (e in ex) { sum += e.f[k]; sq += e.f[k] * e.f[k] }
            val v = if (n > 1) (sq - sum * sum / n) / (n - 1) else 0f
            std[k] = max(sqrt(max(v, 0f)), MIN_STD)
        }
    }

    /** Distanza RMS sulle feature normalizzate: 1 = in media una deviazione standard. */
    private fun distance(a: FloatArray, b: FloatArray): Float {
        var d = 0f
        for (k in 0 until FEATURE_COUNT) {
            val z = (a[k] - b[k]) / std[k]
            d += z * z
        }
        return sqrt(d / FEATURE_COUNT)
    }

    fun classify(f: FloatArray): Result {
        if (!ready) return Result(STROKE_UNKNOWN, 0f, Float.POSITIVE_INFINITY)
        val usable = BooleanArray(STROKE_COUNT) { count(it) >= MIN_PER_CLASS }
        val nearest = ex.filter { usable[it.stroke] }.map { it.stroke to distance(f, it.f) }.sortedBy { it.second }.take(K)
        val votes = FloatArray(STROKE_COUNT)
        var total = 0f
        for ((s, d) in nearest) {
            val w = 1f / (d + 0.1f)
            votes[s] += w
            total += w
        }
        var winner = 0
        for (s in 1 until STROKE_COUNT) if (votes[s] > votes[winner]) winner = s
        val best = nearest.first().second
        return Result(if (best <= REJECT_DISTANCE) winner else STROKE_UNKNOWN, votes[winner] / total, best)
    }

    /** Stesso formato del firmware ("SWS" 1, numero di esempi, poi colpo + 11 float little endian). */
    fun serialize(): ByteArray {
        val b = ByteBuffer.allocate(8 + ex.size * EXAMPLE_SIZE).order(ByteOrder.LITTLE_ENDIAN)
        b.put(MAGIC).putShort(ex.size.toShort()).putShort(0)
        for (e in ex) {
            b.put(e.stroke.toByte())
            e.f.forEach { b.putFloat(it) }
        }
        return b.array()
    }

    fun deserialize(bytes: ByteArray): Boolean {
        if (bytes.size < 8 || !bytes.copyOfRange(0, 4).contentEquals(MAGIC)) return false
        val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        b.position(4)
        val n = b.short.toInt() and 0xFFFF
        if (n > MAX_PER_CLASS * STROKE_COUNT || bytes.size < 8 + n * EXAMPLE_SIZE) return false
        b.position(8)
        val read = List(n) {
            val s = b.get().toInt() and 0xFF
            Example(s, FloatArray(FEATURE_COUNT) { b.float })
        }
        if (read.any { it.stroke >= STROKE_COUNT }) return false
        ex.clear()
        ex += read
        updateStats()
        return true
    }

    companion object {
        const val MAX_PER_CLASS = 20
        const val MIN_PER_CLASS = 3
        const val K = 3
        const val REJECT_DISTANCE = 0.9f
        private const val MIN_STD = 0.1f
        private const val EXAMPLE_SIZE = 1 + FEATURE_COUNT * 4
        private val MAGIC = byteArrayOf('S'.code.toByte(), 'W'.code.toByte(), 'S'.code.toByte(), 1)
    }
}
