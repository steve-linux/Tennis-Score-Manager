// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Un file di calendario (.ics, iCalendar RFC 5545) con lezioni o prenotazioni: lo si apre o lo si manda al calendario
 * del telefono (Google, Samsung, Outlook…). Ogni evento ha un [Event.uid] fisso, così importandolo di nuovo il
 * calendario aggiorna l'evento invece di farne una copia.
 */
object IcsCalendar {
    data class Event(
        val uid: String,
        val start: Long,
        val end: Long,
        val title: String,
        val place: String = "",
        val note: String = "",
    )

    private fun utc(t: Long): String =
        SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(t))

    /** Virgole, punti e virgola, barre e a capo vanno protetti (RFC 5545, 3.3.11). */
    fun escape(s: String): String =
        s.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\r\n", "\\n").replace("\n", "\\n")

    /** Righe lunghe al massimo 75 byte: le altre continuano nella riga dopo, che comincia con uno spazio. */
    fun fold(line: String): String {
        val out = StringBuilder()
        var count = 0
        for (ch in line) {
            val n = ch.toString().toByteArray(Charsets.UTF_8).size
            if (count + n > 75) {
                out.append("\r\n ")
                count = 1
            }
            out.append(ch)
            count += n
        }
        return out.toString()
    }

    fun build(events: List<Event>, calendarName: String, now: Long = System.currentTimeMillis()): String {
        val lines = mutableListOf(
            "BEGIN:VCALENDAR",
            "VERSION:2.0",
            "PRODID:-//Tennis Score Manager//TSM//IT",
            "CALSCALE:GREGORIAN",
            "METHOD:PUBLISH",
            "X-WR-CALNAME:${escape(calendarName)}",
        )
        for (e in events) {
            lines += "BEGIN:VEVENT"
            lines += "UID:${escape(e.uid)}@tennis-score-manager"
            lines += "DTSTAMP:${utc(now)}"
            lines += "DTSTART:${utc(e.start)}"
            lines += "DTEND:${utc(maxOf(e.end, e.start + 60_000L))}"
            lines += "SUMMARY:${escape(e.title)}"
            if (e.place.isNotBlank()) lines += "LOCATION:${escape(e.place)}"
            if (e.note.isNotBlank()) lines += "DESCRIPTION:${escape(e.note)}"
            lines += "END:VEVENT"
        }
        lines += "END:VCALENDAR"
        return lines.joinToString("\r\n") { fold(it) } + "\r\n"
    }
}
