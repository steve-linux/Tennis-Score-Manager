// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tennis.scoremanager.data.PlayMode
import com.tennis.scoremanager.ui.AppRoot
import com.tennis.scoremanager.ui.LocalStrings
import com.tennis.scoremanager.ui.TsmTheme
import com.tennis.scoremanager.ui.stringsFor
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val controller: MatchController get() = (application as TsmApp).controller

    /** La notifica di una prenotazione online apre il planning sul suo giorno; quella di un promemoria, dove serve. */
    private fun openFromNotification(i: android.content.Intent?) {
        i?.getStringExtra(com.tennis.scoremanager.service.RemindersJob.EXTRA_TARGET)?.let { target ->
            i.removeExtra(com.tennis.scoremanager.service.RemindersJob.EXTRA_TARGET)
            when {
                target == "inbox" -> controller.mailbox.openInbox()
                target == "lessons" -> controller.coaching.openLessons()
                // Dal widget della schermata Home.
                target == "new_match" -> { controller.home(); controller.go(Screen.SETUP) }
                target == "book" -> controller.go(Screen.BOOK_COURT)
                target.startsWith("course:") -> controller.coaching.openCoachCourse(target.removePrefix("course:"))
            }
            return
        }
        if (i?.getBooleanExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_BOOK, false) == true) {
            i.removeExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_BOOK)
            // Da un nuovo annuncio: Compagni del suo circolo (lì si vede se è ancora aperto).
            val club = i.getStringExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_SEEK_CLUB)
            if (club != null) {
                i.removeExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_SEEK_CLUB)
                controller.book.selectBooking(club)
                val room = i.getStringExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_CHAT_ROOM)
                i.removeExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_CHAT_ROOM)
                if (room != null) controller.book.chatRequest.value = room else controller.book.bookTabRequest.value = 2
            }
            controller.go(Screen.BOOK_COURT)
            return
        }
        val day = i?.getLongExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_PLAN_DAY, 0L) ?: 0L
        if (day > 0) {
            i?.removeExtra(com.tennis.scoremanager.service.OnlineAlerts.EXTRA_PLAN_DAY)
            controller.serverArea.openPlanAt(day)
        }
    }

    /** Un file aperto o condiviso con TSM (la scheda partita della segreteria): lo legge e lo passa al controller. */
    private fun openFile(i: android.content.Intent?) {
        if (i == null || (i.action != android.content.Intent.ACTION_SEND && i.action != android.content.Intent.ACTION_VIEW)) return
        @Suppress("DEPRECATION")
        val uri = (if (i.action == android.content.Intent.ACTION_SEND) i.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM) else i.data) ?: return
        i.action = null
        lifecycleScope.launch {
            // Una scheda è piccola: oltre 256 KB non è una scheda.
            val text = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { contentResolver.openInputStream(uri)?.use { s -> s.readNBytesCompat(256 * 1024) }?.toString(Charsets.UTF_8) }.getOrNull()
            }
            controller.receiveCardText(text)
        }
    }

    private fun java.io.InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(8192)
        while (out.size() < max) { val n = read(buf); if (n < 0) break; out.write(buf, 0, minOf(n, max - out.size())) }
        return out.toByteArray()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openFromNotification(intent)
        openFile(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Icona toccata con l'app già aperta da una notifica o da un file: Android mette una seconda schermata principale
        // sopra la telecamera, il tabellone o il video. Si chiude subito e torna quello che c'era (che resta acceso).
        if (!isTaskRoot && intent?.action == android.content.Intent.ACTION_MAIN && intent.hasCategory(android.content.Intent.CATEGORY_LAUNCHER)) {
            finish()
            return
        }
        controller.onActivityCreated()
        if (savedInstanceState == null) { openFromNotification(intent); openFile(intent) }
        // Tema sempre scuro: icone chiare nelle barre di sistema.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val options by controller.options.collectAsState()
            TsmTheme {
                CompositionLocalProvider(LocalStrings provides stringsFor(options.lang)) {
                    AppRoot(controller)
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    controller.screen.collect { s ->
                        // Schermo sempre acceso in attesa dell'inizio e durante la partita.
                        if (s == Screen.MATCH || s == Screen.START) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }
                launch {
                    controller.toasts.collect { Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show() }
                }
            }
        }
    }

    /** Tasti dei telecomandi Bluetooth (modalità Telecomandi): arrivano qui prima che diventino volume o clic. */
    @android.annotation.SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        controller.remotes.onKey(event) || super.dispatchKeyEvent(event)

    override fun onResume() {
        super.onResume()
        controller.envTick.value++
        controller.onForeground()
        controller.ble.refreshLocation()
        if (controller.options.value.mode == PlayMode.BANDS) controller.ble.reconnectAll()
    }

    override fun onStop() {
        super.onStop()
        controller.onBackground()
        // Lasciando l'app il widget mostra subito lezioni e prenotazioni aggiornate.
        runCatching { com.tennis.scoremanager.widget.TsmWidget.update(this) }
    }
}
