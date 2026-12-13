// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.content.Context
import androidx.core.content.edit
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture

/**
 * La scorciatoia (tile) di TSM: scorrendo dal quadrante si vede il punteggio della partita in corso e un tocco
 * apre il telecomando. Senza partita invita ad aprirlo. Il punteggio lo salva [WatchActivity] a ogni messaggio; lo
 * stesso punteggio va anche nel quadrante ([ScoreComplication]).
 */
class ScoreTile : TileService() {

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        val p = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val score = p.getString(KEY_SCORE, null)
        val open = ModifiersBuilders.Clickable.Builder()
            .setId("open")
            .setOnClick(
                ActionBuilders.LaunchAction.Builder().setAndroidActivity(
                    ActionBuilders.AndroidActivity.Builder().setPackageName(packageName).setClassName(WatchActivity::class.java.name).build(),
                ).build(),
            ).build()

        fun text(t: String, size: Float, color: Int, bold: Boolean = false) = LayoutElementBuilders.Text.Builder()
            .setText(t)
            .setMaxLines(1)
            .setFontStyle(
                LayoutElementBuilders.FontStyle.Builder().setSize(sp(size)).setColor(argb(color))
                    .setWeight(if (bold) LayoutElementBuilders.FONT_WEIGHT_BOLD else LayoutElementBuilders.FONT_WEIGHT_NORMAL).build(),
            ).build()

        fun gap(h: Float) = LayoutElementBuilders.Spacer.Builder().setHeight(dp(h)).build()

        val button = LayoutElementBuilders.Box.Builder()
            .setWidth(dp(110f)).setHeight(dp(44f))
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder().setClickable(open).setBackground(
                    ModifiersBuilders.Background.Builder().setColor(argb(LIME))
                        .setCorner(ModifiersBuilders.Corner.Builder().setRadius(dp(22f)).build()).build(),
                ).build(),
            )
            .addContent(text(getString(if (score == null) R.string.tile_open else R.string.tile_continue), 15f, INK, bold = true))
            .build()

        val column = LayoutElementBuilders.Column.Builder()
            .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
        if (score == null) {
            column.addContent(text("TSM", 22f, WHITE, bold = true))
                .addContent(gap(4f))
                .addContent(text(getString(R.string.tile_hint), 13f, GREY))
        } else {
            p.getString(KEY_NAMES, null)?.takeIf { it.isNotBlank() }?.let { column.addContent(text(it, 13f, GREY)) }
            column.addContent(text(score, if (score.length > 9) 22f else 34f, WHITE, bold = true))
            p.getString(KEY_GAMES, null)?.takeIf { it.isNotBlank() }?.let { column.addContent(text(it, 13f, LIME)) }
        }
        column.addContent(gap(10f)).addContent(button)

        val root = LayoutElementBuilders.Box.Builder()
            .setWidth(expand()).setHeight(expand())
            .setModifiers(ModifiersBuilders.Modifiers.Builder().setClickable(open).build())
            .addContent(column.build())
            .build()

        val tile = TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(TimelineBuilders.Timeline.fromLayoutElement(root))
            .build()
        return CallbackToFutureAdapter.getFuture { it.set(tile) }
    }

    override fun onTileResourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ListenableFuture<ResourceBuilders.Resources> {
        val res = ResourceBuilders.Resources.Builder().setVersion(RESOURCES_VERSION).build()
        return CallbackToFutureAdapter.getFuture { it.set(res) }
    }

    /** Quello che il quadrante mostra (vedi [saved]). */
    data class Saved(val top: String, val short: String, val shortTitle: String?, val score: String, val bottom: String)

    companion object {
        private const val PREFS = "tile"
        private const val KEY_SCORE = "score"
        private const val KEY_NAMES = "names"
        private const val KEY_GAMES = "games"
        private const val KEY_SHORT = "short"
        private const val KEY_SHORT_TITLE = "shortTitle"
        private const val LIVE_MS = 15_000L
        private const val RESOURCES_VERSION = "1"
        private const val WHITE = 0xFFFFFFFF.toInt()
        private const val GREY = 0xFF9AA8BD.toInt()
        private const val LIME = 0xFFC6F432.toInt()
        private const val INK = 0xFF0B1220.toInt()

        /** Salva il punteggio per la scorciatoia e il quadrante e chiede di ridisegnarli (solo se è cambiato). */
        fun save(context: Context, b: WatchScore.Board, games: String) {
            if (!b.hasScore) return
            val names = if (b.me.isNotBlank() && b.them.isNotBlank()) "${b.me} – ${b.them}" else ""
            saveText(
                context, names, "${b.myPoints}  ${b.theirPoints}", games,
                short = "${b.myPoints}-${b.theirPoints}", shortTitle = b.games?.let { "${it.first}-${it.second}" },
            )
        }

        /**
         * Tre righe libere: in alto [top], grande [score], sotto [bottom] (anche il riepilogo di fine partita). Per il
         * quadrante [short] (poche lettere) e [shortTitle]. [live] = testo che cambia ogni secondo (il tempo
         * dell'allenamento): il quadrante lo riceve ogni [LIVE_MS], non a ogni secondo.
         */
        fun saveText(
            context: Context, top: String, score: String, bottom: String,
            short: String = ScoreComplication.shortText(score), shortTitle: String? = null, live: Boolean = false,
        ) {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (p.getString(KEY_SCORE, null) == score && p.getString(KEY_NAMES, null) == top && p.getString(KEY_GAMES, null) == bottom) return
            p.edit {
                putString(KEY_SCORE, score).putString(KEY_NAMES, top).putString(KEY_GAMES, bottom)
                putString(KEY_SHORT, short).putString(KEY_SHORT_TITLE, shortTitle)
            }
            update(context, live)
        }

        /** Partita finita o telecomando chiuso: la scorciatoia torna all'invito. */
        fun clear(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { clear() }
            update(context, live = false)
        }

        /** null = nessuna partita: il quadrante mostra solo TSM. */
        fun saved(context: Context): Saved? {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val score = p.getString(KEY_SCORE, null) ?: return null
            return Saved(
                p.getString(KEY_NAMES, null).orEmpty(), p.getString(KEY_SHORT, null) ?: ScoreComplication.shortText(score),
                p.getString(KEY_SHORT_TITLE, null), score, p.getString(KEY_GAMES, null).orEmpty(),
            )
        }

        private var lastLive = 0L

        private fun update(context: Context, live: Boolean) {
            runCatching { getUpdater(context).requestUpdate(ScoreTile::class.java) }.onFailure { android.util.Log.w("ScoreTile", "aggiornamento non chiesto", it) }
            val now = android.os.SystemClock.elapsedRealtime()
            if (live && now - lastLive < LIVE_MS) return
            lastLive = now
            ScoreComplication.update(context)
        }
    }
}
