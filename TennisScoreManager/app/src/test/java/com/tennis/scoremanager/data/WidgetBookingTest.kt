// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later
package com.tennis.scoremanager.data

import com.tennis.scoremanager.widget.TsmWidget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Quale prenotazione mostra il widget: quella in corso resta fino alla fine. */
class WidgetBookingTest {
    private val now = 1_000_000L
    private val later = SeenBooking("dopo", now + 500, now + 900)

    @Test fun bookingInProgressComesBeforeTheNextOne() {
        val running = SeenBooking("ora", now - 100, now + 100)
        assertEquals(running, TsmWidget.nextBooking(listOf(later, running), now))
    }

    @Test fun finishedOrUnknownEndIsDropped() {
        assertEquals(later, TsmWidget.nextBooking(listOf(SeenBooking("finita", now - 200, now), SeenBooking("vecchia", now - 100), later), now))
        assertNull(TsmWidget.nextBooking(listOf(SeenBooking("vecchia", now - 100)), now))
    }
}
