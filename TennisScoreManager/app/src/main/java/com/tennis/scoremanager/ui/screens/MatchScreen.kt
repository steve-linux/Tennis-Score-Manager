// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.key
import androidx.compose.material3.OutlinedTextField
import com.tennis.scoremanager.CountdownKind
import com.tennis.scoremanager.CountdownUi
import com.tennis.scoremanager.DetailAsk
import com.tennis.scoremanager.DetailPrompt
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.ble.BandInfo
import com.tennis.scoremanager.ble.BandProtocol
import com.tennis.scoremanager.ble.LinkState
import com.tennis.scoremanager.ble.StrapInfo
import com.tennis.scoremanager.data.Names
import com.tennis.scoremanager.data.PlayMode
import com.tennis.scoremanager.data.Reports
import com.tennis.scoremanager.data.StrokeStats
import com.tennis.scoremanager.model.BreakKind
import com.tennis.scoremanager.model.MatchState
import com.tennis.scoremanager.model.PointKind
import com.tennis.scoremanager.model.Side
import com.tennis.scoremanager.model.ScoreEngine
import com.tennis.scoremanager.model.PenaltyOutcome
import com.tennis.scoremanager.model.PenaltyKind
import com.tennis.scoremanager.model.TiebreakKind
import com.tennis.scoremanager.ui.BandSettingsPanel
import com.tennis.scoremanager.ui.LocalStrings
import com.tennis.scoremanager.ui.Pill
import com.tennis.scoremanager.ui.RemoteKeysInDialog
import com.tennis.scoremanager.ui.SegOption
import com.tennis.scoremanager.ui.Segmented
import com.tennis.scoremanager.ui.Strings
import com.tennis.scoremanager.ui.TsmColors
import com.tennis.scoremanager.ui.CameraChip
import com.tennis.scoremanager.ui.ReplayChip
import com.tennis.scoremanager.ui.TvChip
import com.tennis.scoremanager.ui.rememberArmed

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MatchScreen(c: MatchController) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val activity = context as? Activity
    val liveMatch by c.live.collectAsState()
    val lm = liveMatch ?: return
    val clock by c.clockMs.collectAsState()
    val cd by c.countdown.collectAsState()
    val msg by c.message.collectAsState()
    val end by c.endDialog.collectAsState()
    val serveOrder by c.serveOrderPrompt.collectAsState()
    val o by c.options.collectAsState()
    val bands by c.ble.bands.collectAsState()
    val straps by c.straps.collectAsState()
    val names = remember(lm.record.setup, s) { Names(lm.record.setup, s) }
    val state = lm.state
    val suspended = lm.record.suspended
    /** Il menu per lasciare la partita (tasto Esci e Indietro): al menu, nuova partita, chiudere l'app. */
    var leave by remember { mutableStateOf(false) }
    /** Ritiro (false) o squalifica (true) da confermare scegliendo il giocatore. */
    var confirmRetire by remember { mutableStateOf<Boolean?>(null) }
    var breakKind by remember { mutableStateOf<BreakKind?>(null) }
    var fixServe by remember { mutableStateOf(false) }
    var scoreSet by remember { mutableStateOf(false) }
    var receiveOrder by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf<String?>(null) }
    var umpireMenu by remember { mutableStateOf(false) }
    var penaltyKind by remember { mutableStateOf<PenaltyKind?>(null) }
    var bandSheet by remember { mutableStateOf<Side?>(null) }
    /** Schermo bloccato: i tocchi non fanno niente (braccialetti e telecomandi sì); si sblocca tenendo premuto. */
    var locked by rememberSaveable { mutableStateOf(false) }

    // Indietro non fa perdere niente: chiede cosa fare (la partita resta tra le sospese).
    BackHandler { leave = true }

    // "Al sole": luminosità al massimo e colori più netti finché si è in partita; uscendo torna tutto com'era.
    DisposableEffect(o.sun) {
        TsmColors.sun = o.sun
        activity?.window?.let { w ->
            w.attributes = w.attributes.apply {
                screenBrightness = if (o.sun) 1f else android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
        onDispose {
            TsmColors.sun = false
            activity?.window?.let { w ->
                w.attributes = w.attributes.apply { screenBrightness = android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // I messaggi (palla break, cambio campo...) compaiono sopra i tempi per 5 secondi: niente riga vuota che
            // ruba spazio ai tasti quando non c'è niente da dire, e niente salti dei tasti quando arrivano.
            Box(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimersRow(clock, cd, s)
                    // TV, moviola e telecamera su una riga loro: in mezzo ai due tempi non ci stavano (la telecamera
                    // finiva scritta in verticale e lo shot clock tagliato); se non ci stanno, vanno a capo.
                    androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TvChip(c)
                        ReplayChip(c)
                        CameraChip(c)
                    }
                }
                MessageBox(msg, Modifier.matchParentSize())
            }
            if (o.mode == PlayMode.BANDS) BandStatusRow(bands, c.bandBattery.collectAsState().value) { bandSheet = it }
            // Al sole solo quello che serve: punteggio, braccialetti e tasti.
            if (!o.sun && lm.record.strokes.isNotEmpty()) StrokesRow(lm.record.strokes)
            if (!o.sun && o.heartRate && straps.isNotEmpty()) HeartRow(straps)
            // Shot clock a zero: la violazione di tempo a portata di dito (di solito di chi serve).
            val shotOut by c.shotClockOut.collectAsState()
            if (shotOut && !state.isFinished && !suspended) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s.shotOutAsk, color = TsmColors.Orange, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    for (side in listOf(state.server, state.receiver)) {
                        Pill(names.short(side), TsmColors.player(side), TsmColors.onPlayer(side), Icons.Filled.Gavel) { c.penalty(side, PenaltyKind.TIME) }
                    }
                }
            }
            Scoreboard(state, names, s)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val playing = !suspended && !state.isFinished
                if (lm.record.options.detailedStats) {
                    val fault by c.faultPending.collectAsState()
                    DetailedPointButtons(state, names, s, playing, fault, onFault = { c.fault() }) { side, kind -> c.awardPoint(side, kind = kind) }
                } else {
                    PointButtons(state, names, s, enabled = playing) { c.awardPoint(it) }
                }
                val detail by c.detailPrompt.collectAsState()
                detail?.let { DetailBar(it, names, s, Modifier.align(Alignment.BottomCenter)) { k -> c.setPointDetail(k) } }
                if (suspended) {
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)).background(Color(0xCC0B1220)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Pause, null, tint = TsmColors.Orange, modifier = Modifier.size(56.dp))
                            Text(s.suspendedOverlay, color = TsmColors.Orange, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlButton(Icons.AutoMirrored.Filled.Undo, s.undoShort, Modifier.weight(1f), contentDescription = s.undoPoint) { c.undo() }
                ControlButton(
                    if (suspended) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    if (suspended) s.resume else s.suspend,
                    Modifier.weight(1f),
                    highlight = suspended,
                ) { c.toggleSuspend() }
                // Solo icona, come audio e blocco: "Annulla punto" e "Sospendi" restano leggibili.
                ControlButton(Icons.Filled.Gavel, null, Modifier.width(64.dp), contentDescription = s.umpireButton) { if (!state.isFinished) umpireMenu = true }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Audio solo icona (barrata quando è spento): lascia spazio a "Nuova partita" ed "Esci".
                ControlButton(
                    if (o.audio) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    null,
                    Modifier.width(64.dp),
                    contentDescription = if (o.audio) s.audioOn else s.audioOff,
                ) { c.toggleAudio() }
                ControlButton(Icons.Filled.Lock, null, Modifier.width(64.dp), contentDescription = s.lockScreen) { locked = true }
                ControlButton(Icons.Filled.WbSunny, null, Modifier.width(64.dp), highlight = o.sun, contentDescription = s.sunMode) { c.toggleSun() }
                // Uscire: al menu, partita nuova o app chiusa, in un posto solo (la partita resta tra le sospese).
                ControlButton(Icons.AutoMirrored.Filled.ExitToApp, s.exit, Modifier.weight(1f)) { leave = true }
            }
        }
        if (locked) LockOverlay(s) { locked = false }
    }

    if (umpireMenu) {
        AlertDialog(
            onDismissRequest = { umpireMenu = false },
            icon = { Icon(Icons.Filled.Gavel, null, tint = TsmColors.Orange) },
            title = { Text(s.umpireButton, fontWeight = FontWeight.Black) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    @Composable fun item(text: String, onClick: () -> Unit) =
                        OutlinedButton(onClick = { umpireMenu = false; onClick() }, modifier = Modifier.fillMaxWidth()) { Text(text, color = TsmColors.TextMain, textAlign = TextAlign.Center) }
                    // Prima del primo punto c'è anche il riscaldamento.
                    if (c.canWarmUp()) item(s.warmupButton) { c.warmUp() }
                    Text(s.penaltyHint, fontSize = 13.sp, color = TsmColors.TextDim)
                    item(s.penaltyCode) { penaltyKind = PenaltyKind.CODE }
                    item(s.penaltyTime) { penaltyKind = PenaltyKind.TIME }
                    item(s.breakMedical) { breakKind = BreakKind.MEDICAL }
                    item(s.breakToilet) { breakKind = BreakKind.TOILET }
                    item(s.serverFixButton) { fixServe = true }
                    if (state.rules.doubles) item(s.receiveOrderButton) { receiveOrder = true }
                    item(s.endsFixButton) { c.fixServe(ends = true) }
                    item(s.scoreSetButton) { scoreSet = true }
                    item(s.noteButton) { noteText = "" }
                    OutlinedButton(onClick = { umpireMenu = false; confirmRetire = false }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Flag, null, tint = TsmColors.Orange)
                        Spacer(Modifier.width(6.dp))
                        Text(s.retireButton, color = TsmColors.TextMain)
                    }
                    item(s.disqualifyButton) { confirmRetire = true }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { umpireMenu = false }) { Text(s.back) } },
        )
    }

    penaltyKind?.let { kind ->
        AlertDialog(
            onDismissRequest = { penaltyKind = null },
            icon = { Icon(Icons.Filled.Gavel, null, tint = TsmColors.Orange) },
            title = { Text(if (kind == PenaltyKind.CODE) s.penaltyCode else s.penaltyTime, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.penaltyWho)
                    for (side in Side.entries) {
                        // Sotto il nome, cosa comporta: si vede prima di toccare.
                        val out = when (ScoreEngine.penaltyOutcome(state, side, kind)) {
                            PenaltyOutcome.WARNING -> s.penaltyOutWarning
                            PenaltyOutcome.POINT -> s.penaltyOutPoint
                            PenaltyOutcome.GAME -> s.penaltyOutGame
                            PenaltyOutcome.SERVE -> s.penaltyOutServe
                        }
                        OutlinedButton(onClick = { penaltyKind = null; c.penalty(side, kind) }, modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(names.side(side), color = TsmColors.player(side), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text(out, color = TsmColors.TextDim, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { penaltyKind = null }) { Text(s.back) } },
        )
    }

    confirmRetire?.let { dq ->
        AlertDialog(
            onDismissRequest = { confirmRetire = null },
            icon = { Icon(if (dq) Icons.Filled.Gavel else Icons.Filled.Flag, null, tint = TsmColors.Orange) },
            title = { Text(if (dq) s.disqualifyTitle else s.retireTitle, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (dq) s.disqualifyHint else s.retireHint)
                    for (side in Side.entries) OutlinedButton(onClick = { confirmRetire = null; c.retire(side, dq) }, modifier = Modifier.fillMaxWidth()) {
                        Text(names.side(side), color = TsmColors.player(side), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { confirmRetire = null }) { Text(s.back) } },
        )
    }

    if (scoreSet) com.tennis.scoremanager.ui.ScoreSetDialog(state, names, { sets, g1, g2, pt1, pt2, server, player ->
        if (c.setScore(sets, g1, g2, pt1, pt2, server, player)) scoreSet = false
    }) { scoreSet = false }

    if (receiveOrder) {
        var r1 by remember { mutableIntStateOf(state.recv1 ?: 0) }
        var r2 by remember { mutableIntStateOf(state.recv2 ?: 0) }
        AlertDialog(
            onDismissRequest = { receiveOrder = false },
            title = { Text(s.receiveOrderButton, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (side in Side.entries) {
                        Text(s.receiveWho(names.short(side)), color = TsmColors.player(side), fontWeight = FontWeight.Bold)
                        Segmented(
                            names.players(side).map { SegOption(it, null, TsmColors.player(side), TsmColors.onPlayer(side)) },
                            selected = if (side == Side.P1) r1 else r2, onSelect = { i -> if (side == Side.P1) r1 = i else r2 = i },
                        )
                    }
                }
            },
            confirmButton = { Button(onClick = { receiveOrder = false; c.setReceiveOrder(r1, r2); c.showMessage(s.receiveSet) }) { Text(s.confirm) } },
            dismissButton = { TextButton(onClick = { receiveOrder = false }) { Text(s.back) } },
        )
    }

    noteText?.let { text ->
        AlertDialog(
            onDismissRequest = { noteText = null },
            title = { Text(s.noteButton, fontWeight = FontWeight.Black) },
            text = { OutlinedTextField(text, { noteText = it.take(300) }, Modifier.fillMaxWidth(), placeholder = { Text(s.noteHint) }, minLines = 2) },
            confirmButton = { Button(onClick = { c.addMatchNote(text); noteText = null }, enabled = text.isNotBlank()) { Text(s.confirm) } },
            dismissButton = { TextButton(onClick = { noteText = null }) { Text(s.back) } },
        )
    }

    if (fixServe) {
        AlertDialog(
            onDismissRequest = { fixServe = false },
            title = { Text(s.serverFixButton, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.serverFixWho)
                    // Nel doppio i quattro giocatori; chi serve adesso è già evidenziato.
                    for (side in Side.entries) for ((i, name) in names.players(side).withIndex()) {
                        val now = state.server == side && state.serverPlayer == i
                        OutlinedButton(onClick = { fixServe = false; if (!now) c.fixServe(side, i) }, modifier = Modifier.fillMaxWidth()) {
                            Text(name, color = TsmColors.player(side), fontWeight = if (now) FontWeight.Black else FontWeight.Bold)
                            if (now) Text("  ✓", color = TsmColors.Ball)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { fixServe = false }) { Text(s.back) } },
        )
    }

    breakKind?.let { kind ->
        AlertDialog(
            onDismissRequest = { breakKind = null },
            title = { Text(if (kind == BreakKind.MEDICAL) s.breakMedical else s.breakToilet, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.breakWho)
                    for (side in Side.entries) OutlinedButton(onClick = { breakKind = null; c.takeBreak(side, kind) }, modifier = Modifier.fillMaxWidth()) {
                        Text(names.side(side), color = TsmColors.player(side), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { breakKind = null }) { Text(s.back) } },
        )
    }

    if (leave) {
        val armed = rememberArmed()
        AlertDialog(
            onDismissRequest = { leave = false },
            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = TsmColors.Orange) },
            title = { Text(s.leaveTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.exitConfirmText)
                    @Composable fun item(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) =
                        OutlinedButton(onClick = { if (armed) { leave = false; onClick() } }, modifier = Modifier.fillMaxWidth()) {
                            Icon(icon, null, tint = TsmColors.TextMain)
                            Spacer(Modifier.width(8.dp))
                            Text(text, color = TsmColors.TextMain, modifier = Modifier.weight(1f))
                        }
                    item(Icons.Filled.Home, s.leaveToMenu) { c.leaveMatch() }
                    item(Icons.Filled.AddCircle, s.newMatch) { c.newMatch() }
                    item(Icons.Filled.PowerSettingsNew, s.closeApp) { activity?.let { c.exitApp(it) } }
                    if (o.mode == PlayMode.BANDS && o.bandsOffAtEnd) Text(s.exitConfirmBands, color = TsmColors.TextDim, fontSize = 13.sp)
                }
            },
            confirmButton = { TextButton(onClick = { leave = false }) { Text(s.keepPlaying) } },
        )
    }

    bandSheet?.let { first ->
        var side by remember(first) { mutableStateOf(first) }
        ModalBottomSheet(onDismissRequest = { bandSheet = null }, containerColor = TsmColors.Surface) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(s.bandSettings, color = TsmColors.TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Segmented(
                    Side.entries.map { SegOption(names.short(it), Icons.Filled.Watch, TsmColors.player(it), TsmColors.onPlayer(it)) },
                    selected = side.ordinal,
                    onSelect = { side = Side.entries[it] },
                )
                BandSettingsPanel(c, side)
            }
        }
    }

    if (end && state.isFinished) {
        val w = state.winner ?: Side.P1
        val armed = rememberArmed()
        AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            icon = { Icon(Icons.Filled.EmojiEvents, null, tint = TsmColors.player(w), modifier = Modifier.size(40.dp)) },
            title = { Text(s.endDialogTitle, fontWeight = FontWeight.Black) },
            text = {
                RemoteKeysInDialog(c)
                Text(
                    (state.retired?.let { (if (state.disqualified) s.disqualifyBy(names.side(it)) else s.retireBy(names.side(it))) + "\n" } ?: "") + s.endDialogText(names.side(w), Reports.resultLine(state, w, s), state.rules.doubles),
                    fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = { if (armed) c.confirmEnd() },
                    colors = ButtonDefaults.buttonColors(containerColor = TsmColors.Ball, contentColor = TsmColors.OnBall),
                ) {
                    Icon(Icons.Filled.Check, null)
                    Spacer(Modifier.width(6.dp))
                    Text(s.matchConcluded, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { if (armed) c.undo() }) {
                    Icon(Icons.AutoMirrored.Filled.Undo, null, tint = TsmColors.TextMain)
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.retired != null) (if (state.disqualified) s.disqualifyUndo else s.retireUndo) else s.undoLastPoint, color = TsmColors.TextMain)
                }
            },
        )
    }

    if (serveOrder && state.rules.doubles && !end) {
        var p1 by remember(state.setNumber) { mutableIntStateOf(state.order1) }
        var p2 by remember(state.setNumber) { mutableIntStateOf(state.order2) }
        var r1 by remember(state.setNumber) { mutableIntStateOf(state.recv1 ?: 0) }
        var r2 by remember(state.setNumber) { mutableIntStateOf(state.recv2 ?: 0) }
        AlertDialog(
            onDismissRequest = { c.setServeOrder(p1, p2); c.setReceiveOrder(r1, r2) },
            icon = { Icon(Icons.Filled.SportsTennis, null, tint = TsmColors.Ball) },
            title = { Text(s.serveOrderTitle(state.setNumber)) },
            text = {
                RemoteKeysInDialog(c)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (side in listOf(state.setStartServer, state.setStartServer.other)) {
                        Text(s.whoServesFirst(names.short(side)), color = TsmColors.player(side), fontWeight = FontWeight.Bold)
                        Segmented(
                            names.players(side).map { SegOption(it, null, TsmColors.player(side), TsmColors.onPlayer(side)) },
                            selected = if (side == Side.P1) p1 else p2,
                            onSelect = { i -> if (side == Side.P1) p1 = i else p2 = i },
                        )
                    }
                    // E chi risponde da destra (parità), squadra per squadra.
                    for (side in Side.entries) {
                        Text(s.receiveWho(names.short(side)), color = TsmColors.player(side), fontSize = 13.sp)
                        Segmented(
                            names.players(side).map { SegOption(it, null, TsmColors.player(side), TsmColors.onPlayer(side)) },
                            selected = if (side == Side.P1) r1 else r2, onSelect = { i -> if (side == Side.P1) r1 = i else r2 = i },
                        )
                    }
                }
            },
            confirmButton = { Button(onClick = { c.setServeOrder(p1, p2); c.setReceiveOrder(r1, r2) }) { Text(s.confirm) } },
        )
    }
}

private fun formatClock(ms: Long): String {
    val t = ms / 1000
    return String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", t / 3600, (t / 60) % 60, t % 60)
}

private fun formatCountdown(sec: Int): String = if (sec >= 60) String.format(java.util.Locale.ROOT, "%d:%02d", sec / 60, sec % 60) else sec.toString()

@Composable
private fun TimersRow(clock: Long, cd: CountdownUi?, s: Strings, middle: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column {
            Text(s.matchTime, color = TsmColors.TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(formatClock(clock), color = TsmColors.TextMain, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.padding(top = 10.dp)) { middle() }
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            val label = when (cd?.kind) {
                CountdownKind.CHANGEOVER -> s.changeoverTime
                CountdownKind.SET_BREAK -> s.setBreakTime
                CountdownKind.TIEBREAK_BREAK -> s.tiebreakTime
                CountdownKind.MEDICAL -> s.medicalTime
                CountdownKind.TOILET -> s.toiletTime
                CountdownKind.WARMUP -> s.warmupTime
                else -> s.shotClock
            }
            val red = cd != null && cd.seconds <= 5
            val color by animateColorAsState(if (red) TsmColors.Danger else TsmColors.TextMain, label = "cd")
            Text(label, color = if (cd?.kind == CountdownKind.SHOT_CLOCK || cd == null) TsmColors.TextDim else TsmColors.Orange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(cd?.let { formatCountdown(it.seconds) } ?: "--", color = color, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

/** Stato dei braccialetti; toccandone uno si aprono le sue impostazioni. */
@Composable
private fun BandStatusRow(bands: Map<Side, BandInfo>, battery: Map<Side, com.tennis.scoremanager.BandBattery>, onOpen: (Side) -> Unit) {
    val s = LocalStrings.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        for (side in Side.entries) {
            val b = bands[side]
            val (icon, ok) = when (b?.state) {
                LinkState.READY -> Icons.Filled.BluetoothConnected to true
                LinkState.POWERED_OFF -> Icons.Filled.PowerSettingsNew to false
                else -> Icons.Filled.BluetoothDisabled to false
            }
            val bat = battery[side]
            val low = bat != null && !bat.charging && bat.percent <= 20
            Pill(
                s.playerTag(side.ordinal + 1) +
                    ((bat?.percent ?: b?.battery)?.let { " · $it%" } ?: "") +
                    (if (bat?.charging == true || b?.charging == true) " ⚡" else "") +
                    (bat?.leftText()?.let { " · $it" } ?: ""),
                when {
                    low -> TsmColors.Danger
                    ok -> TsmColors.player(side)
                    else -> TsmColors.SurfaceHigh
                },
                if (low) TsmColors.TextMain else if (ok) TsmColors.onPlayer(side) else TsmColors.TextDim,
                icon,
                onClick = { onOpen(side) },
            )
        }
        Spacer(Modifier.weight(1f))
        Icon(
            Icons.Filled.Tune, null, tint = TsmColors.TextDim,
            modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).clickable { onOpen(Side.P1) },
        )
    }
}

/** Battito dal vivo delle fasce: "♥ G1 142"; "--" se la fascia non manda (staccata, asciutta, lontana). */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun HeartRow(straps: Map<com.tennis.scoremanager.data.Wearer, StrapInfo>) {
    val s = LocalStrings.current
    // Nel doppio fino a quattro (G1, G1B, G2, G2B): vanno a capo se non ci stanno.
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (w in listOf(com.tennis.scoremanager.data.Wearer.P1, com.tennis.scoremanager.data.Wearer.P1B, com.tennis.scoremanager.data.Wearer.P2, com.tennis.scoremanager.data.Wearer.P2B)) {
            val st = straps[w] ?: continue
            val bpm = st.bpm
            Pill(
                "${com.tennis.scoremanager.ui.wearerTag(s, w)} · ${bpm ?: "--"} bpm",
                if (bpm != null) TsmColors.player(w.side) else TsmColors.SurfaceHigh,
                if (bpm != null) TsmColors.onPlayer(w.side) else TsmColors.TextDim,
                Icons.Filled.Favorite,
            )
        }
    }
}

/** Colpi riconosciuti dai braccialetti finora: "G1  D 12 · R 8 · S 5 · V 3". */
@Composable
private fun StrokesRow(strokes: Map<Side, StrokeStats>) {
    val s = LocalStrings.current
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        for (side in Side.entries) {
            val st = strokes[side] ?: continue
            Text(s.playerTag(side.ordinal + 1), color = TsmColors.player(side), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(
                (0 until BandProtocol.STROKE_COUNT).joinToString(" · ") { "${s.strokeAbbr(it)} ${st.count(it)}" },
                color = TsmColors.TextDim, fontSize = 12.sp, maxLines = 1,
            )
        }
    }
}

/**
 * Riquadro arancione sopra i tempi: compare per 5 secondi con il messaggio, poi sparisce.
 * Il testo va su due righe e si rimpicciolisce di poco se serve: con il carattere di sistema ingrandito non si perde.
 */
@Composable
private fun MessageBox(msg: String?, modifier: Modifier) {
    // L'ultimo messaggio resta durante la dissolvenza in uscita.
    var last by remember { mutableStateOf("") }
    if (msg != null) last = msg
    androidx.compose.animation.AnimatedVisibility(msg != null, modifier, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier.fillMaxSize().heightIn(min = 50.dp).clip(RoundedCornerShape(14.dp)).background(TsmColors.Orange)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(last, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "msgText") { m ->
                Text(
                    m, color = TsmColors.OnOrange, fontWeight = FontWeight.Black, fontSize = 20.sp, lineHeight = 23.sp,
                    maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun Scoreboard(state: MatchState, names: Names, s: Strings) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(TsmColors.Surface).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            for (i in state.sets.indices) HeaderCell("S${i + 1}", 30.dp)
            HeaderCell(s.setsHeader, 52.dp)
            HeaderCell(s.gamesHeader, 58.dp)
        }
        for (side in Side.entries) {
            val serving = !state.isFinished && state.server == side
            Row(Modifier.fillMaxWidth().height(if (state.rules.doubles) 52.dp else 44.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(6.dp).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(TsmColors.player(side)))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.width(20.dp), contentAlignment = Alignment.Center) {
                    if (serving) Icon(Icons.Filled.SportsTennis, null, tint = TsmColors.Ball, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    val players = names.players(side)
                    players.forEachIndexed { i, p ->
                        val bold = !state.rules.doubles || (serving && state.serverPlayer == i)
                        Text(
                            p, color = TsmColors.player(side), maxLines = 1, overflow = TextOverflow.Ellipsis,
                            fontSize = if (players.size > 1) 15.sp else 20.sp,
                            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
                for (set in state.sets) {
                    Box(Modifier.width(30.dp), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                set.shown(side).toString(),
                                color = if (!set.partial && set.winner == side) TsmColors.TextMain else TsmColors.TextDim,
                                fontSize = if (set.matchTiebreak) 15.sp else 18.sp,
                                fontWeight = if (!set.partial && set.winner == side) FontWeight.Bold else FontWeight.Normal,
                            )
                            if (set.hasTiebreak && !set.matchTiebreak && set.winner != side) {
                                Text(set.tb(side).toString(), color = TsmColors.TextDim, fontSize = 10.sp)
                            }
                        }
                    }
                }
                ScoreCell(state.setsWon(side).toString(), 52.dp, TsmColors.SurfaceHigh, TsmColors.TextMain)
                Spacer(Modifier.width(4.dp))
                ScoreCell(state.games(side).toString(), 54.dp, TsmColors.player(side).copy(alpha = 0.22f), TsmColors.player(side))
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Text(text, color = TsmColors.TextDim, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(width))
}

@Composable
private fun ScoreCell(text: String, width: androidx.compose.ui.unit.Dp, bg: Color, fg: Color) {
    Box(Modifier.width(width).height(40.dp).clip(RoundedCornerShape(10.dp)).background(bg), contentAlignment = Alignment.Center) {
        Text(text, color = fg, fontSize = 26.sp, fontWeight = FontWeight.Black)
    }
}

/**
 * I due tasti quadrati seguono la posizione reale dei giocatori vista dal giudice di sedia:
 * a ogni cambio campo si scambiano di posto.
 */
@Composable
private fun PointButtons(state: MatchState, names: Names, s: Strings, enabled: Boolean, onPoint: (Side) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val gap = 12.dp
        val label = 30.dp
        val sizeDp = min((maxWidth - gap) / 2, maxHeight - label - 6.dp).coerceAtLeast(0.dp)
        Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(gap)) {
            val left = state.leftSide()
            for (side in listOf(left, left.other)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = { onPoint(side) },
                        enabled = enabled,
                        shape = RoundedCornerShape(24.dp),
                        color = TsmColors.player(side),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(sizeDp),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                names.short(side), color = TsmColors.onPlayer(side), fontWeight = FontWeight.Bold,
                                fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                            )
                            Text(
                                state.pointLabel(side), color = TsmColors.onPlayer(side),
                                fontSize = (sizeDp.value * 0.42f).coerceIn(40f, 110f).sp, fontWeight = FontWeight.Black,
                            )
                            Text(
                                when (state.tiebreak) {
                                    TiebreakKind.SET -> s.msgTiebreak
                                    TiebreakKind.MATCH -> s.msgMatchTiebreak
                                    TiebreakKind.NONE -> " "
                                },
                                color = TsmColors.onPlayer(side).copy(alpha = 0.8f),
                                fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.height(label), contentAlignment = Alignment.Center) {
                        if (!state.isFinished && state.server == side) {
                            val who = if (state.rules.doubles) " · " + names.player(side, state.serverPlayer) else ""
                            Pill(s.onServe + who, TsmColors.Ball, TsmColors.OnBall, Icons.Filled.SportsTennis)
                        } else if (!state.isFinished && state.rules.doubles) {
                            // Doppio con l'ordine di risposta detto: chi risponde a questo punto.
                            state.receiverPlayer?.let { rp -> Pill(s.receiving(names.player(side, rp)), TsmColors.SurfaceHigh, TsmColors.TextMain) }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Statistiche dettagliate: al posto dei due tasti grandi, ace e fallo per chi serve e, per ogni giocatore,
 * vincente, errore e punto semplice. Ogni tasto dà già il punto a qualcuno; solo la prima fuori non lo dà.
 * Le colonne seguono la posizione reale dei giocatori, come i tasti grandi.
 */
@Composable
private fun DetailedPointButtons(
    state: MatchState,
    names: Names,
    s: Strings,
    enabled: Boolean,
    fault: Boolean,
    onFault: () -> Unit,
    onPoint: (Side, PointKind?) -> Unit,
) {
    val server = state.server
    val gap = 8.dp
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
        // Fuori dal tie-break e dal game normale non cambia niente: ace e fallo valgono sempre per chi serve.
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
            // Nel doppio il nome di chi serve davvero, non della coppia.
            val serverName = if (state.rules.doubles) names.player(server, state.serverPlayer) else names.short(server)
            PadButton(s.btnAce, s.serveOf(serverName), TsmColors.player(server), TsmColors.onPlayer(server), enabled,
                Modifier.weight(1f)) { onPoint(server, PointKind.ACE) }
            PadButton(if (fault) s.btnDoubleFault else s.btnFault, if (fault) s.secondServe else s.firstServe,
                TsmColors.Orange, TsmColors.OnOrange, enabled, Modifier.weight(1f)) { onFault() }
        }
        Row(Modifier.fillMaxWidth().weight(4f), horizontalArrangement = Arrangement.spacedBy(gap)) {
            val left = state.leftSide()
            for (side in listOf(left, left.other)) {
                Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
                    // Nome e punteggio del game: qui non ci sono i tasti grandi che li mostrano.
                    Column(
                        Modifier.fillMaxWidth().weight(1.3f).clip(RoundedCornerShape(16.dp)).background(TsmColors.Surface)
                            .border(2.dp, TsmColors.player(side), RoundedCornerShape(16.dp)).padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(names.short(side), color = TsmColors.player(side), fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(state.pointLabel(side), color = TsmColors.TextMain, fontSize = 34.sp, fontWeight = FontWeight.Black)
                        if (!state.isFinished && server == side) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(TsmColors.Ball))
                        }
                    }
                    PadButton(s.btnWinner, null, TsmColors.player(side), TsmColors.onPlayer(side), enabled, Modifier.weight(1f)) {
                        onPoint(side, PointKind.WINNER)
                    }
                    // L'errore è di questo giocatore, quindi il punto va all'altro.
                    PadButton(s.btnError, null, TsmColors.SurfaceHigh, TsmColors.TextMain, enabled, Modifier.weight(1f),
                        border = TsmColors.player(side)) { onPoint(side.other, PointKind.ERROR) }
                    PadButton(s.btnPoint, null, TsmColors.player(side).copy(alpha = 0.55f), TsmColors.onPlayer(side), enabled,
                        Modifier.weight(0.8f)) { onPoint(side, null) }
                }
            }
        }
    }
}

/**
 * Velo sopra la schermata bloccata: il punteggio resta visibile, i tocchi si fermano qui. Si sblocca tenendo
 * premuto il lucchetto (un tocco solo non basta, così non si sblocca per sbaglio in tasca).
 */
@Composable
private fun LockOverlay(s: Strings, onUnlock: () -> Unit) {
    var hint by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(Color(0x660B1220)).pointerInput(Unit) { detectTapGestures { hint = true } },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.systemBarsPadding().padding(bottom = 24.dp).clip(RoundedCornerShape(24.dp)).background(TsmColors.Surface)
                .border(2.dp, if (hint) TsmColors.Orange else TsmColors.Outline, RoundedCornerShape(24.dp)).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(TsmColors.Ball)
                    .pointerInput(Unit) { detectTapGestures(onTap = { hint = true }, onLongPress = { onUnlock() }) },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Lock, s.lockScreen, tint = TsmColors.OnBall, modifier = Modifier.size(36.dp)) }
            Text(s.lockedTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
            Text(s.unlockHint, color = if (hint) TsmColors.Orange else TsmColors.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Domanda facoltativa sul punto appena segnato, sopra i tasti: dal braccialetto o dal telecomando "come è finito?"
 * (ace solo se l'ha vinto chi serviva), dopo un errore "gratuito o forzato?". Sparisce da sola.
 */
@Composable
private fun DetailBar(p: DetailPrompt, names: Names, s: Strings, modifier: Modifier, onPick: (PointKind?) -> Unit) {
    val loser = p.winner.other
    val options: List<Triple<String, PointKind, Color>> = when (p.ask) {
        DetailAsk.OUTCOME -> listOfNotNull(
            Triple(s.btnAce, PointKind.ACE, TsmColors.player(p.winner)).takeIf { p.winner == p.server },
            Triple(s.detailWinnerOf(names.short(p.winner)), PointKind.WINNER, TsmColors.player(p.winner)),
            Triple(s.detailErrorOf(names.short(loser)), PointKind.ERROR, TsmColors.player(loser)),
        )
        DetailAsk.ERROR_TYPE -> listOf(
            Triple(s.detailUnforced, PointKind.UNFORCED_ERROR, TsmColors.Orange),
            Triple(s.detailForced, PointKind.FORCED_ERROR, TsmColors.SurfaceHigh),
        )
    }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(TsmColors.Surface)
            .border(2.dp, TsmColors.Ball, RoundedCornerShape(18.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (p.ask == DetailAsk.OUTCOME) s.detailAskOutcome else s.detailAskErrorType, color = TsmColors.TextMain,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("✕", color = TsmColors.TextDim, fontSize = 20.sp, modifier = Modifier.clickable { onPick(null) }.padding(horizontal = 8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (label, kind, color) ->
                val fg = if (color == TsmColors.SurfaceHigh) TsmColors.TextMain else if (color == TsmColors.Orange) TsmColors.OnOrange
                    else TsmColors.onPlayer(if (color == TsmColors.player(Side.P1)) Side.P1 else Side.P2)
                PadButton(label, null, color, fg, true, Modifier.weight(1f).height(56.dp)) { onPick(kind) }
            }
        }
    }
}

@Composable
private fun PadButton(
    text: String,
    sub: String?,
    bg: Color,
    fg: Color,
    enabled: Boolean,
    modifier: Modifier,
    border: Color? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = border?.let { BorderStroke(3.dp, it) },
        modifier = modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center)
            if (sub != null) {
                Text(sub, color = fg.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ControlButton(
    icon: ImageVector,
    text: String?,
    modifier: Modifier,
    highlight: Boolean = false,
    contentDescription: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) TsmColors.Orange else TsmColors.SurfaceHigh,
        modifier = modifier.height(56.dp),
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription, tint = if (highlight) TsmColors.OnOrange else TsmColors.TextMain, modifier = Modifier.size(26.dp))
            if (text != null) {
                Spacer(Modifier.width(8.dp))
                Text(text, color = if (highlight) TsmColors.OnOrange else TsmColors.TextMain, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
