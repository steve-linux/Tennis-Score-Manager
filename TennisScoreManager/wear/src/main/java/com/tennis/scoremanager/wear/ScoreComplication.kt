// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService

/**
 * Il punteggio dentro il quadrante (complicazione): nel riquadro piccolo i punti del game ("30-15") coi game sopra
 * ("4-3"), in quello lungo anche i nomi. Senza partita la pallina e «TSM». Un tocco apre il telecomando. Legge quello
 * che salva [ScoreTile] (anche allenamento, pause e riepilogo): niente Bluetooth qui, solo le preferenze.
 */
class ScoreComplication : SuspendingComplicationDataSourceService() {

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? =
        build(request.complicationType, ScoreTile.saved(this))

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        build(type, ScoreTile.Saved("ROSSI – BIANCHI", "30-15", "4-3", "30  15", "4-3"))

    private fun build(type: ComplicationType, s: ScoreTile.Saved?): ComplicationData? {
        val icon = MonochromaticImage.Builder(Icon.createWithResource(this, R.drawable.ic_complication)).build()
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, WatchActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val label = getString(R.string.tile_label)
        val short: String = s?.short ?: "TSM"
        val title: String? = s?.shortTitle?.takeIf { it.isNotBlank() }
        val longText: String = if (s == null) getString(R.string.tile_hint) else listOf(s.short, s.bottom).filter { it.isNotBlank() }.joinToString(" · ")
        val longTitle: String = s?.top?.takeIf { it.isNotBlank() } ?: "TSM"
        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                val b = ShortTextComplicationData.Builder(plain(short), plain(label)).setMonochromaticImage(icon).setTapAction(open)
                if (title != null) b.setTitle(plain(title))
                b.build()
            }
            ComplicationType.LONG_TEXT ->
                LongTextComplicationData.Builder(plain(longText), plain(label)).setMonochromaticImage(icon).setTapAction(open)
                    .setTitle(plain(longTitle)).build()
            else -> null
        }
    }

    private fun plain(t: String): PlainComplicationText = PlainComplicationText.Builder(t).build()

    companion object {
        /** Il testo grande dello schermo in poche lettere: "30  15" diventa "30-15". */
        fun shortText(score: String): String = score.trim().replace(Regex("\\s{2,}"), "-")

        /** Chiede ai quadranti che lo mostrano di ridisegnarlo. */
        fun update(context: Context) {
            runCatching {
                ComplicationDataSourceUpdateRequester.create(context, ComponentName(context, ScoreComplication::class.java)).requestUpdateAll()
            }.onFailure { android.util.Log.w("ScoreComplication", "aggiornamento non chiesto", it) }
        }
    }
}
