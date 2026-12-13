// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Inizio di un colpo come nel firmware dei braccialetti (TSM Arena, swing_detector e arenaSample in TSM_Band.ino):
 * il colpo comincia quando la rotazione supera [triggerDps]; dopo [waitMs] si mandano i picchi raccolti; poi per
 * [refractoryMs] niente (l'accompagnamento del colpo). Kotlin puro: i campioni arrivano da [WatchSwingSensor] o dai test.
 */
class SwingDetector(
    private val triggerDps: Float = 400f,
    private val waitMs: Long = 30,
    private val refractoryMs: Long = 500,
) {
    /** Picchi dei primi [afterMs] ms del colpo: rotazione in °/s, accelerazione in g. */
    data class Swing(val peakGyroDps: Int, val peakAccelG: Float, val afterMs: Int)

    private var startAt = -1L
    private var quietUntil = 0L
    private var peakGyro = 0f
    private var peakAcc = 0f

    /** Un campione ([tMs] orologio monotono): non null quando c'è un colpo da mandare. */
    fun sample(tMs: Long, gyroDps: Float, accelG: Float): Swing? {
        if (startAt < 0) {
            if (tMs < quietUntil || gyroDps < triggerDps) return null
            startAt = tMs
            peakGyro = gyroDps
            peakAcc = accelG
            return null
        }
        peakGyro = maxOf(peakGyro, gyroDps)
        peakAcc = maxOf(peakAcc, accelG)
        val after = tMs - startAt
        if (after < waitMs) return null
        startAt = -1
        quietUntil = tMs + refractoryMs
        return Swing(Math.round(peakGyro), peakAcc, after.coerceAtMost(255).toInt())
    }

    fun reset() {
        startAt = -1
        quietUntil = 0
    }

    companion object {
        /** Forza del colpo 0,15..1 come la calcola TSM Arena dal picco di rotazione. */
        fun strength(peakGyroDps: Int): Float = ((peakGyroDps - 400) / 1200f).coerceIn(0.15f, 1f)
    }
}

/**
 * Giroscopio e accelerometro dell'orologio a 100 Hz, solo quando servono (TSM Arena, riconoscimento dei colpi o
 * calibrazione): [onSwing] all'inizio di ogni colpo (Arena), [onStroke] a colpo finito, con le feature per il
 * riconoscimento (come il firmware 2.4).
 */
class WatchSwingSensor(
    context: Context,
    private val onSwing: (SwingDetector.Swing) -> Unit,
    private val onStroke: (StrokeSwing) -> Unit = {},
) : SensorEventListener {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val gyro: Sensor? = sensors?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accel: Sensor? = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val detector = SwingDetector()
    private val strokes = StrokeDetector()
    private var accelG = 1f
    /** Ultima accelerazione in g sui tre assi: ogni campione del giroscopio la porta con sé. */
    private var ax = 0f
    private var ay = 0f
    private var az = 1f
    private var on = false

    val available: Boolean get() = gyro != null

    fun start() {
        if (on || gyro == null) return
        on = true
        detector.reset()
        strokes.reset()
        // 100 Hz come il braccialetto: oltre i 200 Hz Android 12 chiede un permesso in più (HIGH_SAMPLING_RATE_SENSORS).
        runCatching {
            sensors?.registerListener(this, gyro, SAMPLE_US)
            accel?.let { sensors?.registerListener(this, it, SAMPLE_US) }
        }.onFailure { on = false }
    }

    fun stop() {
        if (!on) return
        on = false
        runCatching { sensors?.unregisterListener(this) }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val v = event.values
        val mag = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                accelG = mag / SensorManager.GRAVITY_EARTH
                ax = v[0] / SensorManager.GRAVITY_EARTH
                ay = v[1] / SensorManager.GRAVITY_EARTH
                az = v[2] / SensorManager.GRAVITY_EARTH
            }
            Sensor.TYPE_GYROSCOPE -> {
                // rad/s → °/s, come il braccialetto
                detector.sample(event.timestamp / 1_000_000, mag * DEG, accelG)?.let(onSwing)
                strokes.push(ImuSample(ax, ay, az, v[0] * DEG, v[1] * DEG, v[2] * DEG))?.let(onStroke)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private companion object {
        const val SAMPLE_US = 10_000
        const val DEG = 57.29578f
    }
}
