// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import com.tennis.scoremanager.wear.WatchProtocol.Update

/**
 * Il punteggio sul polso, messo insieme dai messaggi del telefono (che manda solo il pezzo cambiato: punti, oppure
 * game e set a fine game). Kotlin puro, per i test.
 */
class WatchScore {
    /** Quello che resta sullo schermo. [games] null = nessun game ancora finito da quando l'orologio è collegato. */
    data class Board(
        val me: String = "",
        val them: String = "",
        val myPoints: String = "",
        val theirPoints: String = "",
        val serving: Boolean? = null,
        val games: Pair<Int, Int>? = null,
        val sets: Pair<Int, Int> = 0 to 0,
        val header: String = "",
    ) {
        val hasScore: Boolean get() = myPoints.isNotEmpty() || games != null
    }

    /** Schermo pieno per qualche secondo: fine game ([game] = true, in verde) o messaggio del telefono. */
    data class Flash(val title: String, val big: String, val line: String, val seconds: Int, val game: Boolean)

    /** Chi ha vinto il game appena finito: chi porta l'orologio, l'avversario, o non si sa (primo game visto). */
    enum class Winner { ME, THEM, UNKNOWN }

    data class GameEnd(val winner: Winner, val setEnded: Boolean)

    var board = Board()
        private set

    /** Applica un messaggio; non null = mostrare quel lampo. [lastGameEnd] dice com'è finito l'ultimo game. */
    fun apply(u: Update): Flash? = when (u) {
        is Update.Names -> { board = board.copy(me = u.mine, them = u.theirs); null }
        is Update.Point -> { board = board.copy(myPoints = u.mine, theirPoints = u.theirs, serving = u.serving, header = u.header); null }
        is Update.Games -> {
            val before = board
            // Collegato a partita iniziata: il primo riepilogo porta i set già giocati, non un set appena finito.
            val setEnded = before.games != null && u.setsMine + u.setsTheirs > before.sets.first + before.sets.second
            val winner = when {
                setEnded && u.setsMine > before.sets.first -> Winner.ME
                setEnded -> Winner.THEM
                before.games == null -> Winner.UNKNOWN
                u.mine > before.games.first -> Winner.ME
                u.theirs > before.games.second -> Winner.THEM
                else -> Winner.UNKNOWN
            }
            lastGameEnd = GameEnd(winner, setEnded)
            // Game nuovo: i punti ripartono; il servizio cambia, ma lo dirà il prossimo punto.
            board = board.copy(
                myPoints = "0", theirPoints = "0", serving = null,
                games = if (setEnded) 0 to 0 else u.mine to u.theirs,
                sets = u.setsMine to u.setsTheirs, header = u.header,
            )
            Flash("", "${u.mine}-${u.theirs}", u.header, 3, game = true)
        }
        is Update.Message -> Flash(u.line1, u.line2, "", u.seconds, game = false)
        is Update.Off -> Flash(u.line1, u.line2, "", 5, game = false)
        // Le pause e il riepilogo li mostra l'attività (contano il tempo e il battito dell'orologio).
        is Update.Timer, is Update.Result, is Update.Training, Update.TrainingOff, is Update.Workout, Update.WorkoutOff, is Update.Arena,
        is Update.Calibrate, Update.UndoExample, is Update.ClearExamples -> null
    }

    var lastGameEnd = GameEnd(Winner.UNKNOWN, false)
        private set

    /** Riga sotto il punteggio: game del set e set vinti ("4-3 · set 1-0"), più l'intestazione (tie-break, cambio campo). */
    fun gamesLine(setWord: String): String {
        val b = board
        val parts = mutableListOf<String>()
        b.games?.let { parts += "${it.first}-${it.second}" }
        if (b.sets.first + b.sets.second > 0) parts += "$setWord ${b.sets.first}-${b.sets.second}"
        if (b.header.isNotBlank()) parts += b.header
        return parts.joinToString(" · ")
    }
}

/** Battito misurato dall'orologio durante una partita: media e massimo per il riepilogo. */
class HeartStats {
    private var sum = 0L
    private var count = 0
    var max = 0
        private set

    val average: Int? get() = if (count == 0) null else (sum / count).toInt()

    fun add(bpm: Int) {
        if (bpm !in 30..240) return
        sum += bpm
        count++
        if (bpm > max) max = bpm
    }

    fun reset() {
        sum = 0; count = 0; max = 0
    }
}

/** Durata come la scrive un tabellone: 52' oppure 1h 24'. */
fun durationText(minutes: Int): String = if (minutes < 60) "$minutes'" else "${minutes / 60}h ${"%02d".format(minutes % 60)}'"

/** Conto alla rovescia: 1:24, 0:09. */
fun countdownText(seconds: Int): String = "${seconds / 60}:${"%02d".format(seconds % 60)}"

/** Zona del battito (1-5) come nel telefono: 50-60, 60-70, 70-80, 80-90, oltre 90% del massimo; null senza dati. */
fun heartZone(bpm: Int, maxBpm: Int): Int? =
    if (bpm <= 0 || maxBpm <= 0) null else ((bpm.toDouble() / maxBpm - 0.5) * 10).toInt().coerceIn(0, 4) + 1

/** Tempo dell'allenamento: 4:05, 1:02:03. */
fun elapsedText(s: Int): String = if (s < 3600) countdownText(s) else "${s / 3600}:${"%02d".format(s / 60 % 60)}:${"%02d".format(s % 60)}"
