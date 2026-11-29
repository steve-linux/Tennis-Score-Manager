// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tennis.scoremanager.model.Side

/** Colori fissi dell'app: giallo = Giocatore 1, rosso = Giocatore 2. */
object TsmColors {
    /**
     * "Al sole" (lo accende la schermata partita, vedi [com.tennis.scoremanager.data.MatchOptions.sun]): fondo nero
     * pieno, superfici e testi più chiari. I colori dei giocatori e dei pulsanti non cambiano.
     */
    var sun by androidx.compose.runtime.mutableStateOf(false)

    val Background get() = if (sun) Color(0xFF000000) else Color(0xFF0B1220)
    val Surface get() = if (sun) Color(0xFF0D0D0D) else Color(0xFF151D2E)
    val SurfaceHigh get() = if (sun) Color(0xFF262626) else Color(0xFF1E2940)
    val Outline get() = if (sun) Color(0xFFBDBDBD) else Color(0xFF33415C)
    val Ball = Color(0xFFC6F432)
    val OnBall = Color(0xFF15210A)
    val Player1 = Color(0xFFFFD600)
    val OnPlayer1 = Color(0xFF231C00)
    val Player2 = Color(0xFFE53935)
    val OnPlayer2 = Color(0xFFFFFFFF)
    val Orange = Color(0xFFFF9800)
    val OnOrange = Color(0xFF231300)
    /** Rosso tendente al rosa: si distingue dal rosso del giocatore 2. */
    val Danger = Color(0xFFFF4D6D)
    val TextMain get() = if (sun) Color(0xFFFFFFFF) else Color(0xFFF1F5FB)
    val TextDim get() = if (sun) Color(0xFFE6E6E6) else Color(0xFF9AA8BD)
    val Court = Color(0xFF1F7A4D)
    val CourtLine = Color(0xFFE8F5E9)
    val Ok = Color(0xFF4CAF50)
    /** Il secondo colpo nel confronto dei video; i corsi dell'allenatore (quelli della segreteria sono in [Ball]). */
    val Cyan = Color(0xFF29B6F6)

    /**
     * Un colore per ogni area dell'app, così si capisce sempre dove si è: la striscia delle voci nella prima schermata,
     * l'icona in alto in ogni schermata e le sotto-schede. Tutti chiari, col testo scuro [OnArea] sopra.
     */
    val AreaPlay = Ball
    val AreaClub = Color(0xFF4FC3F7)
    val AreaTrain = Color(0xFFFFB74D)
    val AreaProgress = Color(0xFFB39DDB)
    val AreaPeople = Color(0xFF80CBC4)
    val AreaTournaments = Color(0xFFF48FB1)
    val AreaSettings = Color(0xFF90A4AE)
    /** Le cose da fare adesso (avvisi, risultati da mandare, backup). */
    val AreaTodo = Orange
    val OnArea = Color(0xFF10151F)

    fun player(side: Side) = if (side == Side.P1) Player1 else Player2
    fun onPlayer(side: Side) = if (side == Side.P1) OnPlayer1 else OnPlayer2
}

private val scheme = darkColorScheme(
    primary = TsmColors.Ball,
    onPrimary = TsmColors.OnBall,
    secondary = TsmColors.Orange,
    onSecondary = TsmColors.OnOrange,
    background = TsmColors.Background,
    onBackground = TsmColors.TextMain,
    surface = TsmColors.Surface,
    onSurface = TsmColors.TextMain,
    surfaceVariant = TsmColors.SurfaceHigh,
    onSurfaceVariant = TsmColors.TextDim,
    surfaceContainer = TsmColors.Surface,
    surfaceContainerHigh = TsmColors.SurfaceHigh,
    surfaceContainerHighest = TsmColors.SurfaceHigh,
    outline = TsmColors.Outline,
    error = TsmColors.Danger,
)

private val typography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Black, fontSize = 26.sp, letterSpacing = 0.5.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
)

@Composable
fun TsmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}

/** Il colore dell'area in cui si è (vedi [TsmColors.AreaPlay] e seguenti): lo decide [AppRoot] per ogni schermata. */
val LocalArea = androidx.compose.runtime.staticCompositionLocalOf { TsmColors.AreaPlay }
