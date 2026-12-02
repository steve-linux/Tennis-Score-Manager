// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Le immagini realistiche dei disegni degli esercizi (in assets/drills/art, fatte con deliver/drill_art): il campo con
 * linee e rete già nella prospettiva dei disegni, intero e solo la metà vicina, e le persone, una per vista (vicino, da
 * dietro, o lontano, di fronte), lato della racchetta e colore. Traiettorie, bersagli, coni e lettere li disegna sempre
 * l'app sopra. Le figure e i campi sono stati generati con un'IA (vedi deliver/drill_art/LEGGIMI.md).
 */
object DrillArt {
    /** Le misure di una persona, in metri rispetto ai piedi: x verso destra di chi guarda, z in su. */
    @Serializable
    data class Info(
        /** Dove poggiano i piedi, in frazione della larghezza dell'immagine. */
        val anchor: Float,
        /** Quanto è alta la persona (in attesa, con le ginocchia piegate, meno che in piedi). */
        val height: Float,
        /** Dove sta la testa della racchetta (o la palla di chi lancia). */
        val hitDx: Float,
        val hitZ: Float,
    )

    class Figure(val image: ImageBitmap, val info: Info)

    class Art(val full: ImageBitmap, val half: ImageBitmap, private val figures: Map<String, Figure>) {
        /**
         * La persona [near] (vicina, vista da dietro) o lontana, con la racchetta a destra di chi guarda se [right],
         * nel colore di chi è: A in giallo, gli altri in rosso, chi lancia col cesto.
         */
        fun figure(near: Boolean, right: Boolean, feeder: Boolean, label: String): Figure? {
            val view = if (near) "vicino" else "lontano"
            val key = if (feeder) "$view-lancia" else "$view-${if (right) "destra" else "sinistra"}-${if (label.startsWith("A")) "giallo" else "rosso"}"
            return figures[key]
        }
    }

    private const val DIR = "drills/art"
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var cached: Art? = null
    @Volatile private var missing = false

    /** Le immagini, caricate una volta sola; null se non ci sono (si disegna come prima). */
    fun load(context: Context): Art? {
        cached?.let { return it }
        if (missing) return null
        return synchronized(this) {
            cached ?: runCatching {
                val assets = context.applicationContext.assets
                fun image(name: String): ImageBitmap = assets.open("$DIR/$name").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
                val infos = json.decodeFromString<Map<String, Info>>(assets.open("$DIR/figure.json").bufferedReader().readText())
                Art(image("campo-intero.webp"), image("campo-mezzo.webp"), infos.mapValues { (k, i) -> Figure(image("$k.webp"), i) })
            }.onFailure { missing = true }.getOrNull()?.also { cached = it }
        }
    }
}
