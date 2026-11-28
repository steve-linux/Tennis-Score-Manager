// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Un'icona per ogni concetto, così la stessa figura non vuol dire due cose: il tennista è solo "Gioca", la racchetta
 * le racchette, il bersaglio l'allenamento dei colpi, il martelletto l'arbitro, il campo i campi.
 */
object TsmIcons {
    val Play: ImageVector get() = Icons.Filled.SportsTennis
    val Strokes: ImageVector get() = Icons.Filled.GpsFixed
    val Umpire: ImageVector get() = Icons.Filled.Gavel

    /** Racchetta: ovale del piatto con le corde e il manico in diagonale. */
    val Racket: ImageVector by lazy {
        ImageVector.Builder("Racket", 24.dp, 24.dp, 24f, 24f).apply {
            // Piatto (anello).
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(14.5f, 1.5f)
                curveTo(18.6f, 1.5f, 22.5f, 5.4f, 22.5f, 9.5f)
                curveTo(22.5f, 13.6f, 19.2f, 16.0f, 15.5f, 16.0f)
                curveTo(11.4f, 16.0f, 8.0f, 12.6f, 8.0f, 8.5f)
                curveTo(8.0f, 4.6f, 10.6f, 1.5f, 14.5f, 1.5f)
                close()
                moveTo(14.5f, 3.5f)
                curveTo(11.8f, 3.5f, 10.0f, 5.7f, 10.0f, 8.5f)
                curveTo(10.0f, 11.5f, 12.5f, 14.0f, 15.5f, 14.0f)
                curveTo(18.3f, 14.0f, 20.5f, 12.2f, 20.5f, 9.5f)
                curveTo(20.5f, 6.5f, 17.5f, 3.5f, 14.5f, 3.5f)
                close()
            }
            // Corde.
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 6.2f); lineTo(19.6f, 6.2f); lineTo(19.9f, 7.2f); lineTo(11.6f, 7.2f); close()
                moveTo(10.9f, 9.2f); lineTo(20.4f, 9.2f); lineTo(20.4f, 10.2f); lineTo(11.0f, 10.2f); close()
                moveTo(11.9f, 12.2f); lineTo(19.6f, 12.2f); lineTo(18.6f, 13.2f); lineTo(12.9f, 13.2f); close()
                moveTo(13.1f, 3.9f); lineTo(14.1f, 3.6f); lineTo(14.1f, 14.0f); lineTo(13.1f, 13.6f); close()
                moveTo(16.4f, 3.7f); lineTo(17.4f, 4.1f); lineTo(17.4f, 13.8f); lineTo(16.4f, 14.0f); close()
            }
            // Manico.
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.6f, 13.0f); lineTo(11.0f, 14.4f); lineTo(4.2f, 21.9f)
                curveTo(3.7f, 22.4f, 2.9f, 22.4f, 2.4f, 21.9f)
                lineTo(2.1f, 21.6f)
                curveTo(1.6f, 21.1f, 1.6f, 20.3f, 2.1f, 19.8f)
                close()
            }
        }.build()
    }

    /** Campo visto dall'alto: rettangolo, rete al centro e linee del servizio. */
    val Court: ImageVector by lazy {
        ImageVector.Builder("Court", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(2f, 5f); lineTo(22f, 5f); lineTo(22f, 19f); lineTo(2f, 19f); close()
                moveTo(4f, 7f); lineTo(4f, 17f); lineTo(11f, 17f); lineTo(11f, 7f); close()
                moveTo(13f, 7f); lineTo(13f, 17f); lineTo(20f, 17f); lineTo(20f, 7f); close()
            }
            path(fill = SolidColor(Color.Black)) {
                // Linee del servizio e linea centrale, nelle due metà.
                moveTo(7f, 7f); lineTo(8f, 7f); lineTo(8f, 17f); lineTo(7f, 17f); close()
                moveTo(16f, 7f); lineTo(17f, 7f); lineTo(17f, 17f); lineTo(16f, 17f); close()
                moveTo(8f, 11.5f); lineTo(11f, 11.5f); lineTo(11f, 12.5f); lineTo(8f, 12.5f); close()
                moveTo(13f, 11.5f); lineTo(16f, 11.5f); lineTo(16f, 12.5f); lineTo(13f, 12.5f); close()
            }
        }.build()
    }
}
