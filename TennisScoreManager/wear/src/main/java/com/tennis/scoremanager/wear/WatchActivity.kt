// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.Manifest
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.wear.ambient.AmbientLifecycleObserver
import kotlin.math.abs

/**
 * L'orologio come telecomando: il punteggio che manda il telefono, due tasti grandi (punto a chi porta l'orologio,
 * punto all'avversario) e uno scorrimento orizzontale per annullare. A fine game lo schermo diventa verde e vibra.
 * Quando il polso si abbassa passa allo schermo a riposo (nero, solo il punteggio) e resta nell'app.
 * Chiudendola il telefono vede il braccialetto spento.
 */
class WatchActivity : ComponentActivity() {
    private lateinit var band: WatchBand
    private val score = WatchScore()
    private val ui = Handler(Looper.getMainLooper())
    private var linked = false
    private var ambient = false

    private lateinit var root: FrameLayout
    private lateinit var status: TextView
    private lateinit var big: TextView
    private lateinit var line: TextView
    private lateinit var keys: LinearLayout
    private lateinit var meKey: TextView
    private lateinit var themKey: TextView
    private lateinit var hint: TextView
    private lateinit var flash: LinearLayout
    private lateinit var flashTitle: TextView
    private lateinit var flashBig: TextView
    private lateinit var flashLine: TextView
    private var statusNote: String? = null

    // Su Android 11 (Wear OS 3 dei primi orologi) il Bluetooth non chiede permessi a parte.
    private val perms = if (android.os.Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT) else emptyArray()

    private val dp get() = resources.displayMetrics.density

    private val ambientCallback = object : AmbientLifecycleObserver.AmbientLifecycleCallback {
        override fun onEnterAmbient(ambientDetails: AmbientLifecycleObserver.AmbientDetails) = setAmbient(true)
        override fun onExitAmbient() = setAmbient(false)
        override fun onUpdateAmbient() {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(AmbientLifecycleObserver(this, ambientCallback))
        setContentView(buildUi())
        render()
        band = WatchBand(this, onUpdate = { u -> runOnUiThread { onUpdate(u) } }, onLink = { on -> runOnUiThread { linked = on; render() } })
        if (perms.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }) begin() else requestPermissions(perms, 1)
        demo(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        demo(intent)
    }

    /**
     * Solo nelle build di prova: messaggi del telefono finti da adb, per l'emulatore e le schermate. Es.
     * adb shell am start -f 0x20000000 -n <pacchetto>/<attività> --ez linked true --es tsm "N|ROSSI|BIANCHI"
     */
    private fun demo(intent: Intent?) {
        if (intent == null || applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        if (intent.getBooleanExtra("linked", false)) { linked = true; render() }
        intent.getStringExtra("tsm")?.split(';')?.forEach { m -> WatchProtocol.parse(m)?.let(::onUpdate) }
        if (intent.getBooleanExtra("ambient", false)) setAmbient(true)
    }

    private fun pill(color: Int, left: Float, right: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadii = floatArrayOf(left, left, right, right, right, right, left, left)
    }

    private fun text(size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        textSize = size; setTextColor(color); gravity = Gravity.CENTER
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun buildUi(): View {
        val r = 60 * dp
        val s = 10 * dp
        status = text(12f, GREY).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        big = text(34f, Color.WHITE, bold = true).apply { maxLines = 1 }
        line = text(12f, LIME).apply { maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
        fun key(color: Int, left: Float, right: Float, type: Int) = text(14f, INK, bold = true).apply {
            background = pill(color, left, right)
            maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            setPadding((6 * dp).toInt(), 0, (6 * dp).toInt(), 0)
            setOnClickListener { tap(type) }
        }
        meKey = key(LIME, r, s, WatchProtocol.EVT_POINT)
        themKey = key(BLUE, s, r, WatchProtocol.EVT_POINT_OTHER)
        keys = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(meKey, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply { marginEnd = (2 * dp).toInt() })
            addView(themKey, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply { marginStart = (2 * dp).toInt() })
        }
        hint = text(11f, GREY).apply { text = getString(R.string.swipe_to_undo) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            // Sullo schermo tondo i bordi in alto e in basso sono stretti: margini più larghi lì.
            setPadding((22 * dp).toInt(), (20 * dp).toInt(), (22 * dp).toInt(), (14 * dp).toInt())
            addView(status, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = (14 * dp).toInt(); marginEnd = (14 * dp).toInt() })
            addView(big)
            addView(line, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(keys, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (60 * dp).toInt()).apply { topMargin = (6 * dp).toInt() })
            addView(hint, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = (5 * dp).toInt() })
        }
        flashTitle = text(14f, INK)
        flashBig = text(38f, INK, bold = true).apply { maxLines = 2; ellipsize = TextUtils.TruncateAt.END }
        flashLine = text(12f, INK).apply { maxLines = 2 }
        flash = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; visibility = View.GONE
            setPadding((24 * dp).toInt(), 0, (24 * dp).toInt(), 0)
            addView(flashTitle); addView(flashBig); addView(flashLine)
            // Un tocco lo chiude subito, per segnare il punto dopo senza aspettare.
            setOnClickListener { hideFlash() }
        }
        root = FrameLayout(this).apply {
            setBackgroundColor(BG)
            addView(column, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            addView(flash, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        }
        return root
    }

    @Deprecated("Basta questo: l'app non ha frammenti")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        @Suppress("DEPRECATION")
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) begin() else note(getString(R.string.needs_bluetooth), 0)
    }

    private fun begin() {
        if (!band.start()) note(getString(R.string.no_bluetooth), 0) else render()
    }

    private fun onUpdate(u: WatchProtocol.Update) {
        val f = score.apply(u)
        // Un punto nuovo: il lampo di fine game (se c'è ancora) ha già detto quello che doveva.
        if (u is WatchProtocol.Update.Point) hideFlash()
        render()
        ScoreTile.save(this, score.board, score.gamesLine(getString(R.string.set_word)))
        if (f == null) return
        val end = score.lastGameEnd
        val title = when {
            !f.game -> f.title
            end.winner == WatchScore.Winner.UNKNOWN -> getString(if (end.setEnded) R.string.set_title else R.string.game_title)
            else -> getString(
                if (end.setEnded) R.string.set_won else R.string.game_won,
                (if (end.winner == WatchScore.Winner.ME) score.board.me else score.board.them).ifBlank {
                    getString(if (end.winner == WatchScore.Winner.ME) R.string.me else R.string.them)
                },
            )
        }
        showFlash(title, f.big, f.line, f.seconds, f.game)
    }

    private fun showFlash(title: String, bigText: String, lineText: String, seconds: Int, game: Boolean) {
        ui.removeCallbacks(hideFlashRunnable)
        flashTitle.text = title; flashTitle.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
        flashBig.text = bigText
        flashLine.text = lineText; flashLine.visibility = if (lineText.isBlank()) View.GONE else View.VISIBLE
        val fg = if (game) INK else Color.WHITE
        listOf(flashTitle, flashBig, flashLine).forEach { it.setTextColor(if (ambient) GREY else fg) }
        flash.setBackgroundColor(if (ambient) Color.BLACK else if (game) LIME else BG_FLASH)
        flash.visibility = View.VISIBLE
        if (game) vibrate(longArrayOf(0, 250))
        ui.postDelayed(hideFlashRunnable, seconds * 1000L)
    }

    private val hideFlashRunnable = Runnable { hideFlash() }

    private fun hideFlash() {
        ui.removeCallbacks(hideFlashRunnable)
        flash.visibility = View.GONE
    }

    /** Una nota al posto dei nomi in alto: per [ms] millisecondi, o finché non cambia qualcosa se 0. */
    private fun note(text: String, ms: Long) {
        statusNote = text
        render()
        if (ms > 0) ui.postDelayed({ if (statusNote == text) { statusNote = null; render() } }, ms)
    }

    private fun render() {
        val b = score.board
        status.text = statusNote ?: when {
            !linked -> getString(R.string.waiting)
            b.me.isNotBlank() && b.them.isNotBlank() -> "${b.me} – ${b.them}"
            else -> getString(R.string.linked)
        }
        big.text = if (!b.hasScore) "–" else when (b.serving) {
            // Il pallino sta dalla parte di chi serve.
            true -> "●${b.myPoints}  ${b.theirPoints}"
            false -> "${b.myPoints}  ${b.theirPoints}●"
            null -> "${b.myPoints}  ${b.theirPoints}"
        }
        line.text = score.gamesLine(getString(R.string.set_word))
        meKey.text = b.me.ifBlank { getString(R.string.me) }
        themKey.text = b.them.ifBlank { getString(R.string.them) }
    }

    /** Schermo a riposo: nero, testi grigi e sottili, niente tasti (pochi pixel accesi, niente tocchi per sbaglio). */
    private fun setAmbient(on: Boolean) {
        ambient = on
        root.setBackgroundColor(if (on) Color.BLACK else BG)
        big.setTextColor(if (on) GREY_AMBIENT else Color.WHITE)
        big.typeface = if (on) Typeface.DEFAULT else Typeface.DEFAULT_BOLD
        line.setTextColor(if (on) GREY_AMBIENT else LIME)
        status.setTextColor(if (on) GREY_AMBIENT else GREY)
        keys.visibility = if (on) View.INVISIBLE else View.VISIBLE
        hint.visibility = if (on) View.INVISIBLE else View.VISIBLE
        if (on) hideFlash()
    }

    // Scorrimento orizzontale = annulla. Lo scorrimento a destra non chiude l'app (windowSwipeToDismiss spento nel tema):
    // a metà partita sarebbe facile farlo per sbaglio.
    private var downX = 0f
    private var downY = 0f

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = ev.x; downY = ev.y }
            MotionEvent.ACTION_UP -> {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (!ambient && abs(dx) > 48 * dp && abs(dx) > 1.5f * abs(dy)) {
                    // Il tasto sotto il dito non deve contare il punto.
                    ev.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(ev)
                    hideFlash()
                    tap(WatchProtocol.EVT_UNDO)
                    return true
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun tap(type: Int) {
        val ok = band.send(type)
        // Una vibrazione corta se il telefono c'è (due per annulla), una lunga doppia se nessuno ascolta.
        vibrate(
            when {
                !ok -> longArrayOf(0, 60, 80, 60)
                type == WatchProtocol.EVT_UNDO -> longArrayOf(0, 30, 60, 30)
                else -> longArrayOf(0, 40)
            },
        )
        if (!ok) note(getString(R.string.no_phone), 2_000)
        else if (type == WatchProtocol.EVT_UNDO) note(getString(R.string.undone), 1_500)
    }

    private fun vibrate(pattern: LongArray) {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }

    override fun onDestroy() {
        ui.removeCallbacksAndMessages(null)
        // Il telefono vede il braccialetto spento (come quando lo si spegne col tasto).
        runCatching { band.send(WatchProtocol.EVT_POWER_OFF, WatchProtocol.OFF_KEY) }
        band.stop()
        ScoreTile.clear(this)
        super.onDestroy()
    }

    private companion object {
        val BG = 0xFF0B1220.toInt()
        val BG_FLASH = 0xFF1E2940.toInt()
        val LIME = 0xFFC6F432.toInt()
        val BLUE = 0xFF5B8DEF.toInt()
        val INK = 0xFF0B1220.toInt()
        val GREY = 0xFF9AA8BD.toInt()
        val GREY_AMBIENT = 0xFFB0B0B0.toInt()
    }
}
