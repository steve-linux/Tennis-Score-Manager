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
import androidx.test.core.app.ApplicationProvider
import com.tennis.scoremanager.HomeTab
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Role
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ble.BleManager
import com.tennis.scoremanager.ble.HeartRateManager
import com.tennis.scoremanager.data.Storage
import com.tennis.scoremanager.model.Lang
import com.tennis.scoremanager.model.Side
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
import java.util.concurrent.TimeUnit

/**
 * Le schermate per F-Droid e per il sito, in ogni lingua, con nomi di prova (Rossi, Bianchi): Gioca, la partita,
 * il riepilogo e i Progressi. Non gira con gli altri test: solo con TSM_SCREENS=1
 * (`TSM_SCREENS=1 ./gradlew testDebugUnitTest --tests '*StoreScreenshotsTest*'`), poi deliver/make_store_images.py
 * ci mette sopra le scritte e le copia in fastlane.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi", application = Application::class)
class StoreScreenshotsTest(private val lang: Lang) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun langs() = Lang.entries.map { arrayOf<Any>(it) }
    }

    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val out = File("build/store-screens/${lang.name.lowercase()}").apply { mkdirs() }

    private fun shot(name: String) {
        // In partita l'orologio gira sempre: niente attesa "a riposo", si va avanti a mano e si fotografa.
        ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS)
        rule.mainClock.advanceTimeBy(1_500)
        // La finestra disegnata su un'immagine (captureToImage aspetterebbe una quiete che in partita non arriva).
        val v = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(bmp))
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun screens() {
        assumeTrue("solo con TSM_SCREENS=1", System.getenv("TSM_SCREENS") == "1")
        app.getSharedPreferences("tsm", Context.MODE_PRIVATE).edit().putString("active_role", Role.PLAYER.name).commit()
        val voice = VoicePack(app)
        val ble = BleManager(app)
        val c = MatchController(app, Storage(app), ble, HeartRateManager(app, ble), voice, Announcer(app, voice))
        c.updateOptions { it.copy(lang = lang, audio = false) }
        c.storage.myName = "Rossi"
        // Niente avvisi della prima volta nelle foto.
        c.storage.autoBackupNoticeSeen = true
        c.storage.playerFeaturesSeen = true
        c.storage.setFirstStepsHidden(Role.PLAYER.name)
        c.updateSetup { it.copy(p1a = "Rossi", p2a = "Bianchi", club = "Tennis Club", court = "1") }
        rule.setContent {
            val options by c.options.collectAsState()
            TsmTheme { CompositionLocalProvider(LocalStrings provides stringsFor(options.lang)) { AppRoot(c) } }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false

        // Una partita: 6-4, poi 3-2 e 30-15 nel secondo set.
        c.go(Screen.START)
        rule.mainClock.advanceTimeBy(500)
        c.startMatch()
        rule.mainClock.advanceTimeBy(500)
        // L'app ignora i tocchi troppo ravvicinati: tra un punto e l'altro passa un secondo e mezzo.
        fun point(side: Side) { ShadowLooper.idleMainLooper(1_500, TimeUnit.MILLISECONDS); c.awardPoint(side) }
        fun game(side: Side) = repeat(4) { point(side) }
        repeat(4) { game(Side.P1); game(Side.P2) }
        game(Side.P1); game(Side.P1)
        game(Side.P1); game(Side.P2); game(Side.P1); game(Side.P2); game(Side.P1)
        point(Side.P1); point(Side.P2); point(Side.P1)
        shot("2-partita")

        // Fino alla fine (6-4 6-2) e al riepilogo.
        repeat(3) { game(Side.P1) }
        rule.mainClock.advanceTimeBy(500)
        c.confirmEnd()
        shot("3-riepilogo")

        c.home(HomeTab.PLAY)
        // Lo storico si carica su un altro filo: si aspetta che arrivi, per il riquadro dell'ultima partita.
        c.refreshHistory()
        repeat(20) { if (c.history.value.isEmpty()) { Thread.sleep(100); ShadowLooper.idleMainLooper() } }
        shot("1-gioca")
        c.home(HomeTab.PROGRESS)
        shot("4-progressi")
    }
}
