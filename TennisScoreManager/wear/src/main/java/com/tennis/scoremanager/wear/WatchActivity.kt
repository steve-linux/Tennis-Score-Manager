// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Lo schermo dell'orologio: il punteggio che manda il telefono, un tasto grande PUNTO e uno piccolo ANNULLA.
 * Resta acceso finché è aperta (come il telefono in partita); chiudendola il telefono vede il braccialetto spento.
 */
class WatchActivity : Activity() {
    private lateinit var band: WatchBand
    private lateinit var big: TextView
    private lateinit var line: TextView
    private lateinit var status: TextView
    // Su Android 11 (Wear OS 3 dei primi orologi) il Bluetooth non chiede permessi a parte.
    private val perms = if (android.os.Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT) else emptyArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        fun round(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius = 200f }
        status = TextView(this).apply { setTextColor(Color.parseColor("#9AA8BD")); textSize = 12f; gravity = Gravity.CENTER }
        big = TextView(this).apply { setTextColor(Color.WHITE); textSize = 34f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; text = "–" }
        line = TextView(this).apply { setTextColor(Color.parseColor("#C6F432")); textSize = 12f; gravity = Gravity.CENTER; maxLines = 2 }
        val point = TextView(this).apply {
            text = getString(R.string.point); textSize = 20f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#15210A")); background = round(Color.parseColor("#C6F432"))
            setOnClickListener { tap(WatchProtocol.EVT_POINT) }
        }
        val undo = TextView(this).apply {
            text = getString(R.string.undo); textSize = 13f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); background = round(Color.parseColor("#1E2940"))
            setOnClickListener { tap(WatchProtocol.EVT_UNDO) }
        }
        val dp = resources.displayMetrics.density
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setBackgroundColor(Color.parseColor("#0B1220"))
            setPadding((22 * dp).toInt(), (18 * dp).toInt(), (22 * dp).toInt(), (14 * dp).toInt())
            addView(status)
            addView(big)
            addView(line)
            addView(point, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (64 * dp).toInt()).apply { topMargin = (6 * dp).toInt() })
            addView(undo, LinearLayout.LayoutParams((110 * dp).toInt(), (34 * dp).toInt()).apply { topMargin = (6 * dp).toInt() })
        })
        band = WatchBand(this, onScreen = { sc -> runOnUiThread { show(sc) } }, onLink = { on -> runOnUiThread { status.text = getString(if (on) R.string.linked else R.string.waiting) } })
        if (perms.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }) begin() else requestPermissions(perms, 1)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) begin() else status.text = getString(R.string.needs_bluetooth)
    }

    private fun begin() {
        status.text = getString(if (band.start()) R.string.waiting else R.string.no_bluetooth)
    }

    private fun show(sc: WatchProtocol.Screen) {
        big.text = sc.big
        line.text = listOfNotNull(sc.line.ifBlank { null }, if (sc.serving == true) "●" else null).joinToString("  ")
    }

    private fun tap(type: Int) {
        val ok = band.send(type)
        // Una vibrazione corta se il telefono c'è, due se nessuno ascolta.
        getSystemService(Vibrator::class.java)?.vibrate(
            if (ok) VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE) else VibrationEffect.createWaveform(longArrayOf(0, 60, 80, 60), -1),
        )
    }

    override fun onDestroy() {
        // Il telefono vede il braccialetto spento (come quando lo si spegne col tasto).
        runCatching { band.send(WatchProtocol.EVT_POWER_OFF, WatchProtocol.OFF_KEY) }
        band.stop()
        super.onDestroy()
    }
}
