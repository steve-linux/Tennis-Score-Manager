// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ui.screens.HistoryScreen
import com.tennis.scoremanager.ui.screens.MatchScreen
import com.tennis.scoremanager.ui.screens.OptionsScreen
import com.tennis.scoremanager.ui.screens.SetupScreen
import com.tennis.scoremanager.ui.screens.StartScreen
import com.tennis.scoremanager.ui.screens.SummaryScreen
import com.tennis.scoremanager.ui.screens.TournamentScreen
import com.tennis.scoremanager.ui.screens.WorkoutScreen
import com.tennis.scoremanager.ui.screens.ProgressScreen
import com.tennis.scoremanager.ui.screens.VideosScreen
import com.tennis.scoremanager.ui.screens.RacketsScreen
import kotlinx.coroutines.delay

@Composable
fun AppRoot(c: MatchController) {
    val screen by c.screen.collectAsState()
    Surface(
        color = TsmColors.Background,
        modifier = Modifier.fillMaxSize().pointerInput(c) {
            // Il secondo tocco di un doppio tocco finirebbe sul pulsante che sta nello stesso punto della schermata
            // nuova ("Inizia partita" due volte = "Sospendi", "Avanti" due volte salta la pagina 2). Si decide al
            // momento del tocco, leggendo la schermata dal controller: un overlay comparirebbe solo al fotogramma
            // dopo, troppo tardi su un telefono lento.
            var upAt = 0L
            var screenAtUp: Screen? = null
            var blocking = false
            awaitPointerEventScope {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    val now = e.changes.firstOrNull()?.uptimeMillis ?: continue
                    if (e.type == PointerEventType.Press) {
                        blocking = now - upAt < TAP_GUARD_MS && c.screen.value != screenAtUp
                    }
                    if (blocking) e.changes.forEach { it.consume() }
                    if (e.type == PointerEventType.Release) {
                        // Nel passaggio Initial il clic non è ancora avvenuto: questa è la schermata su cui si è toccato.
                        upAt = now
                        screenAtUp = c.screen.value
                    }
                }
            }
        },
    ) {
        AnimatedContent(targetState = screen, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { s ->
            // Il colore dell'area (giocare, circolo, progressi...): in alto in ogni schermata, così si sa dove si è.
            val tab by c.homeTab.collectAsState()
            androidx.compose.runtime.CompositionLocalProvider(LocalArea provides areaOf(s, tab)) {
            when (s) {
                Screen.HOME -> com.tennis.scoremanager.ui.screens.HomeScreen(c)
                Screen.SETUP -> SetupScreen(c)
                Screen.OPTIONS -> OptionsScreen(c)
                Screen.TOSS -> com.tennis.scoremanager.ui.screens.TossScreen(c)
                Screen.START -> StartScreen(c)
                Screen.MATCH -> MatchScreen(c)
                Screen.SUMMARY -> SummaryScreen(c)
                Screen.HISTORY -> HistoryScreen(c)
                Screen.TOURNAMENT -> TournamentScreen(c)
                Screen.WORKOUT -> WorkoutScreen(c)
                Screen.PROGRESS -> ProgressScreen(c)
                Screen.VIDEOS -> VideosScreen(c)
                Screen.RACKETS -> RacketsScreen(c)
                Screen.DEVICES -> OptionsScreen(c, com.tennis.scoremanager.ui.screens.OptionsPage.DEVICES)
                Screen.VOICE -> OptionsScreen(c, com.tennis.scoremanager.ui.screens.OptionsPage.VOICE)
                Screen.STROKE_SESSIONS -> com.tennis.scoremanager.ui.screens.StrokeSessionsScreen(c)
                Screen.HELP -> com.tennis.scoremanager.ui.screens.HelpScreen(c)
                Screen.STUDENTS -> com.tennis.scoremanager.ui.screens.StudentsScreen(c)
                Screen.STUDENT -> com.tennis.scoremanager.ui.screens.StudentScreen(c)
                Screen.PLAYERS -> com.tennis.scoremanager.ui.screens.PlayersScreen(c)
                Screen.DATA -> com.tennis.scoremanager.ui.screens.DataScreen(c)
                Screen.LESSONS -> com.tennis.scoremanager.ui.screens.LessonsScreen(c)
                Screen.COACH_COURSE -> CoachCourseScreen(c)
                Screen.SETTINGS -> com.tennis.scoremanager.ui.screens.SettingsScreen(c)
                Screen.DRILLS -> com.tennis.scoremanager.ui.screens.DrillsScreen(c)
                Screen.MEMBERS -> com.tennis.scoremanager.ui.screens.MembersScreen(c)
                Screen.BOOK_COURT -> com.tennis.scoremanager.ui.screens.BookCourtScreen(c)
                Screen.COURT_STATS -> com.tennis.scoremanager.ui.screens.CourtStatsScreen(c)
                Screen.DESK -> com.tennis.scoremanager.ui.screens.DeskScreen(c)
                Screen.ARENA -> com.tennis.scoremanager.ui.screens.ArenaScreen(c)
                Screen.LADDERS -> com.tennis.scoremanager.ui.screens.LaddersScreen(c)
                Screen.LADDER -> com.tennis.scoremanager.ui.screens.LadderScreen(c)
                Screen.PAYMENTS -> com.tennis.scoremanager.ui.screens.PaymentsScreen(c)
                Screen.CLUB_TOURNAMENTS -> com.tennis.scoremanager.ui.screens.ClubTournamentsScreen(c)
                Screen.CLUB_TOURNAMENT -> com.tennis.scoremanager.ui.screens.ClubTournamentScreen(c)
                Screen.NOTICE -> com.tennis.scoremanager.ui.screens.NoticeScreen(c)
                Screen.COURTS_PLAN -> com.tennis.scoremanager.ui.screens.CourtsPlanScreen(c)
                Screen.SCHOOL -> com.tennis.scoremanager.ui.screens.SchoolScreen(c)
                Screen.COURSE -> com.tennis.scoremanager.ui.screens.CourseScreen(c)
                Screen.TEAMS -> com.tennis.scoremanager.ui.screens.TeamsScreen(c)
                Screen.TEAM -> com.tennis.scoremanager.ui.screens.TeamScreen(c)
                Screen.FIXTURE -> com.tennis.scoremanager.ui.screens.FixtureScreen(c)
                Screen.DRILL_LIBRARY -> com.tennis.scoremanager.ui.screens.DrillLibraryScreen(c)
            }
            }
        }
        // La scheda partita appena aperta (da WhatsApp o dai file), sopra qualunque schermata.
        val card by c.cards.incomingCard.collectAsState()
        card?.let { IncomingCardDialog(c, it) }
        val result by c.cards.incomingResult.collectAsState()
        result?.let { IncomingResultDialog(c, it) }
        c.coaching.incomingCourse.collectAsState().value?.let { IncomingCourseDialog(c, it) }
        c.coaching.incomingAttendance.collectAsState().value?.let { IncomingAttendanceDialog(c, it) }
        c.coaching.incomingProposal.collectAsState().value?.let { IncomingProposalDialog(c, it) }
        c.coaching.incomingProgress.collectAsState().value?.let { IncomingProgressDialog(c, it) }
        c.coaching.incomingProfile.collectAsState().value?.let { IncomingProfileDialog(c, it) }
        // Il cambio palle sopra qualunque schermata: in partita e quando lo si prova dalle regole.
        val balls by c.ballsAnimation.collectAsState()
        if (balls != null) androidx.compose.runtime.key(balls) { NewBallsOverlay(LocalStrings.current.newBallsCall) { c.stopBallsAnimation() } }
        // "Eliminato · Annulla" per 6 secondi, sopra la barra in basso di qualunque schermata.
        Box(Modifier.fillMaxSize().systemBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 92.dp), contentAlignment = Alignment.BottomCenter) {
            UndoBar(c)
        }
    }
}

/** L'avviso con "Annulla" dopo un'eliminazione (vedi [MatchController.offerUndo]). */
@Composable
private fun UndoBar(c: MatchController) {
    val offer by c.undoOffer.collectAsState()
    var last by remember { mutableStateOf<MatchController.UndoOffer?>(null) }
    offer?.let { last = it }
    androidx.compose.animation.AnimatedVisibility(offer != null, enter = fadeIn(), exit = fadeOut()) {
        val o = last ?: return@AnimatedVisibility
        Surface(shape = RoundedCornerShape(14.dp), color = TsmColors.TextMain, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(o.text, color = TsmColors.Background, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).padding(vertical = 14.dp))
                TextButton(onClick = { c.undoLast() }) {
                    Text(LocalStrings.current.undoAction, color = TsmColors.Background, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/** Quanto restano sordi ai tocchi una schermata o un popup appena aperti. */
const val TAP_GUARD_MS = 450L

/**
 * Diventa true [TAP_GUARD_MS] dopo l'apertura: i pulsanti di un popup appena comparso ignorano il secondo
 * tocco di un doppio tocco fatto sotto (es. il punto della partita e poi "Annulla ultimo punto").
 */
@Composable
fun rememberArmed(): Boolean {
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TAP_GUARD_MS)
        armed = true
    }
    return armed
}

/** Conferma di un'azione che non si può annullare (cancellare, spegnere, chiudere). */
@Composable
fun ConfirmDialog(
    icon: ImageVector,
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
) {
    val s = LocalStrings.current
    val armed = rememberArmed()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, null, tint = if (danger) TsmColors.Danger else TsmColors.Orange) },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            Button(
                onClick = { if (armed) onConfirm() },
                colors = if (danger) ButtonDefaults.buttonColors(containerColor = TsmColors.Danger, contentColor = TsmColors.TextMain)
                else ButtonDefaults.buttonColors(),
            ) { Text(confirm) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
    )
}

/** Schermata standard: intestazione, contenuto scorrevole, barra pulsanti in basso. */
@Composable
fun ScreenScaffold(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    bottomBar: @Composable RowScope.() -> Unit,
    /** Pulsante facoltativo a destra del titolo. */
    action: (@Composable () -> Unit)? = null,
    /** Il "?" in alto: apre la guida alla sezione di questa schermata. */
    onHelp: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Scorrendo, l'intestazione si restringe: via il sottotitolo, icona e spazi più piccoli, il titolo su una riga.
    // Con un margine (si chiude oltre 48 px, si riapre sotto 4) e solo se c'è molto da scorrere: altrimenti, ingrandendosi
    // lo spazio del contenuto, la pagina tornerebbe in cima e l'intestazione si aprirebbe e chiuderebbe di continuo.
    val scroll = rememberScrollState()
    var collapsed by remember { mutableStateOf(false) }
    LaunchedEffect(scroll) {
        // Letto fuori dalla composizione: la schermata non si ridisegna a ogni pixel di scorrimento.
        androidx.compose.runtime.snapshotFlow { scroll.value to scroll.maxValue }.collect { (v, max) ->
            if (v > 48 && max > 400) collapsed = true else if (v < 4) collapsed = false
        }
    }
    val box by androidx.compose.animation.core.animateDpAsState(if (collapsed) 36.dp else 44.dp, label = "headerIcon")
    val pad by androidx.compose.animation.core.animateDpAsState(if (collapsed) 6.dp else 12.dp, label = "headerPad")
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = pad), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(box).clip(RoundedCornerShape(14.dp)).background(LocalArea.current),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = TsmColors.OnArea) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).animateContentSize()) {
                Text(
                    title, style = MaterialTheme.typography.headlineMedium, color = TsmColors.TextMain,
                    maxLines = if (collapsed) 1 else 3, overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null && !collapsed) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TsmColors.TextDim)
            }
            if (onHelp != null) IconButton(onClick = onHelp) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, LocalStrings.current.moreHelp, tint = TsmColors.TextDim)
            }
            if (action != null) {
                Spacer(Modifier.width(8.dp))
                action()
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
            Spacer(Modifier.height(8.dp))
        }
        Row(
            Modifier.fillMaxWidth().background(TsmColors.Surface).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = bottomBar,
        )
    }
}

@Composable
fun SectionCard(title: String, icon: ImageVector, accent: Color = TsmColors.Ball, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TsmColors.Surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = TsmColors.TextMain)
            }
            content()
        }
    }
}

data class SegOption(val label: String, val icon: ImageVector? = null, val color: Color = TsmColors.Ball, val onColor: Color = TsmColors.OnBall)

/** Selettore a segmenti (uno solo attivo). Con [columns] minore del numero di opzioni va a capo in più righe. */
@Composable
fun Segmented(
    options: List<SegOption>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, columns: Int = options.size,
    enabled: Boolean = true,
) {
    Column(
        modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f).clip(RoundedCornerShape(14.dp))
            .border(1.dp, TsmColors.Outline, RoundedCornerShape(14.dp)),
    ) {
        options.chunked(columns.coerceAtLeast(1)).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { c, o ->
                    val i = r * columns + c
                    val sel = i == selected
                    Row(
                        Modifier.weight(1f)
                            .background(if (sel) o.color else Color.Transparent)
                            .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(i) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (o.icon != null) {
                            Icon(o.icon, null, tint = if (sel) o.onColor else TsmColors.TextDim, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            o.label,
                            color = if (sel) o.onColor else TsmColors.TextMain,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 14.sp,
                        )
                    }
                }
                // Ultima riga incompleta: celle vuote per tenere la stessa larghezza.
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun SwitchRow(icon: ImageVector, title: String, hint: String?, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f).clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onChange(!checked) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = TsmColors.TextDim)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TsmColors.TextMain, style = MaterialTheme.typography.titleMedium)
            if (hint != null) Text(hint, color = TsmColors.TextDim, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = TsmColors.Ball, checkedThumbColor = TsmColors.OnBall),
        )
    }
}

@Composable
fun BigButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = TsmColors.Ball,
    onColor: Color = TsmColors.OnBall,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = onColor),
        contentPadding = ButtonPadding,
    ) {
        Icon(icon, null)
        Spacer(Modifier.width(8.dp))
        ButtonLabel(text, bold = true)
    }
}

/** Margini interni dei pulsanti grandi: più stretti di quelli di Material (24 dp) per lasciare posto al testo. */
private val ButtonPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)

/**
 * Testo dei pulsanti grandi: al massimo due righe e, se non ci sta (carattere grande del telefono, lingue lunghe),
 * si rimpicciolisce quanto basta invece di troncarsi. L'altezza del pulsante resta fissa: due pulsanti affiancati
 * restano uguali.
 */
@Composable
private fun ButtonLabel(text: String, color: Color = Color.Unspecified, bold: Boolean = false) {
    Text(
        text, color = color, fontWeight = if (bold) FontWeight.Bold else null, maxLines = 2, overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center, lineHeight = 1.1.em,
        autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 14.sp, stepSize = 0.5.sp),
    )
}

@Composable
fun GhostButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = ButtonPadding,
    ) {
        Icon(icon, null, tint = TsmColors.TextMain)
        Spacer(Modifier.width(8.dp))
        ButtonLabel(text, color = TsmColors.TextMain)
    }
}

/** Riga stato con pallino verde/rosso e un pulsante per sistemare. */
@Composable
fun RequirementRow(icon: ImageVector, label: String, ok: Boolean, action: String, onAction: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, null, tint = if (ok) TsmColors.Ok else TsmColors.Danger)
        Spacer(Modifier.width(10.dp))
        Text(label, color = TsmColors.TextMain, modifier = Modifier.weight(1f))
        if (ok) {
            Text("✓", color = TsmColors.Ok, fontWeight = FontWeight.Black, fontSize = 20.sp)
        } else {
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TsmColors.Orange, contentColor = TsmColors.OnOrange),
            ) { Text(action) }
        }
    }
}

@Composable
fun Pill(text: String, color: Color, onColor: Color, icon: ImageVector? = null, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = onColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = onColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Campo a tendina semplice: etichetta, valore attuale e voci del menu (chiave, testo). */
@Composable
fun <T> Picker(label: String, value: String, options: List<Pair<T, String>>, enabled: Boolean = true, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f)) {
        Text(label, color = TsmColors.TextDim, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Box {
            OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth(), enabled = enabled, shape = RoundedCornerShape(12.dp)) {
                Text(value, color = TsmColors.TextMain, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Filled.ArrowDropDown, null, tint = TsmColors.TextDim)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                for ((key, text) in options) {
                    DropdownMenuItem(text = { Text(text) }, onClick = {
                        open = false
                        onSelect(key)
                    })
                }
            }
        }
    }
}
