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
import androidx.core.content.edit
import androidx.wear.ambient.AmbientLifecycleObserver
import kotlin.math.abs

/**
 * L'orologio come telecomando: il punteggio che manda il telefono, due tasti grandi (punto a chi porta l'orologio,
 * punto all'avversario) e uno scorrimento orizzontale per annullare. A fine game lo schermo diventa verde e vibra.
 * Quando il polso si abbassa passa allo schermo a riposo (nero, solo il punteggio) e resta nell'app.
 * Nelle pause (cambio campo, fine set, riscaldamento) il conto alla rovescia del telefono prende il posto del
 * punteggio e vibra alla fine; a fine partita resta il riepilogo con durata e battito. Col sensore il battito va
 * anche al telefono, come da una fascia. Chiudendola il telefono vede il braccialetto spento.
 */
class WatchActivity : ComponentActivity() {
    private lateinit var band: WatchBand
    private val score = WatchScore()
    private val ui = Handler(Looper.getMainLooper())
    private var linked = false
    private var ambient = false
    private lateinit var heart: WatchHeart
    /** Ultimo battito valido (0 = nessuno) e quelli della partita in corso, per il riepilogo. */
    private var bpm = 0
    private val matchHeart = HeartStats()
    /** Il riepilogo è sullo schermo: il battito dopo la partita non entra nella media. */
    private var matchOver = false
    /** Pausa in corso: lettera della pausa e fine (orologio monotono), null = nessuna. */
    private var timerKind: Char? = null
    private var timerEnd = 0L
    private var timerWarned = false
    /** Allenamento col telefono che filma: tasti Dentro/Fuori al posto dei nomi; null = partita. */
    private var training: WatchProtocol.Update.Training? = null
    /** Allenamento con la fascia e quando è arrivato (orologio monotono): da lì l'orologio conta i secondi. */
    private var workout: WatchProtocol.Update.Workout? = null
    private var workoutAt = 0L
    /** TSM Arena aperta sul telefono: l'orologio è la racchetta. */
    private var arena = false
    private var arenaSwings = 0
    private var arenaLast = 0
    private lateinit var swingSensor: WatchSwingSensor
    /** Riconoscimento dei colpi come il firmware 2.4: esempi salvati nell'orologio, impostazioni dal telefono. */
    private val classifier = StrokeClassifier()
    private var strokesOn = false
    private var strokeDisplay = true
    /** Colpo in calibrazione (0-3), -1 = nessuno. */
    private var calibrating = -1
    private var strokeIndex = 0
    private val strokePrefs by lazy { getSharedPreferences("strokes", MODE_PRIVATE) }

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
    private val btPerms = if (android.os.Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT) else emptyArray()
    // Il battito: da Wear OS 6 (Android 16) c'è il permesso a parte di Health Connect, prima BODY_SENSORS.
    private val heartPerm = if (android.os.Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEART_RATE" else Manifest.permission.BODY_SENSORS
    private fun granted(p: String) = checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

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
        loadStrokes()
        band = WatchBand(
            this,
            onUpdate = { u -> runOnUiThread { onUpdate(u) } },
            onLink = { on -> runOnUiThread { onLink(on) } },
            configText = { WatchProtocol.config(strokesOn, strokeDisplay, classifier.counts(), calibrating) },
            onConfig = { t -> runOnUiThread { applyConfig(t) } },
        )
        heart = WatchHeart(this) { b, contact -> runOnUiThread { onBeat(b, contact) } }
        // I campioni arrivano sul thread principale: il colpo parte subito, lo schermo dopo.
        swingSensor = WatchSwingSensor(this, onSwing = { sw -> if (arena) band.sendSwing(sw); onSwing(sw) }, onStroke = ::onStroke)
        val missing = (btPerms + if (heart.available) arrayOf(heartPerm) else emptyArray()).filterNot(::granted)
        if (missing.isEmpty()) begin() else requestPermissions(missing.toTypedArray(), 1)
        demo(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        demo(intent)
    }

    /**
     * Solo nelle build di prova: messaggi del telefono finti da adb, per l'emulatore e le schermate. Es.
     * adb shell am start -f 0x20000000 -n <pacchetto>/<attività> --ez linked true --es tsm "N|ROSSI|BIANCHI"
     * (--es config "sw=1" come se il telefono accendesse il riconoscimento dei colpi)
     */
    private fun demo(intent: Intent?) {
        if (intent == null || applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        if (intent.getBooleanExtra("linked", false)) { linked = true; render() }
        intent.getStringExtra("tsm")?.split(';')?.forEach { m -> WatchProtocol.parse(m)?.let(::onUpdate) }
        intent.getStringExtra("config")?.let(::applyConfig)
        intent.getIntExtra("swing", 0).takeIf { it > 0 }?.let { onSwing(SwingDetector.Swing(it, 2f, 30)) }
        intent.getIntExtra("bpm", 0).takeIf { it > 0 }?.let { onBeat(it, true) }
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
        // Il tasto destro: punto all'avversario in partita, Fuori in allenamento (KEY2 del braccialetto).
        themKey.setOnClickListener { tap(if (training != null || arena) WatchProtocol.EVT_UNDO else WatchProtocol.EVT_POINT_OTHER) }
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
        // Senza il permesso del battito il telecomando funziona lo stesso.
        if (btPerms.all(::granted)) begin() else note(getString(R.string.needs_bluetooth), 0)
    }

    private fun begin() {
        val withHeart = heart.available && granted(heartPerm) && heart.start()
        if (!band.start(heart = withHeart, swings = swingSensor.available)) note(getString(R.string.no_bluetooth), 0) else render()
        updateSensor()
    }

    private fun onLink(on: Boolean) {
        linked = on
        // Come il firmware: senza telefono Arena e calibrazione finiscono (il riconoscimento resta come impostato).
        if (!on && calibrating >= 0) { calibrating = -1; hideFlash(); updateSensor() }
        if (!on && arena) setArena(false) else render()
    }

    private fun onBeat(b: Int, contact: Boolean) {
        band.sendHeart(b, contact)
        bpm = if (contact) b else 0
        // Conta solo a partita in corso: dal primo punteggio al riepilogo.
        if (contact && score.board.hasScore && !matchOver) matchHeart.add(b)
        renderHeart()
        workout?.let { renderWorkout(it) }
    }

    private fun renderHeart() {
        hint.text = if (bpm > 0) "♥\uFE0E $bpm" else getString(R.string.swipe_to_undo)
        hint.setTextColor(if (ambient) GREY_AMBIENT else if (bpm > 0) HEART else GREY)
    }

    // ------------------------------------------------------------------ pause col conto alla rovescia

    private fun startTimer(kind: Char, seconds: Int) {
        ui.removeCallbacks(timerTick)
        if (seconds <= 0) { stopTimer(); return }
        timerKind = kind
        timerEnd = android.os.SystemClock.elapsedRealtime() + seconds * 1000L
        timerWarned = seconds <= 15
        timerTick.run()
    }

    private fun stopTimer() {
        ui.removeCallbacks(timerTick)
        if (timerKind == null) return
        timerKind = null
        render()
    }

    private fun timerLeft(): Int = ((timerEnd - android.os.SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)

    private val timerTick: Runnable = object : Runnable {
        override fun run() {
            if (timerKind == null) return
            val left = timerLeft()
            if (left == 0) {
                // Fine pausa: vibrazione lunga, si torna al punteggio.
                vibrate(longArrayOf(0, 500, 150, 500))
                stopTimer()
                return
            }
            if (left <= 15 && !timerWarned) {
                timerWarned = true
                vibrate(longArrayOf(0, 80, 100, 80))
            }
            render()
            ui.postDelayed(this, 1000L - (timerEnd - android.os.SystemClock.elapsedRealtime()).mod(1000L))
        }
    }

    private fun timerLabel(kind: Char): String = getString(
        when (kind) {
            'C' -> R.string.timer_changeover
            'S' -> R.string.timer_set
            'W' -> R.string.timer_warmup
            'M' -> R.string.timer_medical
            'T' -> R.string.timer_toilet
            else -> R.string.timer_walk
        },
    )

    // ------------------------------------------------------------------ TSM Arena

    /** Arena accesa: giroscopio al massimo e schermo sempre acceso (a riposo i sensori rallentano). Come il firmware, si spegne alla disconnessione. */
    private fun setArena(on: Boolean) {
        if (on == arena) return
        arena = on
        if (on) {
            arenaSwings = 0
            arenaLast = 0
            hideFlash()
            updateSensor()
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (!swingSensor.available) note(getString(R.string.arena_no_gyro), 0)
        } else {
            updateSensor()
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (statusNote == getString(R.string.arena_no_gyro)) statusNote = null
        }
        render()
    }

    // ------------------------------------------------------------------ colpi (come il firmware 2.4)

    /** I sensori girano solo se servono: Arena, riconoscimento acceso o calibrazione. */
    private fun updateSensor() {
        if (arena || strokesOn || calibrating >= 0) swingSensor.start() else swingSensor.stop()
    }

    private fun loadStrokes() {
        strokesOn = strokePrefs.getBoolean("sw", false)
        strokeDisplay = strokePrefs.getBoolean("swd", true)
        strokePrefs.getString("knn", null)?.let { runCatching { classifier.deserialize(android.util.Base64.decode(it, android.util.Base64.NO_WRAP)) } }
    }

    private fun saveStrokes() {
        strokePrefs.edit {
            putBoolean("sw", strokesOn).putBoolean("swd", strokeDisplay)
            putString("knn", android.util.Base64.encodeToString(classifier.serialize(), android.util.Base64.NO_WRAP))
        }
    }

    /** Il telefono ha cambiato le impostazioni (pannello del braccialetto, o l'allenamento che accende i colpi). */
    private fun applyConfig(text: String) {
        val (sw, swd) = WatchProtocol.parseConfig(text)
        strokesOn = sw ?: strokesOn
        strokeDisplay = swd ?: strokeDisplay
        saveStrokes()
        updateSensor()
        band.publishConfig()
    }

    private fun strokeName(stroke: Int): String = getString(
        when (stroke) {
            STROKE_FOREHAND -> R.string.stroke_forehand
            STROKE_BACKHAND -> R.string.stroke_backhand
            STROKE_SERVE -> R.string.stroke_serve
            else -> R.string.stroke_volley
        },
    )

    private fun showCalibration() {
        showFlash(strokeName(calibrating), "${classifier.count(calibrating)}/${StrokeClassifier.MAX_PER_CLASS}", getString(R.string.calibration), 60, game = false)
    }

    private fun onCalibration(u: WatchProtocol.Update) {
        when (u) {
            is WatchProtocol.Update.Calibrate -> {
                val was = calibrating
                calibrating = u.stroke ?: -1
                if (calibrating >= 0) showCalibration()
                else if (was >= 0) { hideFlash(); note(getString(R.string.calibration_ok), 1_500) }
            }
            WatchProtocol.Update.UndoExample -> if (classifier.removeLast()) { saveStrokes(); if (calibrating >= 0) showCalibration() }
            is WatchProtocol.Update.ClearExamples -> { classifier.clear(u.stroke); saveStrokes(); if (calibrating >= 0) showCalibration() }
            else -> return
        }
        updateSensor()
        band.publishConfig()
    }

    private fun onStroke(sw: StrokeSwing) {
        if (calibrating >= 0) {
            classifier.add(calibrating, sw.features)
            saveStrokes()
            vibrate(longArrayOf(0, 30))
            showCalibration()
            band.publishConfig()
            return
        }
        // In Arena senza calibrazione il colpo resterebbe sempre "?": il gioco usa già SWING.
        if (!strokesOn && (!arena || !classifier.ready)) return
        val r = classifier.classify(sw.features)
        strokeIndex = (strokeIndex + 1) and 0xFFFF
        band.sendStroke(strokeIndex, r, sw)
        if (strokeDisplay && linked && r.stroke != STROKE_UNKNOWN && !arena) {
            note("${strokeName(r.stroke)} ${Math.round(r.confidence * 100)}%", 1_200)
        }
    }

    private fun onSwing(sw: SwingDetector.Swing) {
        if (!arena) return
        arenaSwings++
        arenaLast = Math.round(SwingDetector.strength(sw.peakGyroDps) * 100)
        vibrate(longArrayOf(0, 20))
        render()
    }

    private fun renderArena() {
        status.text = statusNote ?: getString(R.string.arena)
        big.text = if (arenaSwings == 0) "–" else getString(R.string.arena_swings, arenaSwings)
        line.text = if (arenaSwings == 0) getString(R.string.arena_hint) else getString(R.string.arena_last, arenaLast)
        keys.visibility = if (ambient) View.INVISIBLE else View.VISIBLE
        meKey.visibility = View.VISIBLE
        themKey.visibility = View.VISIBLE
        meKey.text = getString(R.string.arena_play)
        themKey.text = getString(R.string.workout_pause_key)
        meKey.background = pill(LIME, 60 * dp, 10 * dp)
        themKey.background = pill(BLUE, 10 * dp, 60 * dp)
    }

    // ------------------------------------------------------------------ allenamento con la fascia

    private fun showWorkout(w: WatchProtocol.Update.Workout) {
        val before = workout
        workout = w
        workoutAt = android.os.SystemClock.elapsedRealtime()
        stopTimer()
        hideFlash()
        // Giro segnato (anche dal telefono): vibrazione corta; pausa e recupero: una più lunga.
        if (before != null && w.lap > before.lap) vibrate(longArrayOf(0, 60))
        else if (before != null && before.phase != w.phase) vibrate(longArrayOf(0, 150))
        ui.removeCallbacks(workoutTick)
        workoutTick.run()
    }

    private fun stopWorkout() {
        ui.removeCallbacks(workoutTick)
        if (workout == null) return
        workout = null
        render()
    }

    /** Secondi passati da quando è arrivato il messaggio (fermi in pausa). */
    private fun workoutSince(w: WatchProtocol.Update.Workout): Int =
        if (w.phase == 'P') 0 else ((android.os.SystemClock.elapsedRealtime() - workoutAt) / 1000).toInt()

    private val workoutTick: Runnable = object : Runnable {
        override fun run() {
            val w = workout ?: return
            render()
            ScoreTile.saveText(this@WatchActivity, status.text.toString(), big.text.toString(), line.text.toString(), live = true)
            if (w.phase != 'P') ui.postDelayed(this, 1000L - (android.os.SystemClock.elapsedRealtime() - workoutAt).mod(1000L))
        }
    }

    private fun renderWorkout(w: WatchProtocol.Update.Workout) {
        val since = workoutSince(w)
        status.text = statusNote ?: getString(
            when (w.phase) {
                'P' -> R.string.training_paused
                'C' -> R.string.workout_cooldown
                else -> R.string.workout
            },
        )
        val parts = mutableListOf<String>()
        if (w.phase == 'C') {
            big.text = countdownText((w.cooldownLeft - since).coerceAtLeast(0))
        } else {
            big.text = elapsedText(w.elapsedS + since)
            parts += getString(R.string.workout_lap, w.lap, countdownText(w.lapS + since))
        }
        heartZone(bpm, w.maxBpm)?.let { parts += getString(R.string.workout_zone, it) }
        line.text = parts.joinToString(" · ")
        // In recupero niente tasti: si sta fermi; in pausa solo Riprendi.
        keys.visibility = if (w.phase == 'C' || ambient) View.INVISIBLE else View.VISIBLE
        meKey.text = getString(R.string.workout_lap_key)
        meKey.visibility = if (w.phase == 'P') View.GONE else View.VISIBLE
        meKey.background = pill(LIME, 60 * dp, 10 * dp)
        themKey.visibility = View.VISIBLE
        themKey.text = getString(if (w.phase == 'P') R.string.training_resume else R.string.workout_pause_key)
        themKey.background = if (w.phase == 'P') pill(LIME, 60 * dp, 60 * dp) else pill(BLUE, 10 * dp, 60 * dp)
    }

    // ------------------------------------------------------------------ allenamento

    private fun showTraining(t: WatchProtocol.Update.Training) {
        val before = training
        training = t
        stopTimer()
        if (before?.paused != t.paused && before != null) vibrate(longArrayOf(0, 120))
        render()
        val (top, bigText, lineText) = trainingTexts(t)
        ScoreTile.saveText(this, top, bigText, lineText)
    }

    /** In alto il colpo (o Lezione, o In pausa), grande il conteggio, sotto la percentuale o i colpi segnati. */
    private fun trainingTexts(t: WatchProtocol.Update.Training): Triple<String, String, String> {
        val top = when {
            t.paused -> getString(R.string.training_paused)
            t.lesson -> getString(R.string.training_lesson)
            else -> t.label.ifBlank { getString(R.string.training) }
        }
        return if (t.lesson) {
            Triple(top, getString(R.string.training_shots, t.shots), if (t.marked > 0) getString(R.string.training_in, t.inPlay, t.marked) else "")
        } else {
            Triple(top, "${t.inPlay}/${t.marked}", if (t.marked > 0) "${Math.round(t.inPlay * 100.0 / t.marked)}%" else "")
        }
    }

    // ------------------------------------------------------------------ riepilogo

    private fun showResult(r: WatchProtocol.Update.Result) {
        stopTimer()
        matchOver = true
        val parts = mutableListOf<String>()
        if (r.minutes > 0) parts += durationText(r.minutes)
        matchHeart.average?.let { parts += getString(R.string.heart_summary, it, matchHeart.max) }
        val title = getString(
            when (r.won) {
                true -> R.string.result_won
                false -> R.string.result_lost
                null -> R.string.result_over
            },
        )
        val detail = parts.joinToString(" · ")
        // Resta finché non si tocca: è il momento di guardarlo, non di segnare.
        showFlash(title, r.result, detail, 0, game = false, bigSize = 26f)
        vibrate(longArrayOf(0, 200, 120, 200, 120, 400))
        ScoreTile.saveText(this, title, r.result, detail)
    }

    private fun onUpdate(u: WatchProtocol.Update) {
        when (u) {
            is WatchProtocol.Update.Timer -> { startTimer(u.kind, u.seconds); return }
            is WatchProtocol.Update.Result -> { showResult(u); return }
            is WatchProtocol.Update.Training -> { showTraining(u); return }
            WatchProtocol.Update.TrainingOff -> { training = null; render(); return }
            is WatchProtocol.Update.Workout -> { showWorkout(u); return }
            WatchProtocol.Update.WorkoutOff -> { stopWorkout(); return }
            is WatchProtocol.Update.Arena -> { setArena(u.on); return }
            is WatchProtocol.Update.Calibrate, WatchProtocol.Update.UndoExample, is WatchProtocol.Update.ClearExamples -> { onCalibration(u); return }
            // Un punto nuovo: la pausa è finita e il lampo di fine game (se c'è ancora) ha già detto quello che doveva.
            is WatchProtocol.Update.Point -> {
                // Un punto vuol dire partita: l'allenamento (se il telefono non l'ha chiuso) è finito.
                training = null
                workout = null
                ui.removeCallbacks(workoutTick)
                stopTimer()
                hideFlash()
                // Un punto dopo il riepilogo: partita nuova (o fine annullata), il battito riparte da zero.
                if (matchOver) { matchOver = false; matchHeart.reset() }
            }
            else -> {}
        }
        val f = score.apply(u)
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

    /** Schermo pieno; [seconds] 0 = resta finché non si tocca. */
    private fun showFlash(title: String, bigText: String, lineText: String, seconds: Int, game: Boolean, bigSize: Float = 38f) {
        ui.removeCallbacks(hideFlashRunnable)
        flashTitle.text = title; flashTitle.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
        flashBig.textSize = bigSize
        flashBig.text = bigText
        flashLine.text = lineText; flashLine.visibility = if (lineText.isBlank()) View.GONE else View.VISIBLE
        val fg = if (game) INK else Color.WHITE
        listOf(flashTitle, flashBig, flashLine).forEach { it.setTextColor(if (ambient) GREY else fg) }
        flash.setBackgroundColor(if (ambient) Color.BLACK else if (game) LIME else BG_FLASH)
        flash.visibility = View.VISIBLE
        if (game) vibrate(longArrayOf(0, 250))
        if (seconds > 0) ui.postDelayed(hideFlashRunnable, seconds * 1000L)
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
        if (arena) { renderArena(); return }
        workout?.let { renderWorkout(it); return }
        training?.let { t ->
            val (top, bigText, lineText) = trainingTexts(t)
            status.text = statusNote ?: top
            big.text = bigText
            line.text = lineText
            meKey.text = getString(if (t.paused) R.string.training_resume else R.string.training_in_key)
            themKey.text = getString(R.string.training_out_key)
            themKey.background = pill(RED, 10 * dp, 60 * dp)
            // In pausa conta solo Riprendi (il telefono ignora gli altri tasti).
            themKey.visibility = if (t.paused) View.GONE else View.VISIBLE
            meKey.background = pill(LIME, 60 * dp, if (t.paused) 60 * dp else 10 * dp)
            return
        }
        // Il recupero dell'allenamento con la fascia li aveva nascosti.
        keys.visibility = if (ambient) View.INVISIBLE else View.VISIBLE
        themKey.visibility = View.VISIBLE
        meKey.visibility = View.VISIBLE
        themKey.background = pill(BLUE, 10 * dp, 60 * dp)
        meKey.background = pill(LIME, 60 * dp, 10 * dp)
        val tk = timerKind
        status.text = statusNote ?: when {
            tk != null -> timerLabel(tk)
            !linked -> getString(R.string.waiting)
            b.me.isNotBlank() && b.them.isNotBlank() -> "${b.me} – ${b.them}"
            else -> getString(R.string.linked)
        }
        big.text = if (tk != null) countdownText(timerLeft()) else if (!b.hasScore) "–" else when (b.serving) {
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
        // A riposo resta il battito (se c'è), non il suggerimento.
        hint.visibility = if (on && bpm == 0) View.INVISIBLE else View.VISIBLE
        renderHeart()
        workout?.let { renderWorkout(it) }
        // Il riepilogo resta anche a riposo; i lampi brevi no.
        if (on && !matchOver) hideFlash()
        if (flash.visibility == View.VISIBLE) {
            flash.setBackgroundColor(if (on) Color.BLACK else BG_FLASH)
            listOf(flashTitle, flashBig, flashLine).forEach { it.setTextColor(if (on) GREY_AMBIENT else Color.WHITE) }
        }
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
                if (!ambient && workout == null && !arena && abs(dx) > 48 * dp && abs(dx) > 1.5f * abs(dy)) {
                    // Il tasto sotto il dito non deve contare il punto.
                    ev.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(ev)
                    hideFlash()
                    // In allenamento KEY2 vuol dire «fuori»: l'ultimo colpo si toglie col tasto lungo del braccialetto.
                    tap(if (training != null) WatchProtocol.EVT_LONG else WatchProtocol.EVT_UNDO, undo = true)
                    return true
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun tap(type: Int, undo: Boolean = false) {
        val ok = band.send(type)
        // Una vibrazione corta se il telefono c'è (due per annulla), una lunga doppia se nessuno ascolta.
        vibrate(
            when {
                !ok -> longArrayOf(0, 60, 80, 60)
                undo -> longArrayOf(0, 30, 60, 30)
                else -> longArrayOf(0, 40)
            },
        )
        if (!ok) note(getString(R.string.no_phone), 2_000)
        else if (undo) note(getString(R.string.undone), 1_500)
    }

    private fun vibrate(pattern: LongArray) {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }

    override fun onDestroy() {
        ui.removeCallbacksAndMessages(null)
        // Il telefono vede il braccialetto spento (come quando lo si spegne col tasto).
        runCatching { band.send(WatchProtocol.EVT_POWER_OFF, WatchProtocol.OFF_KEY) }
        heart.stop()
        swingSensor.stop()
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
        val HEART = 0xFFF08A8A.toInt()
        val RED = 0xFFF0866E.toInt()
    }
}
