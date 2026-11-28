// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Una nota che il maestro ha scelto di far vedere all'allievo. */
@Serializable
data class PcNote(val at: Long, val text: String, val tag: NoteTag? = null)

/** Un colpo allenato: quante sessioni e la percentuale di colpi dentro nelle ultime (dalla più vecchia). */
@Serializable
data class PcStroke(val stroke: TrainedStroke, val sessions: Int, val pcts: List<Int> = emptyList())

/** Un obiettivo come lo vede l'allievo: colpo, percentuale voluta, a che punto è, raggiunto quando. */
@Serializable
data class PcGoal(val stroke: TrainedStroke, val target: Int, val now: Int? = null, val reachedAt: Long? = null)

/**
 * La scheda progressi che l'allenatore manda all'allievo (un file .tsm): valutazioni tecniche, test fisici, obiettivi,
 * classifica, tornei in programma, prossime lezioni e lezioni rimaste, l'allenamento dei colpi e solo le note che il
 * maestro ha segnato "visibile all'allievo" (il diario e le altre note restano sue). L'allievo la apre con TSM e la
 * ritrova in Progressi; una scheda più nuova sostituisce la vecchia. Viaggia come file, senza server.
 */
@Serializable
data class ProgressCard(
    val tsm: String = ProgressCards.KIND,
    val v: Int = 1,
    val issuedAt: Long,
    val coach: String = "",
    val club: String = "",
    val student: String,
    val studentName: String,
    val evaluations: List<Evaluation> = emptyList(),
    val tests: List<FitnessTest> = emptyList(),
    val goals: List<PcGoal> = emptyList(),
    val rankings: List<RankingEntry> = emptyList(),
    val events: List<StudentEvent> = emptyList(),
    val nextLessons: List<Long> = emptyList(),
    val lessonsLeft: Int? = null,
    val notes: List<PcNote> = emptyList(),
    val strokes: List<PcStroke> = emptyList(),
)

object ProgressCards {
    const val KIND = "tsm-progress-card"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    fun encode(c: ProgressCard): String = json.encodeToString(ProgressCard.serializer(), c)
    fun decode(text: String): ProgressCard? = runCatching { json.decodeFromString(ProgressCard.serializer(), text) }.getOrNull()?.takeIf { it.tsm == KIND }

    /** La scheda di [student] da quello che l'allenatore ha nel telefono. */
    fun build(
        book: CoachBook, sessions: List<ServeSession>, student: String, name: String, coach: String, club: String, now: Long,
        notes: List<CoachNote> = emptyList(),
    ): ProgressCard {
        val bal = Coaching.balance(book, student)
        return ProgressCard(
            issuedAt = now, coach = coach, club = club, student = student, studentName = name,
            evaluations = Coaching.evaluationsOf(book, student).takeLast(6),
            tests = Coaching.testsOf(book, student).takeLast(6),
            goals = book.goals.filter { it.student == student }.map { g -> PcGoal(g.stroke, g.targetPct, Coaching.goalStatus(g, sessions).pct, g.reachedAt) },
            rankings = book.rankings.filter { it.student == student }.sortedBy { it.at }.takeLast(10),
            events = book.events.filter { it.student == student && it.at >= now - 86_400_000L }.sortedBy { it.at },
            nextLessons = Coaching.upcoming(Coaching.lessonsOf(book, student), now).take(5).map { it.start },
            lessonsLeft = bal.left.takeIf { bal.bought > 0 },
            notes = notes.filter { it.shared }.sortedByDescending { it.at }.take(20).map { PcNote(it.at, it.text, it.tag) },
            strokes = TrainedStroke.entries.mapNotNull { t ->
                val mine = sessions.filter { it.student == student && it.stroke == t }.sortedBy { it.startedAt }
                if (mine.isEmpty()) null
                else PcStroke(t, mine.size, mine.mapNotNull { ServeTraining.count(it.serves).pct }.takeLast(8))
            },
        )
    }

    fun fileName(prefix: String, name: String): String =
        "$prefix $name".replace(Regex("[\\\\/:*?\"<>|\\n]"), "_").take(80).trim() + "." + MatchCards.EXT
}
