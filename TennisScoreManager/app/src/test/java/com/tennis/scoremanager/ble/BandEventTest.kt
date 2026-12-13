// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BandEventTest {

    private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

    @Test
    fun parseOldAndNewEvents() {
        // firmware prima della 2.0: solo tipo e sequenza
        val v1 = BandProtocol.parseEvent(bytes(1, 7))!!
        assertEquals(RawBandEvent(1, 7, null, null, 0), v1)
        // firmware 2.0-2.2: terzo byte = motivo dello spegnimento
        val v2 = BandProtocol.parseEvent(bytes(3, 200, 4))!!
        assertEquals(BandProtocol.EVT_POWER_OFF, v2.type)
        assertEquals(4, v2.extra)
        assertNull(v2.boot)
        // firmware 2.3: id di accensione little endian ed età in decimi di secondo
        val v3 = BandProtocol.parseEvent(bytes(2, 255, 0, 0x78, 0x56, 0x34, 0xF2, 63))!!
        assertEquals(BandProtocol.EVT_UNDO, v3.type)
        assertEquals(255, v3.seq)
        assertEquals(0xF2345678L, v3.boot)
        assertEquals(6_300, v3.ageMs)
        assertNull(BandProtocol.parseEvent(bytes(1)))
    }

    @Test
    fun watchNamesAndPointToTheOther() {
        assertEquals("N|ROSSI|BIANCHI / NERI", BandProtocol.names("Rossi", "Bianchi / Neri"))
        // niente '|' che spezzerebbe i campi, accenti tolti, nomi corti per lo schermo tondo
        assertEquals("N|DELL'ARCO/L|NICOLO", BandProtocol.names("Dell'Arco|L", "Nicolò"))
        assertEquals("N|ABCDEFGHIJKLMN|X", BandProtocol.names("abcdefghijklmnopq", "x"))
        assertEquals(5, BandProtocol.EVT_POINT_OTHER)
        assertEquals("T|C|90", BandProtocol.timer('C', 90))
        assertEquals("R|6-4 3-6 7-6(5)|1|84", BandProtocol.result("6-4 3-6 7-6(5)", true, 84))
        assertEquals("R|W.O.|0|0", BandProtocol.result("w.o.", null, 0))
        assertEquals("W|S|SERVIZIO|12|20|20|0", BandProtocol.training(false, "Servizio", 12, 20, 20, false))
        assertEquals("W|L||3|5|14|1", BandProtocol.training(true, "", 3, 5, 14, true))
        assertEquals("W|", BandProtocol.TRAINING_OFF)
        assertEquals("F|R|245|3|75|0|178", BandProtocol.workout('R', 245, 3, 75, 0, 178))
        assertEquals("F|", BandProtocol.WORKOUT_OFF)
    }

    @Test
    fun helloAndAckMessages() {
        assertEquals("H|1", BandProtocol.HELLO)
        assertEquals("K|0", BandProtocol.ack(0))
        assertEquals("K|255", BandProtocol.ack(255))
        // il firmware li riconosce dal secondo carattere e dalla lunghezza (2-6)
        assertTrue(BandProtocol.ack(255).length in 2..6 && BandProtocol.ack(255)[1] == '|')
    }

    @Test
    fun resentEventIsAppliedOnce() {
        val d = EventDedupe()
        val boot = 0xCAFEL
        assertTrue(d.firstTime("AA", boot, 5, 1_000))
        // rimandato dopo una riconnessione: già visto
        assertFalse(d.firstTime("AA", boot, 5, 7_000))
        // il seguente è nuovo
        assertTrue(d.firstTime("AA", boot, 6, 7_100))
        // stessa sequenza, ma il braccialetto è stato riacceso: è un altro tasto
        assertTrue(d.firstTime("AA", 0xBEEFL, 5, 7_200))
        // stessa sequenza e accensione, ma dall'altro braccialetto
        assertTrue(d.firstTime("BB", boot, 5, 7_300))
    }

    @Test
    fun dedupeWindowLetsTheSequenceWrap() {
        val d = EventDedupe(windowMs = 30_000)
        assertTrue(d.firstTime("AA", 1L, 9, 0))
        assertFalse(d.firstTime("AA", 1L, 9, 29_000))
        // dopo 256 tasti la sequenza torna a 9: fuori dalla finestra vale di nuovo
        assertTrue(d.firstTime("AA", 1L, 9, 61_000))
    }

    @Test
    fun scanThrottleKeepsUnderAndroidLimit() {
        val t = ScanThrottle(maxStarts = 4, windowMs = 30_000)
        for (i in 0 until 4) {
            assertEquals(0, t.delayBeforeStart(i * 1_000L))
            t.recordStart(i * 1_000L)
        }
        // quinto avvio a 4 s: si aspetta che il primo (a 0 s) esca dalla finestra, più un margine
        assertEquals(26_500, t.delayBeforeStart(4_000))
        // passato quel tempo si riparte subito
        assertEquals(0, t.delayBeforeStart(30_000))
    }
}
