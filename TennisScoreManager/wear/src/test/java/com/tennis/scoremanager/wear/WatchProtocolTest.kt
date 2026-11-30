// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import com.tennis.scoremanager.wear.WatchProtocol.Update
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchProtocolTest {
    @Test fun messagesFromThePhone() {
        assertEquals(Update.Point("30", "15", true, "TIE-BREAK"), WatchProtocol.parse("P|30|15|1|TIE-BREAK"))
        assertEquals(Update.Point("AD", "40", false, ""), WatchProtocol.parse("P|AD|40|2|"))
        assertEquals(Update.Games(4, 3, 1, 0, "CAMBIO CAMPO"), WatchProtocol.parse("G|4|3|1|0|CAMBIO CAMPO"))
        assertEquals(Update.Message("PALLA BREAK", "", 3), WatchProtocol.parse("M|PALLA BREAK||3"))
        assertEquals(Update.Names("ROSSI", "BIANCHI / NERI"), WatchProtocol.parse("N|ROSSI|BIANCHI / NERI"))
        assertNull(WatchProtocol.parse("H|1"))
        assertNull(WatchProtocol.parse("P|30"))
        assertNull(WatchProtocol.parse("G|4|x|1|0|"))
    }

    @Test fun eventsLikeABand() {
        assertArrayEquals(byteArrayOf(1, 7), WatchProtocol.event(WatchProtocol.EVT_POINT, 7))
        assertArrayEquals(byteArrayOf(5, 9), WatchProtocol.event(WatchProtocol.EVT_POINT_OTHER, 9))
        assertArrayEquals(byteArrayOf(3, 8, 0), WatchProtocol.event(WatchProtocol.EVT_POWER_OFF, 8, WatchProtocol.OFF_KEY))
    }

    @Test fun scoreBuiltFromPieces() {
        val s = WatchScore()
        assertFalse(s.board.hasScore)
        s.apply(Update.Names("ROSSI", "BIANCHI"))
        assertNull(s.apply(Update.Point("40", "15", true, "")))
        assertEquals("40", s.board.myPoints)
        assertEquals(true, s.board.serving)

        // Primo game visto: non si sa chi l'ha vinto, ma lo schermo diventa verde col punteggio dei game.
        val f1 = s.apply(Update.Games(1, 0, 0, 0, ""))!!
        assertTrue(f1.game)
        assertEquals("1-0", f1.big)
        assertEquals(WatchScore.Winner.UNKNOWN, s.lastGameEnd.winner)
        assertEquals("0", s.board.myPoints)
        assertNull(s.board.serving)
        assertEquals("1-0", s.gamesLine("set"))

        s.apply(Update.Games(1, 1, 0, 0, "CAMBIO CAMPO"))
        assertEquals(WatchScore.Winner.THEM, s.lastGameEnd.winner)
        assertEquals("1-1 · CAMBIO CAMPO", s.gamesLine("set"))
        s.apply(Update.Point("15", "0", false, ""))
        assertEquals("1-1", s.gamesLine("set"))

        // Fine set: vince chi porta l'orologio, i game del set nuovo ripartono da 0-0.
        s.apply(Update.Games(6, 4, 1, 0, "SET 2"))
        assertEquals(WatchScore.GameEnd(WatchScore.Winner.ME, setEnded = true), s.lastGameEnd)
        assertEquals("0-0 · set 1-0 · SET 2", s.gamesLine("set"))
    }

    @Test fun linkedInTheMiddleOfTheMatch() {
        val s = WatchScore()
        s.apply(Update.Games(4, 3, 1, 0, ""))
        assertEquals(WatchScore.GameEnd(WatchScore.Winner.UNKNOWN, setEnded = false), s.lastGameEnd)
        assertEquals("4-3 · set 1-0", s.gamesLine("set"))
    }

    @Test fun messagesBecomeFlashes() {
        val s = WatchScore()
        val f = s.apply(Update.Message("GAME SET MATCH", "6-4 6-3", 15))!!
        assertFalse(f.game)
        assertEquals(15, f.seconds)
        assertEquals("GAME SET MATCH", f.title)
    }

    @Test fun timersResultAndHeart() {
        assertEquals(Update.Timer('C', 90), WatchProtocol.parse("T|C|90"))
        assertEquals(Update.Timer('S', 0), WatchProtocol.parse("T|S|0"))
        assertNull(WatchProtocol.parse("T|CC|90"))
        assertEquals(Update.Result("6-4 3-6 7-6(5)", true, 84), WatchProtocol.parse("R|6-4 3-6 7-6(5)|1|84"))
        assertEquals(Update.Result("W.O.", null, 0), WatchProtocol.parse("R|W.O.|0|0"))
        // Heart Rate Measurement come una fascia: flag contatto riconosciuto (0x04) e presente (0x02)
        assertArrayEquals(byteArrayOf(0x06, 132.toByte()), WatchProtocol.heart(132, true))
        assertArrayEquals(byteArrayOf(0x04, 0), WatchProtocol.heart(0, false))
    }

    @Test fun heartStatsAndTexts() {
        val h = HeartStats()
        assertNull(h.average)
        listOf(120, 140, 0, 300, 160).forEach(h::add)  // 0 e 300 non sono battiti
        assertEquals(140, h.average)
        assertEquals(160, h.max)
        h.reset()
        assertNull(h.average)
        assertEquals("52'", durationText(52))
        assertEquals("1h 04'", durationText(64))
        assertEquals("1:30", countdownText(90))
        assertEquals("0:09", countdownText(9))
    }

    @Test fun trainingFromThePhone() {
        assertEquals(Update.Training(false, "SERVIZIO", 12, 20, 20, false), WatchProtocol.parse("W|S|SERVIZIO|12|20|20|0"))
        assertEquals(Update.Training(true, "", 3, 5, 14, true), WatchProtocol.parse("W|L||3|5|14|1"))
        assertEquals(Update.TrainingOff, WatchProtocol.parse("W|"))
        assertEquals(Update.TrainingOff, WatchProtocol.parse("W|S|X|1"))
        assertNull(WatchProtocol.parse("W|S|SERVIZIO|a|20|20|0"))
    }

    @Test fun workoutFromThePhone() {
        assertEquals(Update.Workout('R', 245, 3, 75, 0, 178), WatchProtocol.parse("F|R|245|3|75|0|178"))
        assertEquals(Update.Workout('C', 1800, 5, 10, 60, 0), WatchProtocol.parse("F|C|1800|5|10|60|0"))
        assertEquals(Update.WorkoutOff, WatchProtocol.parse("F|"))
        assertNull(WatchProtocol.parse("F|R|x|3|75|0|178"))
        // Zone come il telefono: 50-60% = 1 ... oltre 90% = 5; sotto il 50% conta come 1
        assertEquals(1, heartZone(80, 178))
        assertEquals(3, heartZone(130, 178))
        assertEquals(5, heartZone(175, 178))
        assertNull(heartZone(130, 0))
        assertEquals("4:05", elapsedText(245))
        assertEquals("1:02:03", elapsedText(3723))
    }

    @Test fun arenaFromThePhone() {
        assertEquals(Update.Arena(true), WatchProtocol.parse("A|1"))
        assertEquals(Update.Arena(false), WatchProtocol.parse("A|0"))
        // SWING come il firmware 2.5: sequenza, °/s, centesimi di g, ms, id di accensione (little endian)
        val b = WatchProtocol.swing(7, SwingDetector.Swing(1234, 3.5f, 30), 0x12345678)
        assertArrayEquals(byteArrayOf(7, 0xD2.toByte(), 0x04, 0x5E, 0x01, 30, 0x78, 0x56, 0x34, 0x12), b)
    }

    @Test fun swingLikeTheFirmware() {
        val d = SwingDetector()
        // sotto i 400 °/s niente
        assertNull(d.sample(0, 300f, 1f))
        // soglia superata: si aspettano 30 ms raccogliendo i picchi
        assertNull(d.sample(10, 500f, 1.2f))
        assertNull(d.sample(20, 1300f, 3.1f))
        assertNull(d.sample(30, 900f, 2.0f))
        val sw = d.sample(40, 800f, 1.5f)!!
        assertEquals(1300, sw.peakGyroDps)
        assertEquals(3.1f, sw.peakAccelG, 0.001f)
        assertEquals(30, sw.afterMs)
        // l'accompagnamento del colpo (mezzo secondo) non conta
        assertNull(d.sample(100, 1500f, 2f))
        assertNull(d.sample(530, 1500f, 2f))
        // dopo sì
        assertNull(d.sample(600, 1500f, 2f))
        assertEquals(1500, d.sample(640, 1000f, 1f)!!.peakGyroDps)
        assertEquals(0.15f, SwingDetector.strength(300), 0.001f)
        assertEquals(1f, SwingDetector.strength(2000), 0.001f)
    }

    @Test fun watchFaceText() {
        assertEquals("30-15", ScoreComplication.shortText("30  15"))
        assertEquals("6-4 3-6", ScoreComplication.shortText("6-4 3-6"))
        assertEquals("12/20", ScoreComplication.shortText(" 12/20 "))
    }
}
