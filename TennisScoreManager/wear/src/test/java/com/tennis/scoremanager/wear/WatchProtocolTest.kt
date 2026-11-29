// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatchProtocolTest {
    @Test fun screensFromThePhone() {
        assertEquals(WatchProtocol.Screen("30  15", "ROSSI-BIANCHI", serving = true), WatchProtocol.parse("P|30|15|1|ROSSI-BIANCHI"))
        assertEquals(WatchProtocol.Screen("4-3", "SET 1-0 · CAMBIO CAMPO"), WatchProtocol.parse("G|4|3|1|0|CAMBIO CAMPO"))
        assertEquals("PALLA BREAK", WatchProtocol.parse("M|PALLA BREAK||3")!!.big)
        assertNull(WatchProtocol.parse("H|1"))
        assertNull(WatchProtocol.parse("P|30"))
    }

    @Test fun eventsLikeABand() {
        assertArrayEquals(byteArrayOf(1, 7), WatchProtocol.event(WatchProtocol.EVT_POINT, 7))
        assertArrayEquals(byteArrayOf(3, 8, 0), WatchProtocol.event(WatchProtocol.EVT_POWER_OFF, 8, WatchProtocol.OFF_KEY))
    }
}
