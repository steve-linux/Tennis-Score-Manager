// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.arena

import com.tennis.scoremanager.ble.BandProtocol
import com.tennis.scoremanager.ble.RawStroke
import com.tennis.scoremanager.ble.RawSwing
import com.tennis.scoremanager.ble.SwingPose
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * TSM Arena: tennis sulla TV coi braccialetti come racchette. Il gioco è la pagina assets/arena.html, servita dal
 * server del tabellone ([com.tennis.scoremanager.tv.TvServer], /arena); l'app le manda impostazioni e colpi su
 * /arena/events. Qui le impostazioni salvate e i messaggi per la pagina (JSON con il campo "t" = tipo).
 */
@Serializable
data class ArenaSettings(
    /** Giocatore 1 (braccialetto P1): PlayerProfile.id, null = tu. */
    val p1: String? = null,
    /** Giocatore 2 (braccialetto P2) nella partita a due: PlayerProfile.id, null = Giocatore 2. */
    val p2: String? = null,
    /** Due giocatori, un braccialetto ciascuno; altrimenti Giocatore 1 contro il telefono (CPU). */
    val twoPlayers: Boolean = false,
    /** Livello della CPU: 1 facile, 2 normale, 3 difficile. */
    val level: Int = 2,
    /** Game per vincere la partita. */
    val games: Int = 3,
    /** Il punto vale solo col colpo giusto (dritto o rovescio), se il braccialetto lo riconosce. */
    val strict: Boolean = true,
    /** Voce dell'arbitro sulla TV. */
    val voice: Boolean = true,
    /** Ritardo dell'immagine della TV: 0 basso (monitor, modalità gioco), 1 medio, 2 alto. */
    val tvLag: Int = 1,
    /** Grafica: 0 = 2D, 1 = 3D semplice (low-poly), 2 = 3D realistica. La TV scende da sola se va a scatti. */
    val graphics: Int = 2,
    /** Volume del gioco sulla TV, 0-100: suoni e voce dell'arbitro. */
    val volume: Int = 80,
    /** Effetto col polso (firmware 2.6): dal basso in alto top, dall'alto in basso back. */
    val spin: Boolean = true,
    /** Direzione col polso (firmware 2.6), per chi ha fatto la taratura; altrimenti la decide il tempo. */
    val wristAim: Boolean = true,
    /** Tarature della direzione, per giocatore: chiave da [Arena.aimKey]. */
    val aims: Map<String, ArenaAim> = emptyMap(),
    /**
     * Spostamenti del Giocatore 1 contro il telefono: 0 automatici (l'avatar corre da solo), 1 aiutati (segue la
     * fotocamera, ma vicino alla palla si mette al posto giusto), 2 solo tuoi (dove sei tu); vedi [ArenaTracker].
     */
    val move: Int = 0,
    /** Destra e sinistra della fotocamera invertite. */
    val moveFlip: Boolean = false,
    /** Fotocamera dietro (la più larga) invece di quella davanti, per gli spostamenti. */
    val moveBack: Boolean = false,
    /** 0 partita, 1 lanciapalle: una serie di palle da colpire (solo contro il telefono). */
    val mode: Int = 0,
    /** Lanciapalle: 0 dritti, 1 rovesci, 2 alternati, 3 a caso. */
    val drillKind: Int = 2,
    /** Lanciapalle: quante palle (vedi [Arena.DRILL_BALLS]). */
    val drillBalls: Int = 20,
    /** Lanciapalle: ritmo 0 lento, 1 medio, 2 veloce. */
    val drillPace: Int = 1,
    /** Lanciapalle: bersaglio 0 dove vuoi, 1 incrociato, 2 lungolinea, 3 alternati. */
    val drillTarget: Int = 0,
)

/**
 * Taratura della direzione di un giocatore: i colpi d'esempio per gruppo ([Arena.AIM_FORE_CROSS] ...), ognuno con
 * le [Arena.AIM_FEATURES] misure di [Arena.aimFeatures].
 */
@Serializable
data class ArenaAim(
    val examples: Map<Int, List<List<Double>>> = emptyMap(),
    /** Come sono state prese le misure: una taratura con [Arena.AIM_VERSION] diversa non vale e va rifatta. */
    val v: Int = 0,
) {
    fun count(group: Int): Int = examples[group]?.size ?: 0

    /** Dritto (o rovescio) tarato: abbastanza colpi sia incrociati sia lungolinea. */
    fun ready(fore: Boolean): Boolean {
        val (cross, line) = Arena.groups(fore)
        // Le tarature fatte con le misure di prima (meno numeri) non valgono più: vanno rifatte.
        if (v != Arena.AIM_VERSION) return false
        fun ok(g: Int) = count(g) >= Arena.AIM_MIN && examples.getValue(g).all { it.size == Arena.AIM_FEATURES }
        return ok(cross) && ok(line)
    }
}

object Arena {
    /**
     * Avvio dell'app sul telefono: cambia a ogni avvio (e quindi a ogni aggiornamento). La TV rimasta aperta se ne
     * accorge e ricarica la pagina, sennò continuerebbe con il gioco della versione di prima.
     */
    val REV: Long = System.currentTimeMillis()

    /** Palle per serie nel lanciapalle. */
    val DRILL_BALLS = listOf(10, 20, 30)

    /** Partite possibili: game per vincere. */
    val GAME_CHOICES = listOf(1, 3, 5)

    /** Ritardo dell'immagine della TV, in ms, per [ArenaSettings.tvLag]. */
    fun tvLagMs(level: Int): Int = when (level) {
        0 -> 20
        2 -> 140
        else -> 70
    }

    /**
     * Forza del colpo 0,15..1 dal picco di rotazione dei primi ms: sotto la soglia del firmware (400 °/s) non arriva
     * niente, verso i 1600 °/s è già un colpo pieno.
     */
    fun strength(peakGyroDps: Int): Double = ((peakGyroDps - 400) / 1200.0).coerceIn(0.15, 1.0)

    // ---------------------------------------------------------------- Effetto e direzione col polso (firmware 2.6)

    /**
     * Effetto -1 (back) .. 1 (top) da come parte la mano: tolta la gravità, quanto l'accelerazione dei primi ms va
     * verso l'alto o verso il basso. Non dipende da come è messo il braccialetto (la verticale la misura lui) e non
     * serve taratura. Null se il braccialetto non ha trovato la verticale.
     */
    fun spin(p: SwingPose): Double? {
        val up = p.up
        val n = norm(up)
        if (n < 0.5) return null
        val u = up.map { it / n }
        val lin = p.acc.indices.map { p.acc[it] - u[it] }
        val vert = dot(lin, u)
        val ratio = vert / maxOf(norm(lin), 0.6)
        // Sotto il 15% il colpo è piatto; dal 15% al 60% cresce fino all'effetto pieno.
        val a = ((kotlin.math.abs(ratio) - 0.15) / 0.45).coerceIn(0.0, 1.0)
        return Math.round(kotlin.math.sign(ratio) * a * 100) / 100.0
    }

    const val AIM_FORE_CROSS = 0
    const val AIM_FORE_LINE = 1
    const val AIM_BACK_CROSS = 2
    const val AIM_BACK_LINE = 3

    /** Colpi per gruppo nella taratura, e quanti ne servono almeno. */
    const val AIM_SHOTS = 4
    const val AIM_MIN = 3
    const val AIM_FEATURES = 18

    /** Versione delle misure della taratura: 2 = finestra attorno al picco del colpo (firmware 2.6). */
    const val AIM_VERSION = 2

    /** I due gruppi (incrociato, lungolinea) del dritto o del rovescio. */
    fun groups(fore: Boolean): Pair<Int, Int> = if (fore) AIM_FORE_CROSS to AIM_FORE_LINE else AIM_BACK_CROSS to AIM_BACK_LINE

    /** Chiave della taratura: il giocatore (PlayerProfile.id) o, senza, "me" per P1 e "p2" per P2. */
    fun aimKey(playerId: String?, side: Int): String = playerId ?: if (side == 1) "me" else "p2"

    /**
     * Le misure con cui si riconosce la direzione, dal secondo SWING (tutto il gesto fino all'impatto): la verticale,
     * il verso della rotazione e quello dell'accelerazione senza gravità sul gesto intero e negli ultimi 40 ms, e il
     * verso della rotazione al picco; tutti versori negli assi del braccialetto. Quale conta lo decide la taratura.
     * Null per il primo SWING (o un firmware senza il secondo).
     */
    fun aimFeatures(p: SwingPose): List<Double>? {
        val tg = p.tailGyro ?: return null
        val ta = p.tailAcc ?: return null
        val pk = p.peakGyro ?: return null
        val n = norm(p.up)
        if (n < 0.5) return null
        val u = p.up.map { it / n }
        val lin = p.acc.indices.map { p.acc[it] - u[it] }
        val tlin = ta.indices.map { ta[it] - u[it] }
        return u + unit(p.gyro) + unit(lin) + unit(tg) + unit(tlin) + unit(pk)
    }

    /**
     * Direzione 1 (incrociato) .. -1 (lungolinea) per il dritto o il rovescio: quanto il colpo è più vicino alla media
     * dei colpi incrociati della taratura che a quella dei lungolinea. Null se quel colpo non è tarato.
     */
    fun aim(cal: ArenaAim?, fore: Boolean, f: List<Double>): Double? {
        if (cal == null || !cal.ready(fore)) return null
        val (cross, line) = groups(fore)
        val dc = dist(f, mean(cal.examples.getValue(cross)))
        val dl = dist(f, mean(cal.examples.getValue(line)))
        if (dc + dl < 1e-6) return 0.0
        return Math.round((dl - dc) / (dl + dc) * 1.6 * 100).coerceIn(-100, 100) / 100.0
    }

    /**
     * Dritto (0) o rovescio (1), come BandProtocol.STROKE_*, dalla taratura: il colpo è più vicino alla media dei dritti
     * o a quella dei rovesci. Molto più sicuro del riconoscimento del braccialetto, che arriva anche dopo. Null se la
     * taratura non ha sia il dritto sia il rovescio.
     */
    fun strokeKind(cal: ArenaAim?, f: List<Double>): Int? {
        if (cal == null || !cal.ready(true) || !cal.ready(false)) return null
        val fore = (groups(true).toList()).flatMap { cal.examples.getValue(it) }
        val back = (groups(false).toList()).flatMap { cal.examples.getValue(it) }
        return if (dist(f, mean(fore)) <= dist(f, mean(back))) 0 else 1
    }

    /**
     * Quanto sono diversi i colpi incrociati e lungolinea della taratura, rispetto a quanto variano tra loro: sotto 1
     * il braccialetto li distingue a fatica.
     */
    fun separation(cal: ArenaAim, fore: Boolean): Double? {
        if (!cal.ready(fore)) return null
        val (cross, line) = groups(fore)
        val a = cal.examples.getValue(cross)
        val b = cal.examples.getValue(line)
        val ma = mean(a)
        val mb = mean(b)
        val spread = (a.map { dist(it, ma) } + b.map { dist(it, mb) }).average()
        return dist(ma, mb) / maxOf(spread, 0.05)
    }

    private fun dot(a: List<Double>, b: List<Double>) = a.indices.sumOf { a[it] * b[it] }
    private fun norm(a: List<Double>) = kotlin.math.sqrt(dot(a, a))
    private fun unit(a: List<Double>): List<Double> = norm(a).let { n -> if (n < 1e-6) List(a.size) { 0.0 } else a.map { it / n } }
    private fun dist(a: List<Double>, b: List<Double>) = kotlin.math.sqrt(a.indices.sumOf { (a[it] - b[it]).let { d -> d * d } })
    private fun mean(l: List<List<Double>>): List<Double> = List(l.first().size) { k -> l.sumOf { it[k] } / l.size }

    /** Impostazioni per la pagina: le riceve per prime ogni TV che si collega. */
    fun config(
        s: ArenaSettings, lang: String, name1: String, name2: String, band1: Boolean, band2: Boolean, needCal: Boolean = false,
    ): String =
        buildJsonObject {
            put("t", "cfg")
            put("lang", lang)
            put("level", s.level.coerceIn(1, 3))
            put("games", s.games.coerceIn(1, 9))
            put("strict", s.strict)
            put("voice", s.voice)
            put("vol", s.volume.coerceIn(0, 100))
            put("rev", REV)
            put("lagMs", tvLagMs(s.tvLag))
            put("two", s.twoPlayers)
            put("gfx", s.graphics.coerceIn(0, 2))
            // Manca la taratura dei colpi: la TV lo dice e non fa partire la partita.
            put("needCal", needCal)
            // Lanciapalle: solo contro il telefono.
            put("mode", if (s.twoPlayers) 0 else s.mode.coerceIn(0, 1))
            putJsonObject("drill") {
                put("kind", s.drillKind.coerceIn(0, 3))
                put("n", s.drillBalls.coerceIn(1, 99))
                put("pace", s.drillPace.coerceIn(0, 2))
                put("target", s.drillTarget.coerceIn(0, 3))
            }
            // Spostamenti con la fotocamera: solo contro il telefono.
            put("move", if (s.twoPlayers) 0 else s.move.coerceIn(0, 2))
            putJsonObject("p1") {
                put("name", name1)
                put("band", band1)
            }
            putJsonObject("p2") {
                put("name", name2)
                put("band", band2)
            }
        }.toString()

    /** Inizio di un colpo: [side] 1 o 2. Col firmware 2.6 anche l'effetto (se [spinOn]). */
    fun swing(side: Int, sw: RawSwing, spinOn: Boolean = false): String = buildJsonObject {
        put("t", "swing")
        put("side", side)
        put("s", Math.round(strength(sw.peakGyroDps) * 100) / 100.0)
        put("gyro", sw.peakGyroDps)
        put("after", sw.afterMs)
        val pose = sw.pose ?: return@buildJsonObject
        if (spinOn) spin(pose)?.let { put("spin", it) }
    }.toString()

    /**
     * Direzione decisa col polso, dal secondo SWING (a impatto avvenuto) e con la taratura [cal]: per il dritto e per
     * il rovescio, quale serve lo sa solo la TV, che corregge la palla appena partita. Null se non c'è niente da dire.
     */
    fun aimLate(side: Int, sw: RawSwing, cal: ArenaAim?, dirOn: Boolean = true): String? {
        val f = sw.pose?.let { aimFeatures(it) } ?: return null
        val fore = if (dirOn) aim(cal, true, f) else null
        val back = if (dirOn) aim(cal, false, f) else null
        val kind = strokeKind(cal, f)
        if (fore == null && back == null && kind == null) return null
        return buildJsonObject {
            put("t", "aim")
            put("side", side)
            fore?.let { put("dirF", it) }
            back?.let { put("dirB", it) }
            // Dritto o rovescio dalla taratura: per "Conta solo il colpo giusto", al posto del braccialetto.
            kind?.let { put("k", it) }
        }.toString()
    }

    /** Colpo riconosciuto (arriva ~0,4 s dopo l'inizio): "k" come BandProtocol.STROKE_*, 255 = sconosciuto. */
    fun stroke(side: Int, st: RawStroke): String = buildJsonObject {
        put("t", "stroke")
        put("side", side)
        put("k", st.stroke)
        put("conf", st.confidence)
        put("gyro", st.peakGyroDps)
    }.toString()

    /** Tasto del braccialetto: KEY1 avvia o fa la rivincita, KEY2 mette in pausa. */
    fun key(side: Int, type: Int): String = buildJsonObject {
        put("t", "key")
        put("side", side)
        put("k", if (type == BandProtocol.EVT_UNDO) 2 else 1)
    }.toString()

    /** Dove sta il Giocatore 1 nell'inquadratura: -0,5 bordo alla sua sinistra, +0,5 alla sua destra (vedi [ArenaTracker]). */
    fun pos(p: ArenaTracker.Pos): String = buildJsonObject {
        put("t", "pos")
        put("side", 1)
        put("seen", p.seen)
        put("x", Math.round(p.x * 1000) / 1000.0)
    }.toString()

    /**
     * Anteprima della fotocamera sulla TV: c'è un'immagine nuova ([n], da chiedere a /arena/cam.jpg) e i punti del
     * corpo, in frazioni dell'immagine (x, y; null se non visto).
     */
    fun cam(n: Int, kp: Array<FloatArray>, w: Int, h: Int, minScore: Float): String = buildJsonObject {
        put("t", "cam")
        put("n", n)
        put("ar", Math.round(w * 100.0 / h) / 100.0)
        put("kp", kotlinx.serialization.json.buildJsonArray {
            for (p in kp) add(
                if (p[2] >= minScore) kotlinx.serialization.json.buildJsonArray {
                    add(kotlinx.serialization.json.JsonPrimitive(Math.round(p[0] * 1000.0 / w) / 1000.0))
                    add(kotlinx.serialization.json.JsonPrimitive(Math.round(p[1] * 1000.0 / h) / 1000.0))
                } else kotlinx.serialization.json.JsonNull,
            )
        })
    }.toString()

    /** Comando dal telefono: [action] "pause", "resume" o "start" (partita nuova da zero). */
    fun control(action: String): String = buildJsonObject {
        put("t", "ctl")
        put("a", action)
    }.toString()

    /** Il gioco si chiude dal telefono: la TV torna alla schermata d'attesa. */
    fun closed(): String = buildJsonObject { put("t", "closed") }.toString()
}
