// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IcsCalendarTest {
    // 1 dicembre 2026, 17:00 UTC.
    private val start = 1796144400000L

    @Test
    fun anEventHasUtcTimesAndEscapedText() {
        val ics = IcsCalendar.build(
            listOf(IcsCalendar.Event("l1", start, start + 3_600_000L, "Lezione: Rossi, Bianchi", "Campo 2; coperto", "riga 1\nriga 2")),
            "Lezioni", now = start,
        )
        assertTrue(ics.startsWith("BEGIN:VCALENDAR\r\n"))
        assertTrue(ics.endsWith("END:VCALENDAR\r\n"))
        assertTrue("DTSTART:20261201T170000Z" in ics)
        assertTrue("DTEND:20261201T180000Z" in ics)
        assertTrue("UID:l1@tennis-score-manager" in ics)
        assertTrue("SUMMARY:Lezione: Rossi\\, Bianchi" in ics)
        assertTrue("LOCATION:Campo 2\\; coperto" in ics)
        assertTrue("DESCRIPTION:riga 1\\nriga 2" in ics)
        assertEquals(1, Regex("BEGIN:VEVENT").findAll(ics).count())
    }

    @Test
    fun longLinesAreFoldedAt75Bytes() {
        val ics = IcsCalendar.build(listOf(IcsCalendar.Event("x", start, start, "è".repeat(80))), "C", now = start)
        for (line in ics.split("\r\n")) assertTrue(line, line.toByteArray(Charsets.UTF_8).size <= 75)
        // Ricucendo le righe si ritrova il titolo intero.
        assertTrue("SUMMARY:" + "è".repeat(80) in ics.replace("\r\n ", ""))
    }

    @Test
    fun anEventWithoutLengthLastsAtLeastOneMinute() {
        val ics = IcsCalendar.build(listOf(IcsCalendar.Event("x", start, start, "T")), "C", now = start)
        assertTrue("DTEND:20261201T170100Z" in ics)
    }
}
