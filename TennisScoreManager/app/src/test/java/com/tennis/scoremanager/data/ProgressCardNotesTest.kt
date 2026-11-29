// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Nella scheda per l'allievo vanno solo le note segnate "visibile all'allievo", e i suoi colpi allenati. */
class ProgressCardNotesTest {
    @Test fun onlySharedNotesAndTheStudentsStrokes() {
        val notes = listOf(
            CoachNote("a", 1_000L, "Ottimo il servizio", NoteTag.entries.first(), shared = true),
            CoachNote("b", 2_000L, "Solo per me: stanco"),
        )
        val sessions = listOf(
            ServeSession("s1", 10L, student = "p1", stroke = TrainedStroke.SERVE),
            ServeSession("s2", 20L, student = "altro", stroke = TrainedStroke.SERVE),
        )
        val card = ProgressCards.build(CoachBook(), sessions, "p1", "Rossi", "Maestro", "TC", 5_000L, notes = notes)
        assertEquals(listOf("Ottimo il servizio"), card.notes.map { it.text })
        assertEquals(1, card.strokes.single().sessions)
        // Il file si rilegge, anche quello di prima senza note.
        assertEquals(card, ProgressCards.decode(ProgressCards.encode(card)))
        assertTrue(ProgressCards.decode(ProgressCards.encode(card.copy(notes = emptyList())))!!.notes.isEmpty())
    }
}
