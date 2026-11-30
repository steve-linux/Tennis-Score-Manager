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
}
