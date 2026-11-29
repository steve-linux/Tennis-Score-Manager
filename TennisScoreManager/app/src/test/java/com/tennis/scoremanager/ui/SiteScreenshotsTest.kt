// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later
package com.tennis.scoremanager.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.tennis.scoremanager.HomeTab
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Role
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ble.BleManager
import com.tennis.scoremanager.ble.HeartRateManager
import com.tennis.scoremanager.data.BookingKind
import com.tennis.scoremanager.data.CoachLesson
import com.tennis.scoremanager.data.CourtBooking
import com.tennis.scoremanager.data.CourtInfo
import com.tennis.scoremanager.data.Course
import com.tennis.scoremanager.data.CourseSlot
import com.tennis.scoremanager.data.LessonPack
import com.tennis.scoremanager.data.Membership
import com.tennis.scoremanager.data.PlayerProfile
import com.tennis.scoremanager.data.Storage
import com.tennis.scoremanager.data.Surface
import com.tennis.scoremanager.model.Lang
import com.tennis.scoremanager.voice.Announcer
import com.tennis.scoremanager.voice.VoicePack
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Le schermate nuove per il sito (Gioca, Allenati, raccolta di esercizi, TSM Arena, Allenatore, Circolo), in ogni
 * lingua, con nomi inventati. Non gira con gli altri test: solo con TSM_SITE=1
 * (`TSM_SITE=1 ./gradlew :app:testDebugUnitTest --tests '*SiteScreenshotsTest*'`); le immagini finiscono in
 * build/site-screens/<lingua>, poi deliver/make_site_images.py le ritaglia e le copia in website/img.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi", application = Application::class)
class SiteScreenshotsTest(private val lang: Lang) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun langs() = Lang.entries.map { arrayOf<Any>(it) }
    }

    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val out = File("build/site-screens/${lang.name.lowercase()}").apply { mkdirs() }

    private fun shot(name: String) {
        repeat(3) { ShadowLooper.idleMainLooper(300, TimeUnit.MILLISECONDS); rule.mainClock.advanceTimeBy(500) }
        // La schermata e, sopra, le finestre aperte (l'esercizio, un dialogo) con l'ombra come sul telefono.
        val main = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(main.width, main.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        main.draw(canvas)
        val wmg = Class.forName("android.view.WindowManagerGlobal")
        val inst = wmg.getMethod("getInstance").invoke(null)
        @Suppress("UNCHECKED_CAST")
        val views = (wmg.getDeclaredField("mViews").apply { isAccessible = true }.get(inst) as List<android.view.View>).toList()
        for (v in views) {
            if (v === main || !v.isShown || v.width == 0) continue
            canvas.drawColor(0x99000000.toInt())
            val at = IntArray(2).also { v.getLocationOnScreen(it) }
            canvas.save(); canvas.translate(at[0].toFloat(), at[1].toFloat()); v.draw(canvas); canvas.restore()
        }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Oggi alle [h]:[m]. */
    private fun today(h: Int, m: Int = 0, days: Int = 0): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, days); set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    /** Un socio inventato in regola (tessera dell'anno, certificato, privacy, un contatto); [medicalDays] dopo scade il certificato. */
    private fun person(id: String, first: String, last: String, student: Boolean = false, medicalDays: Int = 200) = PlayerProfile(
        id = id, name = "$first $last", firstName = first, lastName = last, student = student, createdAt = today(9, days = -60),
        email = "${first.lowercase()}.${last.lowercase()}@example.org",
        member = Membership(
            since = today(9, days = -300), number = id.takeLast(3), fitpNumber = "0" + id.takeLast(3) + "41",
            fitpCard = com.tennis.scoremanager.data.FitpCard.NON_AGONIST, fitpYear = Calendar.getInstance().get(Calendar.YEAR),
            medical = com.tennis.scoremanager.data.MedicalKind.NON_AGONISTIC, medicalUntil = today(23, days = medicalDays),
            privacyAt = today(9, days = -300), photosOk = true,
        ),
    )

    @Test fun screens() {
        assumeTrue("solo con TSM_SITE=1", System.getenv("TSM_SITE") == "1")
        app.getSharedPreferences("tsm", Context.MODE_PRIVATE).edit().putString("active_role", Role.PLAYER.name).commit()
        val voice = VoicePack(app)
        val ble = BleManager(app)
        val c = MatchController(app, Storage(app), ble, HeartRateManager(app, ble), voice, Announcer(app, voice))
        c.updateOptions { it.copy(lang = lang, audio = false) }
        c.storage.myName = "Andrea Rossi"
        c.storage.clubName = "Tennis Club"
        c.storage.onboarded = true
        c.storage.autoBackupNoticeSeen = true
        c.storage.playerFeaturesSeen = true
        c.storage.clubFeaturesSeen = true
        c.storage.setFirstStepsHidden(Role.COACH.name)
        c.storage.setFirstStepsHidden(Role.CLUB.name)

        // Soci e allievi inventati.
        val people = listOf(
            person("p001", "Andrea", "Rossi"),
            person("p002", "Giulia", "Conti", student = true),
            person("p003", "Marco", "Ferri", student = true),
            person("p004", "Sara", "Gallo", student = true),
            person("p005", "Luca", "Moretti", student = true),
            person("p006", "Paolo", "Ricci"),
            person("p007", "Elena", "Costa"),
            person("p008", "Davide", "Greco"),
            person("p009", "Chiara", "Lombardi", medicalDays = 12),
        )
        c.savePlayers(people)

        // Allenatore: lezioni di oggi e domani, pacchetti, un corso suo.
        val co = c.coaching
        co.saveLesson(CoachLesson("l1", today(17), 60, listOf("p002"), place = "Campo 2"))
        co.saveLesson(CoachLesson("l2", today(18), 60, listOf("p003", "p004"), place = "Campo 2"))
        co.saveLesson(CoachLesson("l3", today(19), 60, listOf("p005"), place = "Campo 1"))
        co.saveLesson(CoachLesson("l4", today(16, days = 1), 60, listOf("p002"), place = "Campo 2"))
        co.saveLesson(CoachLesson("l0", today(17, days = -2), 60, listOf("p002"), place = "Campo 2", done = true))
        co.savePack(LessonPack("k1", "p002", 10, 25_000, today(10, days = -20), paidAt = today(10, days = -20), receipt = "2026/001"))
        co.savePack(LessonPack("k2", "p003", 5, 13_000, today(10, days = -5)))
        co.addDiary("p002", "Dritto incrociato più profondo; servizio kick da rivedere.", today(18, days = -2))
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        co.saveCoachOwnCourse(
            Course("c1", "Under 12", students = listOf("p004", "p005"), slots = listOf(CourseSlot(dow, 15 * 60, 90, "Campo 3")),
                from = today(9, days = -40), to = today(9, days = 150), maxStudents = 6),
            null,
        )

        // Circolo: tre campi e le prenotazioni di oggi.
        c.planning.addCourt(CourtInfo("Campo 1", Surface.CLAY, centsPerHour = 1_200, centsPerHourLights = 1_600))
        c.planning.addCourt(CourtInfo("Campo 2", Surface.CLAY, centsPerHour = 1_200, centsPerHourLights = 1_600))
        c.planning.addCourt(CourtInfo("Campo 3", Surface.HARD, covered = true, centsPerHour = 1_600, centsPerHourLights = 2_000))
        fun book(id: String, court: String, h: Int, who: List<String>, cents: Int = 1_200, kind: BookingKind = BookingKind.PLAY) =
            c.planning.saveBooking(CourtBooking(id, court, today(h), 60, kind, players = who, cents = cents), 1, cents > 0)
        book("b1", "Campo 1", 9, listOf("p006", "p007"))
        book("b2", "Campo 1", 11, listOf("p008", "p009"))
        book("b3", "Campo 3", 10, listOf("p001", "p006"), 1_600)
        book("b4", "Campo 2", 17, listOf("p002"), 0, BookingKind.LESSON)
        book("b5", "Campo 2", 18, listOf("p003", "p004"), 0, BookingKind.LESSON)
        book("b6", "Campo 1", 19, listOf("p007", "p009", "p008", "p006"), 1_600)
        book("b7", "Campo 3", 20, listOf("p001", "p008"), 2_000)

        rule.setContent {
            val options by c.options.collectAsState()
            TsmTheme { CompositionLocalProvider(LocalStrings provides stringsFor(options.lang)) { AppRoot(c) } }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false

        // Tu.
        c.home(HomeTab.PLAY); shot("gioca")
        c.home(HomeTab.TRAIN); shot("allenati")
        c.go(Screen.DRILL_LIBRARY); shot("raccolta")
        runCatching {
            // L'app ignora un tocco troppo vicino al cambio di schermata.
            ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS); rule.mainClock.advanceTimeBy(2_000)
            rule.onAllNodesWithText(firstDrillTitle(lang), substring = false)[0].performClick()
            shot("esercizio")
        }
        c.home(HomeTab.PLAY)
        runCatching { c.openArena(); shot("arena") }
        c.home(HomeTab.PLAY)

        // Allenatore.
        c.setRole(Role.COACH)
        c.home(HomeTab.COACH_TODAY); shot("allenatore")
        c.home(HomeTab.STUDENTS); shot("allievi")
        c.openStudent("p002"); shot("allievo")
        c.home(HomeTab.COACH_TODAY)

        // Circolo.
        c.setRole(Role.CLUB)
        c.home(HomeTab.TODAY); shot("circolo")
        c.planning.openCourtsPlan(); shot("planning")
    }

    /** Il titolo del primo esercizio della raccolta, nella lingua delle foto. */
    private fun firstDrillTitle(lang: Lang): String =
        com.tennis.scoremanager.data.DrillLibrary.texts(app.assets.open("drills/${lang.code}.json").bufferedReader().readText())
            .getValue(com.tennis.scoremanager.data.DrillLibrary.ITEMS.first().id).name
}
