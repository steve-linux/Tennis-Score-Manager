// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import com.tennis.scoremanager.wear.WatchProtocol.Update
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchStrokesTest {
    private val still = ImuSample(0f, 0f, 1f, 0f, 0f, 0f)

    /** Un colpo finto: [n] campioni di rotazione sull'asse scelto, con la punta in mezzo e un'accelerazione forte. */
    private fun swing(d: StrokeDetector, axis: Int, peak: Float, accel: Float = 4f, n: Int = 20): StrokeSwing? {
        var out: StrokeSwing? = null
        for (i in 0 until n) {
            val g = peak * (1f - kotlin.math.abs(i - n / 2f) / (n / 2f)) + 450f
            val a = if (i == n / 2) accel else 1f
            val s = when (axis) {
                0 -> ImuSample(0f, 0f, a, g, 0f, 0f)
                1 -> ImuSample(a, 0f, 0f, 0f, g, 0f)
                else -> ImuSample(0f, a, 0f, 0f, 0f, -g)
            }
            d.push(s)?.let { out = it }
        }
        // Dopo il colpo la pausa del firmware (50 campioni dopo la finestra): il prossimo colpo deve arrivare dopo.
        repeat(120) { d.push(still)?.let { out = it } }
        return out
    }

    @Test fun detectorLikeTheFirmware() {
        val d = StrokeDetector()
        // Serve prima la storia della finestra (60 campioni): un colpo subito non conta.
        assertNull(swing(d, 0, 1500f))
        repeat(60) { d.push(still) }
        val sw = assertNotNullAndGet(swing(d, 0, 1500f))
        assertEquals(1950f, sw.peakGyro, 1f)
        assertEquals(4f, sw.peakAccel, 0.01f)
        assertEquals(FEATURE_COUNT, sw.features.size)
        assertEquals(0.5f, sw.features[9], 0.01f)  // 4 g in unità di 8 g
        // Polso che ruota senza un colpo vero (sotto 2,5 g): niente.
        assertNull(swing(d, 0, 1500f, accel = 1.5f))
    }

    @Test fun classifierLearnsFromTheWearer() {
        val d = StrokeDetector()
        repeat(60) { d.push(still) }
        val c = StrokeClassifier()
        assertFalse(c.ready)
        repeat(4) { k -> c.add(STROKE_FOREHAND, swing(d, 0, 1400f + k * 50)!!.features) }
        assertFalse(c.ready)  // un colpo solo non basta
        repeat(4) { k -> c.add(STROKE_BACKHAND, swing(d, 2, 1400f + k * 50)!!.features) }
        assertTrue(c.ready)
        assertEquals(listOf(4, 4, 0, 0), c.counts())
        assertEquals(STROKE_FOREHAND, c.classify(swing(d, 0, 1480f)!!.features).stroke)
        assertEquals(STROKE_BACKHAND, c.classify(swing(d, 2, 1480f)!!.features).stroke)
        // Un movimento diverso da tutti gli esempi resta sconosciuto.
        assertEquals(STROKE_UNKNOWN, c.classify(swing(d, 1, 1480f)!!.features).stroke)

        // Salvati e riletti uguali (stesso formato del firmware), poi annulla e cancella.
        val copy = StrokeClassifier()
        assertTrue(copy.deserialize(c.serialize()))
        assertEquals(c.counts(), copy.counts())
        assertTrue(copy.removeLast())
        assertEquals(listOf(4, 3, 0, 0), copy.counts())
        copy.clear(STROKE_FOREHAND)
        assertEquals(listOf(0, 3, 0, 0), copy.counts())
        assertFalse(StrokeClassifier().deserialize(byteArrayOf(1, 2, 3)))
    }

    @Test fun atMostTwentyPerStroke() {
        val c = StrokeClassifier()
        repeat(25) { c.add(STROKE_SERVE, FloatArray(FEATURE_COUNT) { it.toFloat() }) }
        assertEquals(StrokeClassifier.MAX_PER_CLASS, c.count(STROKE_SERVE))
    }

    @Test fun strokeMessages() {
        assertEquals(Update.Calibrate(2), WatchProtocol.parse("C|2"))
        assertEquals(Update.Calibrate(null), WatchProtocol.parse("C|"))
        assertEquals(Update.UndoExample, WatchProtocol.parse("U|"))
        assertEquals(Update.ClearExamples(1), WatchProtocol.parse("X|1"))
        assertNull(WatchProtocol.parse("X|9"))
        // CONFIG come lo legge il telefono, e quello che il telefono scrive
        assertEquals(
            "fw=2.5;dev=wear;bri=100;pt=3;vol=0;flip=0;pair=30;lost=180;idle=30;sw=1;swd=0;swc=5,3,0,0;cal=-1",
            WatchProtocol.config(true, false, listOf(5, 3, 0, 0), -1),
        )
        assertEquals(true to false, WatchProtocol.parseConfig("name=X;bri=20;pt=3;sw=1;swd=0"))
        assertEquals(null to null, WatchProtocol.parseConfig("lang=it"))
        // STROKE come il firmware 2.4: indice, colpo, %, °/s, centesimi di g, id di accensione
        val b = WatchProtocol.stroke(258, StrokeClassifier.Result(STROKE_BACKHAND, 0.83f, 0.4f), StrokeSwing(1234f, 3.5f, FloatArray(FEATURE_COUNT)), 0x12345678)
        assertArrayEquals(byteArrayOf(2, 1, 1, 83, 0xD2.toByte(), 0x04, 0x5E, 0x01, 0x78, 0x56, 0x34, 0x12), b)
    }

    private fun assertNotNullAndGet(s: StrokeSwing?): StrokeSwing { assertNotNull(s); return s!! }
}
