// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import java.util.UUID

/**
 * Lo stesso protocollo dei braccialetti TSM (vedi ble/BandProtocol.kt nell'app e TSM_Band.ino): l'orologio è un
 * braccialetto. Eventi all'app su EVENT come [tipo, sequenza] (senza id di accensione: l'app non chiede conferme);
 * dall'app su DISPLAY il testo "P|mio|avversario|servizio|intestazione", "G|...", "M|...", "O|..." e, solo per
 * l'orologio, "N|mio nome|nome avversario" per i due tasti, "T|pausa|secondi" per il conto alla rovescia e
 * "R|risultato|1 vinta, 2 persa|minuti" per il riepilogo, "W|S o L|colpo|dentro|segnati|colpi|pausa" per l'allenamento
 * col telefono che filma (tasti Dentro/Fuori) e "W|" quando finisce, "F|fase|secondi|giro|secondi del giro|recupero|battito
 * massimo" per l'allenamento con la fascia e "F|" quando finisce, "A|1"/"A|0" per TSM Arena: lì l'orologio è la racchetta
 * e manda l'inizio dei colpi su SWING come il firmware 2.5. Come il firmware 2.4 riconosce anche i colpi (STROKE) e ha le
 * impostazioni su CONFIG ("dev=wear" dice al telefono che è un orologio); "C|colpo", "U|", "X|colpo" per la calibrazione.
 * In più l'orologio offre il servizio cardio standard (come le fasce): il telefono lo collega da «Fasce cardio».
 */
object WatchProtocol {
    val SERVICE: UUID = UUID.fromString("7a1e0001-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val EVENT: UUID = UUID.fromString("7a1e0002-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val DISPLAY: UUID = UUID.fromString("7a1e0003-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Impostazioni come il braccialetto (lettura, scrittura, notifiche): vedi [config]. */
    val CONFIG: UUID = UUID.fromString("7a1e0005-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Colpo riconosciuto: vedi [stroke]. */
    val STROKE: UUID = UUID.fromString("7a1e0006-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Inizio di un colpo in TSM Arena (come il firmware 2.5): vedi [swing]. */
    val SWING: UUID = UUID.fromString("7a1e0007-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    val BATTERY_LEVEL: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    val CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    val HEART_SERVICE: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
    val HEART_MEASUREMENT: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")

    const val EVT_POINT = 1
    const val EVT_UNDO = 2
    const val EVT_POWER_OFF = 3
    /** KEY1 lungo sul braccialetto: in allenamento il telefono lo usa per togliere l'ultimo colpo. */
    const val EVT_LONG = 4
    /** Punto all'avversario di chi porta l'orologio (le app prima di questo telecomando lo ignorano). */
    const val EVT_POINT_OTHER = 5
    const val OFF_KEY = 0

    /** Heart Rate Measurement standard: flag (battito a 8 bit; contatto con la pelle riconosciuto e, se c'è, presente) e battito. */
    fun heart(bpm: Int, contact: Boolean): ByteArray = byteArrayOf((if (contact) 0x06 else 0x04).toByte(), bpm.coerceIn(0, 255).toByte())

    /**
     * SWING come il firmware: [sequenza, picco °/s (2 byte), picco in centesimi di g (2 byte), ms dalla soglia,
     * id di accensione (4 byte)], little endian.
     */
    fun swing(seq: Int, sw: SwingDetector.Swing, boot: Int): ByteArray {
        val g = sw.peakGyroDps.coerceIn(0, 65535)
        val a = Math.round(sw.peakAccelG * 100).coerceIn(0, 65535)
        return byteArrayOf(
            seq.toByte(), g.toByte(), (g shr 8).toByte(), a.toByte(), (a shr 8).toByte(), sw.afterMs.coerceIn(0, 255).toByte(),
            boot.toByte(), (boot shr 8).toByte(), (boot shr 16).toByte(), (boot shr 24).toByte(),
        )
    }

    /**
     * STROKE come il firmware 2.4: [indice (2 byte), colpo, confidenza %, picco °/s (2 byte), picco in centesimi di g
     * (2 byte), id di accensione (4 byte)], little endian.
     */
    fun stroke(index: Int, r: StrokeClassifier.Result, sw: StrokeSwing, boot: Int): ByteArray {
        val g = Math.round(sw.peakGyro).coerceIn(0, 65535)
        val a = Math.round(sw.peakAccel * 100).coerceIn(0, 65535)
        return byteArrayOf(
            index.toByte(), (index shr 8).toByte(), r.stroke.toByte(), Math.round(r.confidence * 100).toByte(),
            g.toByte(), (g shr 8).toByte(), a.toByte(), (a shr 8).toByte(),
            boot.toByte(), (boot shr 8).toByte(), (boot shr 16).toByte(), (boot shr 24).toByte(),
        )
    }

    /**
     * CONFIG come lo legge il telefono (BandSettings.parse): firmware 2.5 (colpi e Arena), "dev=wear" perché il
     * telefono nasconda luminosità, volume e spegnimento (li decide l'orologio), riconoscimento acceso, colpo a
     * schermo, esempi per colpo e colpo in calibrazione (-1 = nessuno).
     */
    fun config(strokes: Boolean, display: Boolean, examples: List<Int>, calibrating: Int): String =
        "fw=2.5;dev=wear;bri=100;pt=3;vol=0;flip=0;pair=30;lost=180;idle=30" +
            ";sw=${if (strokes) 1 else 0};swd=${if (display) 1 else 0};swc=${examples.joinToString(",")};cal=$calibrating"

    /** Dalle impostazioni scritte dal telefono servono solo riconoscimento e colpo a schermo (null = non c'è). */
    fun parseConfig(text: String): Pair<Boolean?, Boolean?> {
        val map = text.split(';').mapNotNull { p -> p.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0].trim() to it[1].trim() } }.toMap()
        return map["sw"]?.let { it == "1" } to map["swd"]?.let { it == "1" }
    }

    fun event(type: Int, seq: Int, extra: Int? = null): ByteArray =
        if (extra == null) byteArrayOf(type.toByte(), seq.toByte()) else byteArrayOf(type.toByte(), seq.toByte(), extra.toByte())

    /** Quello che manda il telefono. "Mio" è sempre chi porta l'orologio. */
    sealed interface Update {
        /** Punteggio del game; [serving]: true = serve chi ha l'orologio, false = l'avversario, null = non si sa. */
        data class Point(val mine: String, val theirs: String, val serving: Boolean?, val header: String) : Update
        /** Fine game (o fine set): game e set dopo quel game. */
        data class Games(val mine: Int, val theirs: Int, val setsMine: Int, val setsTheirs: Int, val header: String) : Update
        data class Message(val line1: String, val line2: String, val seconds: Int) : Update
        /** Il telefono chiude il collegamento (braccialetto spento). */
        data class Off(val line1: String, val line2: String) : Update
        data class Names(val mine: String, val theirs: String) : Update
        /** Pausa col conto alla rovescia: [kind] una lettera di "CSBWMT", [seconds] 0 = finita. */
        data class Timer(val kind: Char, val seconds: Int) : Update
        /** Fine partita: risultato visto da chi porta l'orologio, [won] null = non si sa, durata in minuti. */
        data class Result(val result: String, val won: Boolean?, val minutes: Int) : Update
        /** Allenamento al servizio/colpo ([lesson] false) o lezione registrata: conteggi e pausa della telecamera. */
        data class Training(val lesson: Boolean, val label: String, val inPlay: Int, val marked: Int, val shots: Int, val paused: Boolean) : Update
        /** Allenamento finito: tornano i tasti della partita. */
        data object TrainingOff : Update
        /**
         * Allenamento con la fascia: [phase] 'R' corre, 'P' pausa, 'C' recupero dopo la fine; tempi al momento del
         * messaggio (poi li conta l'orologio); [maxBpm] 0 = senza zone.
         */
        data class Workout(val phase: Char, val elapsedS: Int, val lap: Int, val lapS: Int, val cooldownLeft: Int, val maxBpm: Int) : Update
        data object WorkoutOff : Update
        /** Calibrazione di un colpo dal telefono: ogni colpo eseguito diventa un esempio; null = fine. */
        data class Calibrate(val stroke: Int?) : Update
        /** Togli l'ultimo esempio (un colpo venuto male). */
        data object UndoExample : Update
        /** Cancella gli esempi di quel colpo. */
        data class ClearExamples(val stroke: Int) : Update
        /** TSM Arena aperta o chiusa sul telefono. */
        data class Arena(val on: Boolean) : Update
    }

    fun parse(text: String): Update? {
        val f = text.split('|')
        return when (f.firstOrNull()) {
            "P" -> if (f.size >= 5) Update.Point(f[1], f[2], when (f[3]) { "1" -> true; "2" -> false; else -> null }, f[4]) else null
            "G" -> if (f.size >= 6) {
                val n = f.subList(1, 5).map { it.toIntOrNull() ?: return null }
                Update.Games(n[0], n[1], n[2], n[3], f[5])
            } else null
            "M", "I" -> if (f.size >= 3) Update.Message(f[1], f[2], (f.getOrNull(3)?.toIntOrNull() ?: 3).coerceIn(1, 30)) else null
            "O" -> Update.Off(f.getOrElse(1) { "" }, f.getOrElse(2) { "" })
            "N" -> if (f.size >= 3) Update.Names(f[1], f[2]) else null
            "T" -> if (f.size >= 3 && f[1].length == 1) f[2].toIntOrNull()?.let { Update.Timer(f[1][0], it.coerceIn(0, 3600)) } else null
            "R" -> if (f.size >= 4) Update.Result(f[1], when (f[2]) { "1" -> true; "2" -> false; else -> null }, f[3].toIntOrNull() ?: 0) else null
            "W" -> if (f.size >= 7 && (f[1] == "S" || f[1] == "L")) {
                val n = f.subList(3, 6).map { it.toIntOrNull() ?: return null }
                Update.Training(f[1] == "L", f[2], n[0], n[1], n[2], f[6] == "1")
            } else Update.TrainingOff
            "F" -> if (f.size >= 7 && f[1].length == 1 && f[1][0] in "RPC") {
                val n = f.subList(2, 7).map { it.toIntOrNull() ?: return null }
                Update.Workout(f[1][0], n[0], n[1], n[2], n[3], n[4])
            } else Update.WorkoutOff
            "A" -> Update.Arena(f.getOrNull(1) == "1")
            "C" -> Update.Calibrate(f.getOrNull(1)?.toIntOrNull()?.takeIf { it in 0 until STROKE_COUNT })
            "U" -> Update.UndoExample
            "X" -> f.getOrNull(1)?.toIntOrNull()?.takeIf { it in 0 until STROKE_COUNT }?.let { Update.ClearExamples(it) }
            else -> null  // H, K: per i braccialetti veri, qui non servono
        }
    }
}
