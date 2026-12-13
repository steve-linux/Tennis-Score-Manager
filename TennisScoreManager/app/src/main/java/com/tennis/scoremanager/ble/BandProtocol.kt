// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ble

import java.text.Normalizer
import java.util.UUID

/**
 * Protocollo BLE condiviso con il firmware del braccialetto (TSM_Band.ino): tenere allineati gli UUID.
 *
 * Braccialetto -> telefono (notify su EVENT): [tipo, sequenza] più, dal firmware 2.0, il motivo dello spegnimento;
 * dal firmware 2.3 anche [id di accensione (4 byte, little endian), età dell'evento in decimi di secondo]: vedi [parseEvent].
 * Telefono -> braccialetto (write su DISPLAY): testo ASCII con campi separati da '|':
 *   P|<mio>|<avversario>|<servizio 0/1/2>|<intestazione>        punteggio del game (grande)
 *   G|<miei game>|<game avv>|<miei set>|<set avv>|<intestazione> riepilogo a fine game
 *   M|<riga 1>|<riga 2>|<secondi>                                messaggio
 *   I|<riga 1>|<riga 2>|<secondi>|<RRGGBB>                       "Identifica": lampeggia e suona (firmware 2.0)
 *   O|<riga 1>|<riga 2>                                          si spegne (firmware 2.0)
 *   H|1                                                          confermo gli eventi (app 2.4): prima delle notifiche
 *   K|<sequenza>                                                 conferma di un evento (solo ai firmware 2.3)
 *   C|<colpo> oppure C|                                          calibra quel colpo / fine calibrazione (firmware 2.4)
 *   U|                                                           annulla l'ultimo esempio di calibrazione (firmware 2.4)
 *   X|<colpo>                                                    cancella gli esempi di quel colpo (firmware 2.4)
 *   A|1 oppure A|0                                               TSM Arena accesa/spenta: SWING e connessione veloce (firmware 2.5)
 * "mio" è sempre il giocatore che indossa il braccialetto; servizio 1 = serve lui, 2 = serve l'avversario.
 * I firmware vecchi ignorano i tipi che non conoscono.
 *
 * Conferma dei tasti (firmware 2.3 + app 2.4): il braccialetto tiene in coda KEY1/KEY2 finché l'app non li conferma
 * e suona il bip di conferma solo allora; dopo una riconnessione rimanda quelli non confermati (fino a 6,5 s dalla
 * pressione) e a 8 s li dà per persi ("NON INVIATO"). L'app conferma anche i doppioni ma li applica una volta sola
 * ([EventDedupe]). Senza "H|1" (app vecchia) il firmware 2.3 suona all'invio come prima; senza id di accensione
 * (firmware vecchio) l'app non manda conferme.
 */
object BandProtocol {
    val SERVICE: UUID = UUID.fromString("7a1e0001-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val EVENT: UUID = UUID.fromString("7a1e0002-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val DISPLAY: UUID = UUID.fromString("7a1e0003-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Stato batteria ogni minuto (notify): vedi [BatteryModel.parse]. Assente nei firmware vecchi. */
    val STATUS: UUID = UUID.fromString("7a1e0004-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Impostazioni del braccialetto (lettura, scrittura, notify): vedi [BandSettings]. Dal firmware 2.0. */
    val CONFIG: UUID = UUID.fromString("7a1e0005-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Colpo riconosciuto (notify): vedi [parseStroke]. Dal firmware 2.4. */
    val STROKE: UUID = UUID.fromString("7a1e0006-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    /** Inizio di un colpo in TSM Arena (notify): vedi [parseSwing]. Dal firmware 2.5. */
    val SWING: UUID = UUID.fromString("7a1e0007-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    val BATTERY_LEVEL: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    val CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    const val EVT_POINT = 1      // KEY1 pressione corta: punto a chi indossa il braccialetto
    const val EVT_UNDO = 2       // KEY2 pressione corta: annulla l'ultimo punto
    const val EVT_POWER_OFF = 3  // il braccialetto si spegne (terzo byte: OFF_*)
    const val EVT_BATTERY = 4    // KEY1 pressione lunga: mostra la batteria (solo informativo)

    // Motivo dello spegnimento (terzo byte di EVT_POWER_OFF)
    const val OFF_KEY = 0        // KEY2 tenuto premuto
    const val OFF_IDLE = 1       // collegato ma inattivo troppo a lungo
    const val OFF_BATTERY = 2    // batteria scarica
    const val OFF_APP = 3        // l'ha chiesto l'app
    const val OFF_TIMEOUT = 4    // nessun telefono

    // Colpi (firmware 2.4), stesso ordine di swing::Stroke nel firmware
    const val STROKE_FOREHAND = 0
    const val STROKE_BACKHAND = 1
    const val STROKE_SERVE = 2
    const val STROKE_VOLLEY = 3
    const val STROKE_COUNT = 4
    const val STROKE_UNKNOWN = 255

    /** Il font del braccialetto è ASCII: niente accenti, niente '|', maiuscolo. */
    fun clean(s: String, max: Int = 18): String {
        val plain = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
        return plain.uppercase().replace('|', '/').filter { it.code in 32..126 }.take(max).trim()
    }

    fun point(mine: String, theirs: String, serve: Int, header: String) =
        "P|${clean(mine, 3)}|${clean(theirs, 3)}|$serve|${clean(header)}"

    fun games(myGames: Int, theirGames: Int, mySets: Int, theirSets: Int, header: String) =
        "G|$myGames|$theirGames|$mySets|$theirSets|${clean(header)}"

    fun message(line1: String, line2: String, seconds: Int) =
        "M|${clean(line1)}|${clean(line2, 28)}|$seconds"

    /** Lampeggio a tutto schermo nel colore del giocatore (0xRRGGBB), con un bip a ogni lampo. */
    fun identify(line1: String, line2: String, seconds: Int, rgb: Int) =
        "I|${clean(line1)}|${clean(line2, 28)}|$seconds|${"%06X".format(rgb and 0xFFFFFF)}"

    fun powerOff(line1: String, line2: String) = "O|${clean(line1)}|${clean(line2, 28)}"

    /** L'app conferma gli eventi su questa connessione. Va scritto prima di attivare le notifiche di EVENT. */
    const val HELLO = "H|1"

    /** Conferma dell'evento [seq]: il braccialetto suona il bip di conferma. */
    fun ack(seq: Int) = "K|$seq"

    /** Calibrazione del colpo [stroke]: ogni colpo eseguito diventa un esempio; null = fine calibrazione. */
    fun calibrate(stroke: Int?) = if (stroke == null) "C|" else "C|$stroke"

    /** Toglie l'ultimo esempio di calibrazione (un colpo venuto male). */
    const val UNDO_EXAMPLE = "U|"

    /** Cancella gli esempi di un colpo, per rifarli. */
    fun clearExamples(stroke: Int) = "X|$stroke"

    /** TSM Arena: il braccialetto manda SWING appena comincia un colpo e chiede una connessione veloce. */
    fun arena(on: Boolean) = if (on) "A|1" else "A|0"

    /**
     * Inizio colpo da SWING: [sequenza, picco giroscopio °/s (2 byte), picco accelerazione in centesimi di g (2 byte),
     * ms dalla soglia, id di accensione (4 byte)], little endian. Null se troppo corto.
     * Dal firmware 2.6 altri 9 byte con segno, negli assi del braccialetto: la verticale prima del colpo (versore
     * x127), la media del giroscopio (in 16 °/s) e quella dell'accelerometro (in 1/16 g) dalla soglia → [RawSwing.pose].
     * Sempre dalla 2.6, ~120 ms dalla soglia, un secondo SWING con lo stesso numero ([RawSwing.late]), 28 byte: le
     * stesse misure su tutto il gesto fino all'impatto, più la media di giroscopio e accelerometro negli ultimi 40 ms
     * e il giroscopio al picco ([SwingPose.tailGyro], [SwingPose.tailAcc], [SwingPose.peakGyro]).
     */
    fun parseSwing(b: ByteArray): RawSwing? {
        if (b.size < 10) return null
        fun u(i: Int) = b[i].toInt() and 0xFF
        fun s(i: Int) = b[i].toInt().toDouble()
        val late = b.size >= 28
        val pose = if (b.size >= 19) SwingPose(
            up = listOf(s(10) / 127, s(11) / 127, s(12) / 127),
            gyro = listOf(s(13) * 16, s(14) * 16, s(15) * 16),
            acc = listOf(s(16) / 16, s(17) / 16, s(18) / 16),
            tailGyro = if (late) listOf(s(19) * 16, s(20) * 16, s(21) * 16) else null,
            tailAcc = if (late) listOf(s(22) / 16, s(23) / 16, s(24) / 16) else null,
            peakGyro = if (late) listOf(s(25) * 16, s(26) * 16, s(27) * 16) else null,
        ) else null
        return RawSwing(
            seq = u(0),
            peakGyroDps = u(1) or (u(2) shl 8),
            peakAccelG = (u(3) or (u(4) shl 8)) / 100.0,
            afterMs = u(5),
            boot = u(6).toLong() or (u(7).toLong() shl 8) or (u(8).toLong() shl 16) or (u(9).toLong() shl 24),
            pose = pose,
            late = late,
        )
    }

    /**
     * Colpo da STROKE: [indice (2 byte), colpo, confidenza %, picco giroscopio °/s (2 byte),
     * picco accelerazione in centesimi di g (2 byte), id di accensione (4 byte)], little endian. Null se troppo corto.
     */
    fun parseStroke(b: ByteArray): RawStroke? {
        if (b.size < 12) return null
        fun u(i: Int) = b[i].toInt() and 0xFF
        return RawStroke(
            index = u(0) or (u(1) shl 8),
            stroke = u(2),
            confidence = u(3),
            peakGyroDps = u(4) or (u(5) shl 8),
            peakAccelG = (u(6) or (u(7) shl 8)) / 100.0,
            boot = u(8).toLong() or (u(9).toLong() shl 8) or (u(10).toLong() shl 16) or (u(11).toLong() shl 24),
        )
    }

    /** Evento da EVENT; null se troppo corto. Gli eventi dei firmware prima della 2.3 hanno [boot] null. */
    fun parseEvent(b: ByteArray): RawBandEvent? {
        if (b.size < 2) return null
        fun u(i: Int) = b[i].toInt() and 0xFF
        val boot = if (b.size >= 7) u(3).toLong() or (u(4).toLong() shl 8) or (u(5).toLong() shl 16) or (u(6).toLong() shl 24) else null
        return RawBandEvent(
            type = u(0),
            seq = u(1),
            extra = if (b.size >= 3) u(2) else null,
            boot = boot,
            ageMs = if (b.size >= 8) u(7) * 100 else 0,
        )
    }
}

/**
 * Evento così come arriva dal braccialetto. [boot]: id casuale di quell'accensione (firmware 2.3), null prima;
 * [ageMs]: da quanto è stato premuto il tasto (più di zero se rimandato dopo una riconnessione).
 */
data class RawBandEvent(val type: Int, val seq: Int, val extra: Int?, val boot: Long?, val ageMs: Int)

/**
 * Inizio di un colpo (TSM Arena): picchi dei primi [afterMs] ms dopo la soglia. [pose]: com'era il polso (firmware
 * 2.6), null prima.
 */
data class RawSwing(
    val seq: Int,
    val peakGyroDps: Int,
    val peakAccelG: Double,
    val afterMs: Int,
    val boot: Long,
    val pose: SwingPose? = null,
    /** Secondo SWING dello stesso colpo (firmware 2.6), a impatto avvenuto: serve per la direzione, non per colpire. */
    val late: Boolean = false,
)

/**
 * Il polso all'inizio di un colpo, negli assi del braccialetto: [up] la verticale verso l'alto prima del colpo
 * (versore; tutto zero se il braccialetto non l'ha ancora trovata), [gyro] la media del giroscopio in °/s e [acc]
 * quella dell'accelerometro in g, dalla soglia.
 */
data class SwingPose(
    val up: List<Double>,
    val gyro: List<Double>,
    val acc: List<Double>,
    /** Solo nel secondo SWING: medie negli ultimi 40 ms (l'impatto) e giroscopio al picco. */
    val tailGyro: List<Double>? = null,
    val tailAcc: List<Double>? = null,
    val peakGyro: List<Double>? = null,
)

/** Colpo riconosciuto dal braccialetto. [stroke]: BandProtocol.STROKE_*; [confidence] 0-100. */
@kotlinx.serialization.Serializable
data class RawStroke(
    val index: Int,
    val stroke: Int,
    val confidence: Int,
    val peakGyroDps: Int,
    val peakAccelG: Double,
    val boot: Long,
)

/**
 * Eventi già ricevuti, per braccialetto e accensione. Un evento rimandato dopo una riconnessione (la conferma
 * era andata persa) si conferma di nuovo ma non si applica una seconda volta. Il braccialetto rimanda solo
 * eventi di meno di 8 s: la finestra di 30 s basta e la sequenza (8 bit) non fa in tempo a ripetersi.
 */
class EventDedupe(private val windowMs: Long = 30_000) {
    private val seen = mutableMapOf<String, MutableMap<Int, Long>>()

    /** true la prima volta che arriva quell'evento ([now] in ms, orologio monotono). */
    fun firstTime(address: String, boot: Long, seq: Int, now: Long): Boolean {
        seen.values.forEach { m -> m.values.removeAll { now - it > windowMs } }
        seen.values.removeAll { it.isEmpty() }
        val m = seen.getOrPut("$address/$boot") { mutableMapOf() }
        if (seq in m) return false
        m[seq] = now
        return true
    }
}

/**
 * Impostazioni salvate nel braccialetto. Testo sulla caratteristica CONFIG:
 * "fw=2.0;name=TSM-1A2B;bri=20;pt=3;vol=50;flip=0;pair=30;lost=180;idle=30", dal firmware 2.2 anche ";lang=it",
 * dal 2.4 anche i colpi: ";sw=0;swd=1;swc=8,9,10,7;cal=-1" (swc e cal solo in lettura).
 * In scrittura bastano le chiavi da cambiare; il braccialetto risponde con tutte.
 * La lingua non passa da [encode]: la manda l'app da sola ([languageConfig]) e il braccialetto la salva senza anteprima.
 */
data class BandSettings(
    val name: String = "",
    /** Luminosità del display, 5-100 %. */
    val brightness: Int = 20,
    /** Secondi di punteggio acceso dopo ogni punto (0 = non mostrarlo; il riepilogo di fine game dura 2 s in più). */
    val pointSeconds: Int = 3,
    /** Volume del cicalino, 0-100 % (0 = muto). */
    val volume: Int = 50,
    /** Display capovolto, per portare il braccialetto sull'altro polso. */
    val flip: Boolean = false,
    /** Spegnimento se all'accensione nessun telefono si collega (s). */
    val pairTimeoutS: Int = 30,
    /** Spegnimento se il telefono si scollega (s). */
    val lostTimeoutS: Int = 180,
    /** Spegnimento se collegato ma inattivo (min). */
    val idleTimeoutMin: Int = 30,
    val firmware: String = "",
    /** Lingua dei testi del braccialetto ("it", "en", ...); vuota = firmware senza lingue (prima della 2.2). */
    val lang: String = "",
    /** Riconoscimento dei colpi acceso (firmware 2.4): l'IMU resta acceso e consuma di più. */
    val strokes: Boolean = false,
    /** Il braccialetto mostra il colpo riconosciuto. */
    val strokeDisplay: Boolean = true,
    /** Esempi di calibrazione per colpo (BandProtocol.STROKE_*); null = firmware senza colpi (prima della 2.4). */
    val strokeExamples: List<Int>? = null,
    /** Colpo in calibrazione adesso, -1 = nessuno. */
    val calibrating: Int = -1,
) {
    val supportsStrokes: Boolean get() = strokeExamples != null

    /** TSM Arena (SWING e "A|"): dal firmware 2.5. */
    val supportsArena: Boolean get() = firmwareAtLeast(2, 5)

    /** TSM Arena con direzione ed effetto decisi col polso (SWING con [SwingPose]): dal firmware 2.6. */
    val supportsArenaWrist: Boolean get() = firmwareAtLeast(2, 6)

    /** Versione del firmware almeno [major].[minor] ("2.4.1" vale come 2.4); vuota o illeggibile = no. */
    fun firmwareAtLeast(major: Int, minor: Int): Boolean {
        val v = firmware.split('.').map { it.trim().toIntOrNull() ?: return false }
        val ma = v.getOrElse(0) { return false }
        val mi = v.getOrElse(1) { 0 }
        return ma > major || (ma == major && mi >= minor)
    }

    /** Come nel firmware (StrokeClassifier::ready): almeno due colpi con [MIN_EXAMPLES] esempi. */
    val strokesReady: Boolean get() = (strokeExamples ?: emptyList()).count { it >= MIN_EXAMPLES } >= 2

    fun clamped() = copy(
        name = cleanName(name),
        brightness = brightness.coerceIn(5, 100),
        pointSeconds = pointSeconds.coerceIn(0, 10),
        volume = volume.coerceIn(0, 100),
        pairTimeoutS = pairTimeoutS.coerceIn(15, 600),
        lostTimeoutS = lostTimeoutS.coerceIn(30, 1800),
        idleTimeoutMin = idleTimeoutMin.coerceIn(5, 120),
    )

    /** Testo da scrivere sulla caratteristica CONFIG (il nome solo se c'è). */
    fun encode(): String {
        val c = clamped()
        return buildList {
            if (c.name.isNotEmpty()) add("name=${c.name}")
            add("bri=${c.brightness}")
            add("pt=${c.pointSeconds}")
            add("vol=${c.volume}")
            add("flip=${if (c.flip) 1 else 0}")
            add("pair=${c.pairTimeoutS}")
            add("lost=${c.lostTimeoutS}")
            add("idle=${c.idleTimeoutMin}")
            // I firmware senza colpi le salverebbero senza usarle: solo a chi le capisce.
            if (c.supportsStrokes) {
                add("sw=${if (c.strokes) 1 else 0}")
                add("swd=${if (c.strokeDisplay) 1 else 0}")
            }
        }.joinToString(";")
    }

    companion object {
        const val NAME_MAX = 12
        /** Esempi minimi perché un colpo conti, e massimi che il braccialetto tiene per colpo (firmware). */
        const val MIN_EXAMPLES = 3
        const val MAX_EXAMPLES = 20

        /** Solo la lingua: il braccialetto la salva in silenzio (niente "IMPOSTAZIONI OK"). */
        fun languageConfig(code: String) = "lang=$code"

        /** Nome valido per il braccialetto: ASCII stampabile, senza i separatori del protocollo, max 12. */
        fun cleanName(s: String): String {
            val plain = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
            return plain.filter { it.code in 32..126 && it !in "|;=" }.trim().take(NAME_MAX).trim()
        }

        fun parse(text: String): BandSettings? {
            val map = text.split(';').mapNotNull { part ->
                val kv = part.split('=', limit = 2)
                if (kv.size == 2) kv[0].trim() to kv[1].trim() else null
            }.toMap()
            if ("bri" !in map) return null
            val d = BandSettings()
            return BandSettings(
                name = map["name"] ?: "",
                brightness = map["bri"]?.toIntOrNull() ?: d.brightness,
                pointSeconds = map["pt"]?.toIntOrNull() ?: d.pointSeconds,
                volume = map["vol"]?.toIntOrNull() ?: d.volume,
                flip = map["flip"] == "1",
                pairTimeoutS = map["pair"]?.toIntOrNull() ?: d.pairTimeoutS,
                lostTimeoutS = map["lost"]?.toIntOrNull() ?: d.lostTimeoutS,
                idleTimeoutMin = map["idle"]?.toIntOrNull() ?: d.idleTimeoutMin,
                firmware = map["fw"] ?: "",
                lang = map["lang"] ?: "",
                strokes = map["sw"] == "1",
                strokeDisplay = map["swd"] != "0",
                strokeExamples = map["swc"]?.split(',')?.map { it.trim().toIntOrNull() ?: 0 }
                    ?.takeIf { it.size == BandProtocol.STROKE_COUNT },
                calibrating = map["cal"]?.toIntOrNull()?.takeIf { it in 0 until BandProtocol.STROKE_COUNT } ?: -1,
            )
        }
    }
}
