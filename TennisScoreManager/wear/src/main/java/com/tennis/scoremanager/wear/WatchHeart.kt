// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Il sensore del battito dell'orologio. [onBeat] riceve il battito (0 = non ancora) e se l'orologio tocca la pelle.
 * Acceso solo mentre l'app è aperta: consuma batteria.
 */
class WatchHeart(context: Context, private val onBeat: (bpm: Int, contact: Boolean) -> Unit) : SensorEventListener {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = sensors?.getDefaultSensor(Sensor.TYPE_HEART_RATE)

    val available: Boolean get() = sensor != null

    /** false = l'orologio non ha il sensore (o manca il permesso: il sistema non lo dà). */
    fun start(): Boolean = sensor != null && runCatching { sensors!!.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL) }.getOrDefault(false)

    fun stop() {
        runCatching { sensors?.unregisterListener(this) }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val bpm = event.values.firstOrNull()?.toInt() ?: return
        // Senza contatto o poco affidabile: il telefono lo scarta come fa con le fasce staccate.
        onBeat(bpm, event.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_LOW && bpm > 0)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
