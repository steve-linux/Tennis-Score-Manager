// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later
package com.tennis.scoremanager.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Role
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ble.BleManager
import com.tennis.scoremanager.ble.HeartRateManager
import com.tennis.scoremanager.data.Storage
import com.tennis.scoremanager.model.Lang
import com.tennis.scoremanager.voice.Announcer
import com.tennis.scoremanager.voice.VoicePack
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode
import java.io.File

/**
 * Testi tagliati: ogni scheda e alcune schermate, in tedesco (le parole più lunghe) col carattere di sistema a 1,3×
 * su un telefono stretto (360 dp). Un testo che finisce coi puntini fa fallire il test (l'elenco va anche in
 * build/reports/testi-tagliati.txt): va accorciato o lasciato andare a capo.
 */
@RunWith(RobolectricTestRunner::class)
@ConscryptMode(ConscryptMode.Mode.OFF)
// Grafica vera: le misure dei testi sono quelle del telefono, non una stima.
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w360dp-h780dp-xxhdpi", application = Application::class)
class TextFitTest {
    @get:Rule val rule = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun controller(role: Role): MatchController {
        app.getSharedPreferences("tsm", Context.MODE_PRIVATE).edit().putString("active_role", role.name).commit()
        val voice = VoicePack(app)
        val ble = BleManager(app)
        return MatchController(app, Storage(app), ble, HeartRateManager(app, ble), voice, Announcer(app, voice)).also {
            it.updateOptions { o -> o.copy(lang = Lang.DE) }
            it.setRole(role)
        }
    }

    private data class Cut(val where: String, val text: String)

    /** I testi della schermata di adesso che non ci stanno. */
    private fun cuts(where: String): List<Cut> {
        val out = mutableListOf<Cut>()
        for (node in rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("ogni nodo") { true }, useUnmergedTree = true).fetchSemanticsNodes()) {
            val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: continue
            val results = mutableListOf<TextLayoutResult>()
            if (action.action?.invoke(results) != true) continue
            val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: continue
            // La larghezza "sforata" non dice niente qui (Robolectric misura anche i testi fuori schermo): contano i puntini.
            for (r in results) if (r.lineCount > 0 && r.isLineEllipsized(r.lineCount - 1)) out += Cut(where, text)
        }
        return out
    }

    private fun check(role: Role): List<Cut> {
        val c = controller(role)
        rule.setContent {
            val options by c.options.collectAsState()
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 1.3f)) {
                TsmTheme { CompositionLocalProvider(LocalStrings provides stringsFor(options.lang)) { AppRoot(c) } }
            }
        }
        rule.waitForIdle()
        val all = mutableListOf<Cut>()
        for (tab in role.tabs) {
            c.home(tab)
            rule.waitForIdle()
            all += cuts("$role/$tab")
        }
        for (s in listOf(Screen.SETUP, Screen.SETTINGS, Screen.DEVICES, Screen.VOICE, Screen.DATA, Screen.HELP, Screen.PLAYERS)) {
            c.go(s)
            rule.waitForIdle()
            all += cuts("$role/$s")
            c.home()
            rule.waitForIdle()
        }
        return all
    }

    private fun report(role: Role) {
        val cuts = check(role).distinct()
        val file = File("build/reports/testi-tagliati.txt")
        file.parentFile?.mkdirs()
        file.appendText(cuts.joinToString("") { "${it.where}: …${it.text}\n" })
        assertTrue("Testi tagliati coi puntini:\n" + cuts.joinToString("\n") { "${it.where}: ${it.text}" }, cuts.isEmpty())
    }

    @Test fun player() = report(Role.PLAYER)

    @Test fun coach() = report(Role.COACH)

    @Test fun club() = report(Role.CLUB)
}
