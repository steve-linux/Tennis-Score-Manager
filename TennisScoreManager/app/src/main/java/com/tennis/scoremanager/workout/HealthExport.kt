// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.workout

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import com.tennis.scoremanager.data.HeartStats
import com.tennis.scoremanager.data.WorkoutRecord
import java.time.Instant
import java.time.ZoneId

/**
 * Un allenamento con la fascia in Health Connect (e da lì in Samsung Health, Google Fit...): la sessione di tennis,
 * il battito secondo per secondo e le calorie, se c'è il profilo per calcolarle. Ogni record porta l'id
 * dell'allenamento: salvandolo di nuovo si aggiorna, non si raddoppia. Health Connect è un'app del telefono;
 * senza (Android vecchi) il tasto lo dice e basta.
 */
object HealthExport {
    val PERMISSIONS = setOf(
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(HeartRateRecord::class),
        HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class),
    )

    enum class Status { READY, NEEDS_INSTALL, UNAVAILABLE }

    fun status(ctx: Context): Status = when (HealthConnectClient.getSdkStatus(ctx)) {
        HealthConnectClient.SDK_AVAILABLE -> Status.READY
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> Status.NEEDS_INSTALL
        else -> Status.UNAVAILABLE
    }

    suspend fun hasPermissions(ctx: Context): Boolean =
        HealthConnectClient.getOrCreate(ctx).permissionController.getGrantedPermissions().containsAll(PERMISSIONS)

    /** Scrive l'allenamento [w] (titolo [title]); true = fatto. */
    suspend fun export(ctx: Context, w: WorkoutRecord, title: String): Boolean {
        val client = HealthConnectClient.getOrCreate(ctx)
        val start = Instant.ofEpochMilli(w.startedAt)
        val endMs = if (w.endedAt > w.startedAt) w.endedAt else w.startedAt + w.durationS * 1000L
        val end = Instant.ofEpochMilli(maxOf(endMs, w.startedAt + 60_000L))
        val zone = ZoneId.systemDefault().rules
        val so = zone.getOffset(start)
        val eo = zone.getOffset(end)
        val device = Device(type = Device.TYPE_PHONE)
        fun meta(kind: String) = Metadata.activelyRecorded(device = device, clientRecordId = "tsm-${w.id}-$kind", clientRecordVersion = 1L)
        val records = mutableListOf<androidx.health.connect.client.records.Record>(
            ExerciseSessionRecord(
                startTime = start, startZoneOffset = so, endTime = end, endZoneOffset = eo, metadata = meta("session"),
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_TENNIS, title = title,
            ),
        )
        // Il battito: un campione per ogni valore della fascia, dentro la sessione.
        val samples = (0 until w.heart.size).mapNotNull { i ->
            val t = start.plusSeconds(w.heart.t[i].toLong())
            if (t.isAfter(end) || w.heart.bpm[i] !in 30..250) null else HeartRateRecord.Sample(t, w.heart.bpm[i].toLong())
        }
        if (samples.isNotEmpty()) records += HeartRateRecord(
            startTime = start, startZoneOffset = so, endTime = end, endZoneOffset = eo, samples = samples, metadata = meta("heart"),
        )
        // Le calorie solo se si possono calcolare (età, peso e sesso nella scheda del giocatore).
        w.heart.profile?.let { p -> HeartStats.kcal(w.heart, p) }?.takeIf { it > 0 }?.let { kcal ->
            records += TotalCaloriesBurnedRecord(
                startTime = start, startZoneOffset = so, endTime = end, endZoneOffset = eo, energy = Energy.kilocalories(kcal.toDouble()), metadata = meta("kcal"),
            )
        }
        return runCatching { client.insertRecords(records) }.isSuccess
    }
}
