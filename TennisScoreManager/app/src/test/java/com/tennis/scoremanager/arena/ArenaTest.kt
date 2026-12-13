// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.arena

import com.tennis.scoremanager.ble.BandProtocol
import com.tennis.scoremanager.ble.BandSettings
import com.tennis.scoremanager.ble.RawSwing
import com.tennis.scoremanager.ble.SwingPose
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TSM Arena: SWING del firmware 2.5 (sendSwing() in TSM_Band.ino) e messaggi per arena.html. */
class ArenaTest {

    @Test
    fun parseSwingLikeTheFirmwareSendsIt() {
        // sequenza 7, 1480 °/s, 12,34 g, 30 ms dalla soglia, accensione 0xA1B2C3D4
        val b = byteArrayOf(
            7, 0xC8.toByte(), 0x05, 0xD2.toByte(), 0x04, 30,
            0xD4.toByte(), 0xC3.toByte(), 0xB2.toByte(), 0xA1.toByte(),
        )
        val r = BandProtocol.parseSwing(b)!!
        assertEquals(7, r.seq)
        assertEquals(1480, r.peakGyroDps)
        assertEquals(12.34, r.peakAccelG, 1e-9)
        assertEquals(30, r.afterMs)
        assertEquals(0xA1B2C3D4L, r.boot)
        assertNull(BandProtocol.parseSwing(b.copyOf(9)))
    }

    @Test
    fun arenaCommand() {
        assertEquals("A|1", BandProtocol.arena(true))
        assertEquals("A|0", BandProtocol.arena(false))
    }

    @Test
    fun arenaNeedsFirmware25() {
        assertTrue(BandSettings(firmware = "2.5").supportsArena)
        assertTrue(BandSettings(firmware = "2.5.1").supportsArena)
        assertTrue(BandSettings(firmware = "3.0").supportsArena)
        assertFalse(BandSettings(firmware = "2.4").supportsArena)
        assertTrue(BandSettings(firmware = "2.10").supportsArena)
        assertFalse(BandSettings(firmware = "").supportsArena)
        assertFalse(BandSettings(firmware = "beta").supportsArena)
    }

    @Test
    fun strengthGrowsWithTheWristAndStaysInRange() {
        assertEquals(0.15, Arena.strength(0), 1e-9)
        assertEquals(0.15, Arena.strength(450), 1e-9)
        assertEquals(0.5, Arena.strength(1000), 1e-9)
        assertEquals(1.0, Arena.strength(1600), 1e-9)
        assertEquals(1.0, Arena.strength(4000), 1e-9)
    }

    @Test
    fun messagesForThePage() {
        val cfg = Json.parseToJsonElement(
            Arena.config(ArenaSettings(level = 3, games = 5, twoPlayers = true, tvLag = 2), "de", "Rossi", "Bianchi", true, false),
        ).jsonObject
        assertEquals("cfg", cfg["t"]!!.jsonPrimitive.content)
        assertEquals("de", cfg["lang"]!!.jsonPrimitive.content)
        assertEquals(3, cfg["level"]!!.jsonPrimitive.int)
        assertEquals(5, cfg["games"]!!.jsonPrimitive.int)
        assertEquals(Arena.tvLagMs(2), cfg["lagMs"]!!.jsonPrimitive.int)
        assertTrue(cfg["two"]!!.jsonPrimitive.boolean)
        assertEquals("Rossi", cfg["p1"]!!.jsonObject["name"]!!.jsonPrimitive.content)
        assertFalse(cfg["p2"]!!.jsonObject["band"]!!.jsonPrimitive.boolean)
        assertEquals(2, cfg["gfx"]!!.jsonPrimitive.int)  // 3D realistica, se la TV ce la fa
        val flat = Json.parseToJsonElement(Arena.config(ArenaSettings(graphics = 0), "it", "A", "B", false, false)).jsonObject
        assertEquals(0, flat["gfx"]!!.jsonPrimitive.int)

        val sw = Json.parseToJsonElement(Arena.swing(2, RawSwing(1, 1000, 3.0, 30, 0))).jsonObject
        assertEquals("swing", sw["t"]!!.jsonPrimitive.content)
        assertEquals(2, sw["side"]!!.jsonPrimitive.int)
        assertEquals(0.5, sw["s"]!!.jsonPrimitive.double, 1e-9)

        val key = Json.parseToJsonElement(Arena.key(1, BandProtocol.EVT_UNDO)).jsonObject
        assertEquals(2, key["k"]!!.jsonPrimitive.int)
        assertEquals(1, Json.parseToJsonElement(Arena.key(1, BandProtocol.EVT_POINT)).jsonObject["k"]!!.jsonPrimitive.int)
    }

    /** Comandi dal telefono (pausa, ripresa, partita nuova) e volume nelle impostazioni mandate alla TV. */
    @Test
    fun phoneControlsAndVolume() {
        for (a in listOf("pause", "resume", "start")) {
            val o = Json.parseToJsonElement(Arena.control(a)).jsonObject
            assertEquals("ctl", o["t"]!!.jsonPrimitive.content)
            assertEquals(a, o["a"]!!.jsonPrimitive.content)
        }
        fun vol(s: ArenaSettings) = Json.parseToJsonElement(Arena.config(s, "it", "A", "B", true, false)).jsonObject["vol"]!!.jsonPrimitive.int
        assertEquals(80, vol(ArenaSettings()))
        assertEquals(35, vol(ArenaSettings(volume = 35)))
        assertEquals(100, vol(ArenaSettings(volume = 180)))
        // Le impostazioni salvate prima del volume si leggono ancora (volume di serie).
        assertEquals(80, Json { ignoreUnknownKeys = true }.decodeFromString(ArenaSettings.serializer(), "{\"level\":3}").volume)
    }

    @Test
    fun parseSwingWithWristPose() {
        // Firmware 2.6: dopo i 10 byte di prima, verticale (x127), giroscopio (16 °/s) e accelerometro (1/16 g).
        val b = byteArrayOf(
            7, 0xC8.toByte(), 0x05, 0xD2.toByte(), 0x04, 30, 0xD4.toByte(), 0xC3.toByte(), 0xB2.toByte(), 0xA1.toByte(),
            0, 0, 127, -50, 20, 0, 16, -32, 40,
        )
        val p = BandProtocol.parseSwing(b)!!.pose!!
        assertEquals(listOf(0.0, 0.0, 1.0), p.up)
        assertEquals(listOf(-800.0, 320.0, 0.0), p.gyro)
        assertEquals(listOf(1.0, -2.0, 2.5), p.acc)
        // Il firmware 2.5 manda solo i primi 10: niente polso.
        assertNull(BandProtocol.parseSwing(b.copyOf(10))!!.pose)
        assertFalse(BandProtocol.parseSwing(b)!!.late)
        assertTrue(BandSettings(firmware = "2.6").supportsArenaWrist)
        assertFalse(BandSettings(firmware = "2.5").supportsArenaWrist)
        // Il secondo SWING (28 byte): in più coda di giroscopio e accelerometro e giroscopio al picco.
        val late = BandProtocol.parseSwing(b + byteArrayOf(10, 0, -10, 0, 32, -16, 100, -100, 0))!!
        assertTrue(late.late)
        assertEquals(listOf(160.0, 0.0, -160.0), late.pose!!.tailGyro)
        assertEquals(listOf(0.0, 2.0, -1.0), late.pose!!.tailAcc)
        assertEquals(listOf(1600.0, -1600.0, 0.0), late.pose!!.peakGyro)
    }

    private fun pose(up: List<Double>, lin: List<Double>, gyro: List<Double> = listOf(0.0, 0.0, 900.0)) =
        SwingPose(up, gyro, lin.indices.map { lin[it] + up[it] })

    /** Come [pose] ma il secondo SWING, con la coda e il picco uguali al gesto intero. */
    private fun latePose(up: List<Double>, lin: List<Double>, gyro: List<Double>): SwingPose {
        val p = pose(up, lin, gyro)
        return p.copy(tailGyro = gyro, tailAcc = p.acc, peakGyro = gyro)
    }

    @Test
    fun spinFromHowTheHandStarts() {
        val up = listOf(0.0, 0.0, 1.0)
        // dal basso verso l'alto: top; dall'alto verso il basso: back; in orizzontale: piatto
        assertEquals(1.0, Arena.spin(pose(up, listOf(2.0, 0.0, 2.0)))!!, 1e-9)
        assertEquals(-1.0, Arena.spin(pose(up, listOf(2.0, 0.0, -2.0)))!!, 1e-9)
        assertEquals(0.0, Arena.spin(pose(up, listOf(3.0, 0.0, 0.2)))!!, 1e-9)
        // Non dipende da come è messo il braccialetto: stessa cosa con la verticale su un altro asse.
        assertEquals(1.0, Arena.spin(pose(listOf(1.0, 0.0, 0.0), listOf(2.0, 0.0, 2.0)))!!, 1e-9)
        // Verticale non trovata: niente effetto.
        assertNull(Arena.spin(pose(listOf(0.0, 0.0, 0.0), listOf(2.0, 0.0, 2.0))))
    }

    @Test
    fun aimFromCalibration() {
        val up = listOf(0.0, 0.0, 1.0)
        val cross = latePose(up, listOf(2.0, 1.0, 0.0), listOf(0.0, 0.0, 900.0))
        val line = latePose(up, listOf(2.0, -1.0, 0.0), listOf(0.0, 300.0, 800.0))
        // Il primo SWING non basta per la direzione.
        assertNull(Arena.aimFeatures(pose(up, listOf(2.0, 1.0, 0.0))))
        val fc = Arena.aimFeatures(cross)!!
        val fl = Arena.aimFeatures(line)!!
        assertEquals(Arena.AIM_FEATURES, fc.size)
        val cal = ArenaAim(v = Arena.AIM_VERSION, examples = mapOf(Arena.AIM_FORE_CROSS to List(3) { fc }, Arena.AIM_FORE_LINE to List(3) { fl }))
        assertTrue(cal.ready(true))
        assertFalse(cal.ready(false))
        assertEquals(1.0, Arena.aim(cal, true, fc)!!, 1e-9)
        assertEquals(-1.0, Arena.aim(cal, true, fl)!!, 1e-9)
        // Rovescio non tarato: decide il tempo.
        assertNull(Arena.aim(cal, false, fc))
        assertNull(Arena.aim(null, true, fc))
        // Primo SWING: l'effetto; secondo: la direzione del dritto, niente rovescio.
        val sw = RawSwing(1, 1200, 5.0, 30, 1, cross)
        val o = Json.parseToJsonElement(Arena.swing(1, sw, spinOn = true)).jsonObject
        assertEquals(0.0, o["spin"]!!.jsonPrimitive.double, 1e-9)
        assertNull(o["dirF"])
        val a = Json.parseToJsonElement(Arena.aimLate(1, sw.copy(late = true), cal)!!).jsonObject
        assertEquals("aim", a["t"]!!.jsonPrimitive.content)
        assertEquals(1.0, a["dirF"]!!.jsonPrimitive.double, 1e-9)
        assertNull(a["dirB"])
        // Effetto spento, senza taratura, firmware vecchio: niente.
        assertNull(Json.parseToJsonElement(Arena.swing(1, sw, spinOn = false)).jsonObject["spin"])
        assertNull(Arena.aimLate(1, sw, null))
        assertNull(Arena.aimLate(1, sw.copy(pose = null), cal))
        // Dritto o rovescio dalla taratura: solo se ci sono tutti e due.
        assertNull(Arena.strokeKind(cal, fc))
        val back = latePose(up, listOf(-2.0, 0.0, 0.0), listOf(0.0, -900.0, 0.0))
        val fb = Arena.aimFeatures(back)!!
        val both = ArenaAim(v = Arena.AIM_VERSION, examples = cal.examples + mapOf(Arena.AIM_BACK_CROSS to List(3) { fb }, Arena.AIM_BACK_LINE to List(3) { fb }))
        assertEquals(0, Arena.strokeKind(both, fl))
        assertEquals(1, Arena.strokeKind(both, fb))
        val k = Json.parseToJsonElement(Arena.aimLate(1, RawSwing(1, 1200, 5.0, 120, 1, back, late = true), both, dirOn = false)!!).jsonObject
        assertEquals(1, k["k"]!!.jsonPrimitive.int)
        assertNull(k["dirB"])
        // Tarature fatte con le misure di prima (versione diversa): da rifare.
        assertFalse(cal.copy(v = 1).ready(true))
        // Tarature fatte con le misure vecchie (9 numeri): da rifare.
        assertFalse(ArenaAim(v = Arena.AIM_VERSION, examples = mapOf(0 to List(3) { fc.take(9) }, 1 to List(3) { fl.take(9) })).ready(true))
        // Gesti uguali: separazione bassa.
        val same = ArenaAim(v = Arena.AIM_VERSION, examples = mapOf(Arena.AIM_FORE_CROSS to List(3) { fc }, Arena.AIM_FORE_LINE to listOf(fc, fl, fc)))
        assertTrue(Arena.separation(same, true)!! < Arena.separation(cal, true)!!)
        // Le tarature si salvano e si rileggono.
        val js = Json.encodeToString(ArenaSettings.serializer(), ArenaSettings(aims = mapOf("me" to cal)))
        assertEquals(cal, Json.decodeFromString(ArenaSettings.serializer(), js).aims["me"])
    }

    @Test
    fun tvKnowsWhenCalibrationIsMissing() {
        fun need(v: Boolean) = Json.parseToJsonElement(Arena.config(ArenaSettings(), "it", "A", "B", true, false, needCal = v))
            .jsonObject["needCal"]!!.jsonPrimitive.boolean
        assertTrue(need(true))
        assertFalse(need(false))
    }

    @Test
    fun positionFromTheCamera() {
        fun kp(cx: Float) = Array(17) { floatArrayOf(0f, 0f, 0f) }.also {
            for (i in listOf(com.tennis.scoremanager.data.ServePose.L_SHOULDER, com.tennis.scoremanager.data.ServePose.R_SHOULDER)) it[i] = floatArrayOf(cx, 100f, 0.9f)
            for (i in listOf(com.tennis.scoremanager.data.ServePose.L_HIP, com.tennis.scoremanager.data.ServePose.R_HIP)) it[i] = floatArrayOf(cx, 200f, 0.9f)
        }
        // Il centro di spalle e anche, in pixel: la TV lo usa come frazione dell'inquadratura (i bordi sono le righe).
        assertEquals(120.0, ArenaTracker.position(kp(120f))!!, 1e-9)
        // Busto che non si vede: niente.
        assertNull(ArenaTracker.position(Array(17) { floatArrayOf(0f, 0f, 0f) }))
        // Alla TV: dove sta nell'inquadratura, al millesimo, e gli spostamenti (mai nella partita a due).
        val o = Json.parseToJsonElement(Arena.pos(ArenaTracker.Pos(true, 0.1234, 12.0))).jsonObject
        assertEquals("pos", o["t"]!!.jsonPrimitive.content)
        assertEquals(0.123, o["x"]!!.jsonPrimitive.double, 1e-9)
        fun move(s: ArenaSettings) = Json.parseToJsonElement(Arena.config(s, "it", "A", "B", true, false)).jsonObject["move"]!!.jsonPrimitive.int
        assertEquals(2, move(ArenaSettings(move = 2)))
        assertEquals(0, move(ArenaSettings(move = 2, twoPlayers = true)))
    }

    @Test
    fun ballMachineSettingsGoToTheTv() {
        fun cfg(s: ArenaSettings) = Json.parseToJsonElement(Arena.config(s, "it", "A", "B", true, false)).jsonObject
        val o = cfg(ArenaSettings(mode = 1, drillKind = 1, drillBalls = 30, drillPace = 2, drillTarget = 3))
        assertEquals(1, o["mode"]!!.jsonPrimitive.int)
        val d = o["drill"]!!.jsonObject
        assertEquals(1, d["kind"]!!.jsonPrimitive.int)
        assertEquals(30, d["n"]!!.jsonPrimitive.int)
        assertEquals(2, d["pace"]!!.jsonPrimitive.int)
        assertEquals(3, d["target"]!!.jsonPrimitive.int)
        // In due si gioca sempre la partita.
        assertEquals(0, cfg(ArenaSettings(mode = 1, twoPlayers = true))["mode"]!!.jsonPrimitive.int)
    }
}
