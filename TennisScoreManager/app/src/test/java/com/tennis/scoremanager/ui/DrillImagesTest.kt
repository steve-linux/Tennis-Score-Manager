// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later
package com.tennis.scoremanager.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.tennis.scoremanager.data.DrillLibrary
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * I disegni di tutti gli esercizi della raccolta in PNG (in prospettiva, come nella scheda e sulla TV), un file per
 * riquadro, più pose.csv con chi compare in ogni disegno: vicino (visto da dietro) o lontano (di fronte), dritto o
 * rovescio, chi lancia. Non gira con gli altri test: solo con TSM_DRILLS=1
 * (`TSM_DRILLS=1 ./gradlew :app:testDebugUnitTest --tests '*DrillImagesTest*'`); i file finiscono in build/drill-images.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class DrillImagesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Come in DrillLibraryUi: da che parte tiene la racchetta (+1 a destra di chi guarda). */
    private fun side(d: DrillLibrary.Diagram, who: DrillLibrary.Who): Float {
        val forehand = if (who.at.y > 0) 1f else -1f
        if (who.backhand) return -forehand
        val incoming = d.paths.filter { !it.move && it.points.size >= 2 }
            .filter { kotlin.math.hypot(it.points.last().x - who.at.x, it.points.last().y - who.at.y) < 1.5f }
            .minByOrNull { it.order ?: Int.MAX_VALUE } ?: return forehand
        val dx = incoming.points.last().x - who.at.x
        return if (kotlin.math.abs(dx) > 0.3f) kotlin.math.sign(dx) else forehand
    }

    @Test fun export() {
        assumeTrue("solo con TSM_DRILLS=1", System.getenv("TSM_DRILLS") == "1")
        val out = File("build/drill-images").apply { deleteRecursively(); mkdirs() }
        val art = DrillArt.load(app)
        val texts = DrillLibrary.texts(app.assets.open("drills/it.json").bufferedReader().readText())
        val csv = StringBuilder("esercizio,nome,riquadro,chi,vista,colpo,colore,file,x,y,meta\n")
        DrillLibrary.ITEMS.forEachIndexed { i, item ->
            val d = item.diagram
            val name = texts[item.id]?.name ?: item.id
            for (n in 1..d.frames) {
                val f = d.frame(n)
                val file = "%02d-%s%s.png".format(i + 1, item.id, if (d.frames > 1) "-$n" else "")
                File(out, file).writeBytes(drillPng(f, 1600, TsmColors.AreaTrain, art = art))
                File(out, "disegnati").apply { mkdirs() }.resolve(file).writeBytes(drillPng(f, 1600, TsmColors.AreaTrain))
                for (w in f.players) {
                    val near = w.at.y > 0
                    val s = side(f, w)
                    val forehand = s == (if (near) 1f else -1f)
                    val view = if (near) "da dietro" else "di fronte"
                    val stroke = if (w.feeder) "lancia" else if (forehand) "dritto" else "rovescio"
                    val color = if (w.feeder) "arancio" else if (w.label.startsWith("A")) "giallo" else "rosso"
                    csv.append("${i + 1},\"${name.replace("\"", "'")}\",$n,${w.label},$view,$stroke,$color,$file,${w.at.x},${w.at.y},${d.half}\n")
                }
            }
        }
        File(out, "pose.csv").writeText(csv.toString())
        // Gli stessi disegni senza persone, per provare sopra le figure nuove.
        val empty = File(out, "senza-persone").apply { mkdirs() }
        // Solo traiettorie, bersagli e coni su sfondo trasparente, larghi come le immagini del campo (2048).
        val overlay = File(out, "solo-segni").apply { mkdirs() }
        DrillLibrary.ITEMS.forEachIndexed { i, item ->
            val d = item.diagram
            for (n in 1..d.frames) {
                val file = "%02d-%s%s.png".format(i + 1, item.id, if (d.frames > 1) "-$n" else "")
                File(empty, file).writeBytes(drillPng(d.frame(n), 1600, TsmColors.AreaTrain, figures = false))
                File(overlay, file).writeBytes(drillPng(d.frame(n), 2048, TsmColors.AreaTrain, court = false, figures = false))
            }
        }
    }
}
