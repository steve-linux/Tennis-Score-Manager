// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui.screens

import android.content.Intent
import androidx.core.net.toUri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.arena.Arena
import com.tennis.scoremanager.ble.LinkState
import com.tennis.scoremanager.model.Side
import com.tennis.scoremanager.ui.GhostButton
import com.tennis.scoremanager.ui.LocalStrings
import com.tennis.scoremanager.ui.QrCode
import com.tennis.scoremanager.ui.ScreenScaffold
import com.tennis.scoremanager.ui.SectionCard
import com.tennis.scoremanager.ui.SegOption
import com.tennis.scoremanager.ui.Segmented
import com.tennis.scoremanager.ui.SwitchRow
import com.tennis.scoremanager.ui.TsmColors
import kotlinx.coroutines.launch

/**
 * TSM Arena: tennis sulla TV coi braccialetti come racchette. Qui si scelgono giocatori e opzioni e si vede
 * l'indirizzo da aprire sulla TV; il gioco vero è la pagina arena.html, servita da questo telefono.
 */
@Composable
fun ArenaScreen(c: MatchController) {
    val s = LocalStrings.current
    val context = LocalContext.current
    BackHandler { c.back() }
    // Si gioca guardando la TV: lo schermo del telefono non deve spegnersi (l'app resterebbe in pausa).
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    // App appena installata: senza "Dispositivi nelle vicinanze" i braccialetti non si vedono e la schermata direbbe solo
    // "non collegato". I permessi si chiedono qui, e appena concessi i braccialetti si ricollegano.
    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions(),
    ) { c.arenaBandsAgain() }
    LaunchedEffect(Unit) {
        if (!c.ble.hasPermissions()) permLauncher.launch(com.tennis.scoremanager.ble.BleManager.requiredPermissions())
    }
    val a by c.arena.collectAsState()
    val bands by c.ble.bands.collectAsState()
    val students by c.students.collectAsState()
    val addresses by c.tvServer.addresses.collectAsState()
    val port by c.tvServer.port.collectAsState()
    val screens by c.tvServer.arenaClients.collectAsState()
    val paused by c.arenaPaused.collectAsState()
    val calib by c.arenaCalib.collectAsState()
    calib?.let { ArenaCalibScreen(c, it) }
    // Taratura che serve per giocare (direzione col polso accesa, braccialetto 2.6, giocatore non tarato): si apre da
    // sola, una volta per giocatore; chiusa, resta l'avviso in cima e la TV non fa partire la partita.
    val needSide = remember(a, bands) { c.arenaSidesInPlay().firstOrNull { c.arenaNeedsCalib(it) } }
    var offered by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(needSide) {
        val side = needSide ?: return@LaunchedEffect
        val key = c.arenaAimKey(side)
        if (key !in offered && c.arenaCalib.value == null) {
            offered = offered + key
            c.arenaCalibStart(side, required = true)
        }
    }
    var askRestart by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    if (askRestart) androidx.compose.material3.AlertDialog(
        onDismissRequest = { askRestart = false },
        icon = { androidx.compose.material3.Icon(Icons.Filled.Replay, null, tint = TsmColors.Ball) },
        text = { Text(s.arenaRestartAsk) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { askRestart = false; c.arenaRestart() }) { Text(s.arenaRestart) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { askRestart = false }) { Text(s.cancel) } },
    )

    ScreenScaffold(
        onHelp = { c.openHelp("8.4") },
        title = s.arenaTitle,
        subtitle = s.arenaHint,
        icon = Icons.Filled.SportsEsports,
        bottomBar = {
            GhostButton(s.back, Icons.AutoMirrored.Filled.ArrowBack, { c.back() }, Modifier.weight(1f))
            GhostButton(s.arenaPreview, Icons.Filled.OpenInBrowser, {
                port?.let { p -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, "http://127.0.0.1:$p/arena".toUri())) } }
            }, Modifier.weight(1f), enabled = port != null)
        },
    ) {
        // --- Taratura che manca: Arena è ferma
        needSide?.let { side ->
            SectionCard(s.arenaCalNeeded, Icons.Filled.Tune) {
                Text(c.arenaName(side), color = TsmColors.Orange, fontWeight = FontWeight.Bold)
                Text(s.arenaCalNeededHint, color = TsmColors.TextDim, fontSize = 13.sp)
                com.tennis.scoremanager.ui.BigButton(s.arenaCalTitle, Icons.Filled.Tune, { c.arenaCalibStart(side, required = true) }, Modifier.fillMaxWidth())
                GhostButton(s.arenaCalSkip, Icons.Filled.SportsTennis, { c.updateArena { it.copy(wristAim = false) } }, Modifier.fillMaxWidth())
            }
        }

        // --- Comandi della partita sulla TV: pausa, partita nuova, volume
        SectionCard(s.arenaNow, Icons.Filled.SportsEsports) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.tennis.scoremanager.ui.BigButton(
                    if (paused) s.arenaResume else s.arenaPause, if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    { c.arenaPause(!paused) }, Modifier.weight(1f),
                )
                GhostButton(s.arenaRestart, Icons.Filled.Replay, { askRestart = true }, Modifier.weight(1f))
            }
            var vol by androidx.compose.runtime.remember(a.volume) { androidx.compose.runtime.mutableFloatStateOf(a.volume.toFloat()) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(Icons.AutoMirrored.Filled.VolumeUp, s.arenaVolume, tint = TsmColors.TextDim)
                Spacer(Modifier.width(8.dp))
                Text(s.arenaVolume, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("${vol.toInt()}%", color = TsmColors.Ball, fontWeight = FontWeight.Bold)
            }
            androidx.compose.material3.Slider(
                value = vol, onValueChange = { vol = it }, valueRange = 0f..100f, steps = 9,
                onValueChangeFinished = { c.updateArena { it.copy(volume = vol.toInt()) } },
            )
            Text(s.arenaNowHint, color = TsmColors.TextDim, fontSize = 13.sp)
        }

        // --- TV
        SectionCard(s.arenaTv, Icons.Filled.Tv) {
            val url = port?.let { c.arenaUrl(addresses.firstOrNull()) }
            if (url == null) {
                Text(s.tvNoNetwork, color = TsmColors.Orange, fontSize = 14.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QrCode(url, 120.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.tvAddress, color = TsmColors.TextDim, fontSize = 12.sp)
                        Text(url.removePrefix("http://"), color = TsmColors.Ball, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text(s.arenaScreens(screens), color = if (screens > 0) TsmColors.Ok else TsmColors.TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Text(s.arenaTvHint, color = TsmColors.TextDim, fontSize = 13.sp)
        }

        // --- Giocatori e braccialetti
        SectionCard(s.arenaPlayers, Icons.Filled.Groups) {
            Segmented(
                listOf(SegOption(s.arenaVsCpu, Icons.Filled.Person), SegOption(s.arenaTwoPlayers, Icons.Filled.Groups)),
                if (a.twoPlayers) 1 else 0,
                { i -> c.updateArena { it.copy(twoPlayers = i == 1) } },
            )
            val sides = if (a.twoPlayers) Side.entries else listOf(Side.P1)
            for (side in sides) {
                val chosen = if (side == Side.P1) a.p1 else a.p2
                PlayerPick(
                    label = c.arenaName(side),
                    options = listOf(null to (if (side == Side.P1) s.arenaYou else s.player2)) + students.map { it.id to it.name },
                    selected = chosen,
                ) { id -> c.updateArena { if (side == Side.P1) it.copy(p1 = id) else it.copy(p2 = id) } }
                val info = bands[side]
                val (text, ok) = when {
                    info == null -> s.arenaBandMissing to false
                    info.state != LinkState.READY -> s.arenaBandMissing to false
                    info.settings?.supportsArena == false -> s.arenaBandOld to false
                    else -> "${s.arenaBandReady} · ${info.name}" to true
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                    Icon(
                        if (ok) Icons.Filled.Bluetooth else Icons.Filled.BluetoothDisabled, null,
                        tint = if (ok) TsmColors.Ok else TsmColors.Orange, modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text, color = if (ok) TsmColors.TextMain else TsmColors.Orange, fontSize = 14.sp)
                }
            }
            Text(s.arenaHowTo, color = TsmColors.TextDim, fontSize = 13.sp)
        }

        // --- Partita
        SectionCard(s.arenaMatch, Icons.Filled.SportsTennis) {
            // Partita o lanciapalle (solo contro il telefono).
            val drill = !a.twoPlayers && a.mode == 1
            if (!a.twoPlayers) Segmented(
                listOf(SegOption(s.arenaModeMatch, Icons.Filled.SportsTennis), SegOption(s.arenaModeDrill, Icons.Filled.SportsBaseball)),
                if (drill) 1 else 0,
                { i -> c.updateArena { it.copy(mode = i) } },
            )
            if (drill) {
                Text(s.arenaDrillHint, color = TsmColors.TextDim, fontSize = 13.sp)
                Text(s.arenaDrillKind, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Segmented(s.arenaDrillKinds.map { SegOption(it) }, a.drillKind.coerceIn(0, 3), { i -> c.updateArena { it.copy(drillKind = i) } })
                Text(s.arenaDrillBalls, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Segmented(
                    Arena.DRILL_BALLS.map { SegOption(it.toString()) },
                    Arena.DRILL_BALLS.indexOf(a.drillBalls).coerceAtLeast(0),
                    { i -> c.updateArena { it.copy(drillBalls = Arena.DRILL_BALLS[i]) } },
                )
                Text(s.arenaDrillPace, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Segmented(s.arenaDrillPaces.map { SegOption(it) }, a.drillPace.coerceIn(0, 2), { i -> c.updateArena { it.copy(drillPace = i) } })
                Text(s.arenaDrillTarget, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Segmented(s.arenaDrillTargets.map { SegOption(it) }, a.drillTarget.coerceIn(0, 3), { i -> c.updateArena { it.copy(drillTarget = i) } })
                Text(s.arenaDrillTargetHint, color = TsmColors.TextDim, fontSize = 13.sp)
            } else {
            if (!a.twoPlayers) {
                Text(s.arenaLevel, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
                Segmented(
                    listOf(SegOption(s.arenaEasy), SegOption(s.arenaNormal), SegOption(s.arenaHard)),
                    (a.level - 1).coerceIn(0, 2),
                    { i -> c.updateArena { it.copy(level = i + 1) } },
                )
            }
            Text(s.arenaGames, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
            Segmented(
                Arena.GAME_CHOICES.map { SegOption(it.toString()) },
                Arena.GAME_CHOICES.indexOf(a.games).coerceAtLeast(0),
                { i -> c.updateArena { it.copy(games = Arena.GAME_CHOICES[i]) } },
            )
            }
            SwitchRow(Icons.Filled.Verified, s.arenaStrict, s.arenaStrictHint, a.strict) { v -> c.updateArena { it.copy(strict = v) } }
            SwitchRow(Icons.Filled.RecordVoiceOver, s.arenaVoice, null, a.voice) { v -> c.updateArena { it.copy(voice = v) } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Timer, null, tint = TsmColors.TextDim)
                Spacer(Modifier.width(12.dp))
                Text(s.arenaTvLag, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
            }
            Segmented(
                listOf(SegOption(s.arenaLagLow), SegOption(s.arenaLagMedium), SegOption(s.arenaLagHigh)),
                a.tvLag.coerceIn(0, 2),
                { i -> c.updateArena { it.copy(tvLag = i) } },
            )
            Text(s.arenaTvLagHint, color = TsmColors.TextDim, fontSize = 13.sp)
        }

        // --- Effetto e direzione col polso (firmware 2.6)
        SectionCard(s.arenaWrist, Icons.Filled.Explore) {
            SwitchRow(Icons.Filled.SportsTennis, s.arenaSpin, s.arenaSpinHint, a.spin) { v -> c.updateArena { it.copy(spin = v) } }
            SwitchRow(Icons.Filled.Explore, s.arenaWristAim, s.arenaWristAimHint, a.wristAim) { v -> c.updateArena { it.copy(wristAim = v) } }
            if (a.wristAim) {
                val sides = if (a.twoPlayers) Side.entries else listOf(Side.P1)
                for (side in sides) {
                    val aim = a.aims[c.arenaAimKey(side)]
                    val fore = aim?.ready(true) == true
                    val back = aim?.ready(false) == true
                    val weak = aim != null && listOf(true, false).any { f -> (Arena.separation(aim, f) ?: 9.0) < 1.0 }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(c.arenaName(side), color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
                            val partial = !fore && !back && aim != null && aim.examples.values.any { it.isNotEmpty() }
                            Text(
                                if (fore || back) s.arenaAimDone(fore, back) else if (partial) s.arenaAimPartial else s.arenaAimNone,
                                color = if (fore || back) TsmColors.Ok else if (partial) TsmColors.Orange else TsmColors.TextDim, fontSize = 13.sp,
                            )
                            if (weak) Text(s.arenaAimWeak, color = TsmColors.Orange, fontSize = 13.sp)
                        }
                        if (fore || back) androidx.compose.material3.TextButton(onClick = { c.arenaCalibForget(side) }) { Text(s.arenaAimForget) }
                        GhostButton(s.arenaAimCalibrate, Icons.Filled.Tune, { c.arenaCalibStart(side) })
                    }
                }
            }
            val old = (if (a.twoPlayers) Side.entries else listOf(Side.P1)).any { bands[it]?.settings?.let { st -> st.supportsArena && !st.supportsArenaWrist } == true }
            if (old) Text(s.arenaWristOld, color = TsmColors.Orange, fontSize = 13.sp)
        }

        // --- Spostamenti con la fotocamera (Giocatore 1 contro il telefono)
        SectionCard(s.arenaMove, Icons.Filled.DirectionsRun) {
            Segmented(
                listOf(SegOption(s.arenaMoveAuto), SegOption(s.arenaMoveAided), SegOption(s.arenaMoveOwn)),
                a.move.coerceIn(0, 2),
                { i -> c.updateArena { it.copy(move = i) } },
            )
            Text(s.arenaMoveHint, color = TsmColors.TextDim, fontSize = 13.sp)
            if (a.move > 0) {
                if (a.twoPlayers) Text(s.arenaMoveTwo, color = TsmColors.Orange, fontSize = 14.sp)
                else ArenaCamera(c, a.moveFlip, a.moveBack)
            }
        }

        // --- Grafica sulla TV
        SectionCard(s.arenaGraphics, Icons.Filled.ViewInAr) {
            Segmented(
                listOf(SegOption(s.arenaGfx2d), SegOption(s.arenaGfxLow), SegOption(s.arenaGfxReal)),
                a.graphics.coerceIn(0, 2),
                { i -> c.updateArena { it.copy(graphics = i) } },
            )
            Text(s.arenaGfxHint, color = TsmColors.TextDim, fontSize = 13.sp)
        }
    }
}

/** Chi gioca con un braccialetto: tu (o Giocatore 2) oppure uno degli allievi. */
@Composable
private fun PlayerPick(label: String, options: List<Pair<String?, String>>, selected: String?, onPick: (String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clickable { open = true }.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Person, null, tint = TsmColors.Ball)
            Spacer(Modifier.width(12.dp))
            Text("$label ▾", color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
        }
        DropdownMenu(open, { open = false }) {
            for ((id, name) in options) {
                DropdownMenuItem(
                    text = { Text(name, fontWeight = if (id == selected) FontWeight.Bold else FontWeight.Normal) },
                    onClick = {
                        open = false
                        onPick(id)
                    },
                )
            }
        }
    }
}

/**
 * Taratura dei colpi a tutto schermo: spiegazione, i quattro gesti (con la freccia sul campo, i colpi presi che
 * suonano e vibrano, «Rifai l'ultimo»), il risultato con la qualità di dritto e rovescio. I colpi arrivano dal
 * braccialetto ([MatchController.arenaCalib]).
 */
@Composable
private fun ArenaCalibScreen(c: MatchController, cal: MatchController.ArenaCalib) {
    val s = LocalStrings.current
    val view = LocalView.current
    val beeper = remember { runCatching { android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 90) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { beeper?.release() } }
    val taken = if (cal.phase == MatchController.CalibPhase.INTRO) -1 else cal.group * Arena.AIM_SHOTS + cal.shots
    var seen by remember { mutableStateOf(taken) }
    LaunchedEffect(taken) {
        if (taken > seen) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM)
            beeper?.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 150)
        }
        seen = taken
    }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { c.arenaCalibStop() },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        androidx.compose.material3.Surface(Modifier.fillMaxWidth().fillMaxHeight(), color = TsmColors.Background) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Tune, null, tint = TsmColors.Ball, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.arenaCalTitle, color = TsmColors.TextMain, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text(c.arenaName(cal.side), color = TsmColors.Ball, fontWeight = FontWeight.Bold)
                    }
                }
                when (cal.phase) {
                    MatchController.CalibPhase.INTRO -> {
                        Text(s.arenaCalIntro, color = TsmColors.TextMain, fontSize = 16.sp)
                        s.arenaCalTips.forEachIndexed { i, tip ->
                            Row {
                                Text("${i + 1}", color = TsmColors.Ball, fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.width(28.dp))
                                Text(tip, color = TsmColors.TextMain, fontSize = 15.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            for (g in 0..Arena.AIM_BACK_LINE) AimCourt(g, Modifier.weight(1f).height(96.dp))
                        }
                        com.tennis.scoremanager.ui.BigButton(s.arenaCalStart, Icons.Filled.PlayArrow, { c.arenaCalibBegin() }, Modifier.fillMaxWidth())
                        if (cal.required) GhostButton(s.arenaCalSkip, Icons.Filled.SportsTennis, {
                            c.arenaCalibStop()
                            c.updateArena { it.copy(wristAim = false) }
                        }, Modifier.fillMaxWidth())
                        GhostButton(s.arenaCalCancel, Icons.AutoMirrored.Filled.ArrowBack, { c.arenaCalibStop() }, Modifier.fillMaxWidth())
                    }
                    MatchController.CalibPhase.SHOTS -> {
                        Text(s.arenaCalStepOf(cal.group + 1, Arena.AIM_BACK_LINE + 1), color = TsmColors.TextDim, fontWeight = FontWeight.SemiBold)
                        Text(s.arenaAimStep(cal.group), color = TsmColors.Ball, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        AimCourt(cal.group, Modifier.fillMaxWidth().height(200.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text(
                                "●".repeat(cal.shots) + "○".repeat(Arena.AIM_SHOTS - cal.shots),
                                color = TsmColors.Ball, fontSize = 40.sp, letterSpacing = 6.sp,
                            )
                        }
                        Text(
                            s.arenaAimShots(cal.shots + 1, Arena.AIM_SHOTS), color = TsmColors.TextMain, fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        Text(s.arenaCalShotHint, color = TsmColors.TextDim, fontSize = 14.sp)
                        if (cal.noPose) Text(s.arenaWristOld, color = TsmColors.Orange, fontSize = 14.sp)
                        // I gesti già fatti e quelli che mancano
                        for (g in cal.first..cal.last) {
                            val done = g < cal.group
                            Text(
                                (if (done) "✓  " else if (g == cal.group) "▶  " else "·  ") + s.arenaAimStep(g),
                                color = if (done) TsmColors.Ok else if (g == cal.group) TsmColors.Ball else TsmColors.TextDim, fontSize = 15.sp,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GhostButton(s.arenaCalUndo, Icons.Filled.Replay, { c.arenaCalibUndo() }, Modifier.weight(1f),
                                enabled = cal.shots > 0 || cal.group > cal.first)
                            GhostButton(s.arenaCalCancel, Icons.AutoMirrored.Filled.ArrowBack, { c.arenaCalibStop() }, Modifier.weight(1f))
                        }
                    }
                    MatchController.CalibPhase.DONE -> {
                        Text(s.arenaCalDoneTitle, color = TsmColors.Ok, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        val aim by c.arena.collectAsState()
                        val cur = aim.aims[cal.key]
                        for (fore in listOf(true, false)) {
                            val sep = cur?.let { Arena.separation(it, fore) }
                            val q = when {
                                sep == null -> 0
                                sep >= 1.5 -> 2
                                sep >= 1.0 -> 1
                                else -> 0
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.arenaCalStrokes[if (fore) 0 else 1], color = TsmColors.TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        s.arenaCalQuality[q], fontSize = 14.sp,
                                        color = when (q) { 2 -> TsmColors.Ok; 1 -> TsmColors.Ball; else -> TsmColors.Orange },
                                    )
                                }
                                GhostButton(s.arenaCalRedo, Icons.Filled.Replay, { c.arenaCalibRedo(fore) })
                            }
                        }
                        com.tennis.scoremanager.ui.BigButton(s.arenaCalPlay, Icons.Filled.PlayArrow, { c.arenaCalibStop() }, Modifier.fillMaxWidth())
                        GhostButton(s.arenaCalUndo, Icons.Filled.Replay, { c.arenaCalibUndo() }, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

/**
 * Il campo visto dall'alto con la freccia del colpo da fare (per un destro): dal fondo, dritto da destra e rovescio da
 * sinistra, incrociato in diagonale e lungolinea dritto.
 */
@Composable
private fun AimCourt(group: Int, modifier: Modifier) {
    val ball = TsmColors.Ball
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cw = minOf(w, h * 0.5f)
        val left = (w - cw) / 2
        val line = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
        drawRect(androidx.compose.ui.graphics.Color(0xFF2E6FB5), androidx.compose.ui.geometry.Offset(left, 0f), androidx.compose.ui.geometry.Size(cw, h))
        drawRect(line, androidx.compose.ui.geometry.Offset(left, 0f), androidx.compose.ui.geometry.Size(cw, h), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        drawLine(line, androidx.compose.ui.geometry.Offset(left, h / 2), androidx.compose.ui.geometry.Offset(left + cw, h / 2), 3f)
        drawLine(line, androidx.compose.ui.geometry.Offset(left + cw / 2, h * 0.27f), androidx.compose.ui.geometry.Offset(left + cw / 2, h * 0.73f), 2f)
        drawLine(line, androidx.compose.ui.geometry.Offset(left, h * 0.27f), androidx.compose.ui.geometry.Offset(left + cw, h * 0.27f), 2f)
        drawLine(line, androidx.compose.ui.geometry.Offset(left, h * 0.73f), androidx.compose.ui.geometry.Offset(left + cw, h * 0.73f), 2f)
        val fore = group == Arena.AIM_FORE_CROSS || group == Arena.AIM_FORE_LINE
        val cross = group == Arena.AIM_FORE_CROSS || group == Arena.AIM_BACK_CROSS
        val from = androidx.compose.ui.geometry.Offset(left + cw * (if (fore) 0.78f else 0.22f), h * 0.93f)
        val to = androidx.compose.ui.geometry.Offset(
            left + cw * (if (cross) (if (fore) 0.2f else 0.8f) else (if (fore) 0.8f else 0.2f)), h * 0.1f,
        )
        drawCircle(ball, radius = cw * 0.06f, center = from)
        drawLine(ball, from, to, strokeWidth = cw * 0.04f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val ang = kotlin.math.atan2(to.y - from.y, to.x - from.x)
        val head = cw * 0.16f
        for (d in listOf(2.6f, -2.6f)) {
            val a2 = ang + d
            drawLine(
                ball, to, androidx.compose.ui.geometry.Offset(to.x + head * kotlin.math.cos(a2), to.y + head * kotlin.math.sin(a2)),
                strokeWidth = cw * 0.04f, cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}

/**
 * Spostamenti con la fotocamera: il modello del corpo (da scaricare una volta), il permesso, poi la fotocamera accesa
 * finché la schermata è aperta, con dove ti vede e quante immagini al secondo guarda.
 */
@Composable
private fun ArenaCamera(c: MatchController, flip: Boolean, back: Boolean) {
    val s = LocalStrings.current
    val context = LocalContext.current
    if (!com.tennis.scoremanager.video.PoseModel.supported()) {
        Text(s.arenaMoveUnsupported, color = TsmColors.Orange, fontSize = 14.sp)
        return
    }
    var model by remember { mutableStateOf(com.tennis.scoremanager.video.PoseModel.Lightning.installed(context)) }
    var progress by remember { mutableStateOf<Float?>(null) }
    var failed by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    fun granted() = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED
    var camOk by remember { mutableStateOf(granted()) }
    val camLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { camOk = it }
    Text(s.arenaMoveSetup, color = TsmColors.TextMain, fontSize = 14.sp)
    when {
        !model -> {
            Text(s.arenaMoveModel, color = TsmColors.TextDim, fontSize = 13.sp)
            if (failed) Text(s.arenaMoveDlFail, color = TsmColors.Orange, fontSize = 13.sp)
            val pr = progress
            if (pr != null) Text(s.arenaMoveDownloading((pr * 100).toInt()), color = TsmColors.Ball, fontWeight = FontWeight.Bold)
            else GhostButton(s.arenaMoveDownload, Icons.Filled.Download, {
                failed = false
                progress = 0f
                scope.launch {
                    val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.tennis.scoremanager.video.PoseModel.Lightning.download(context) { progress = it }
                    }
                    progress = null
                    model = r == com.tennis.scoremanager.video.PoseModel.Result.Ok
                    failed = !model
                }
            }, Modifier.fillMaxWidth())
        }
        !camOk -> {
            Text(s.arenaMoveNoCamera, color = TsmColors.Orange, fontSize = 14.sp)
            GhostButton(s.arenaMoveAllow, Icons.Filled.CameraAlt, { camLauncher.launch(android.Manifest.permission.CAMERA) }, Modifier.fillMaxWidth())
        }
        else -> {
            // Quale fotocamera: davanti (vedi l'anteprima) o dietro, più larga (lo schermo guarda la TV).
            Text(s.arenaMoveCamera, color = TsmColors.TextMain, fontWeight = FontWeight.SemiBold)
            Segmented(
                listOf(SegOption(s.arenaMoveFront), SegOption(s.arenaMoveBack)),
                if (back) 1 else 0,
                { i -> c.updateArena { it.copy(moveBack = i == 1) } },
            )
            Text(if (back) s.arenaMoveBackHint else s.arenaMoveFrontHint, color = TsmColors.TextDim, fontSize = 13.sp)
            // Fotocamera accesa finché la sezione si vede; la posizione va alla TV da MatchController.
            var tracker by remember { mutableStateOf<com.tennis.scoremanager.arena.ArenaTracker?>(null) }
            DisposableEffect(back) {
                val t = com.tennis.scoremanager.arena.ArenaTracker(context.applicationContext, back) { c.arenaPos(it) }
                t.flip = flip
                tracker = t.takeIf { it.start() }
                onDispose {
                    t.close()
                    c.arenaCam.value = null
                    c.tvServer.arenaCamJpeg = null
                }
            }
            LaunchedEffect(flip) { tracker?.flip = flip }
            // Anteprima: l'ultima immagine guardata e i punti del corpo.
            var frame by remember { mutableStateOf<Pair<android.graphics.Bitmap, Array<FloatArray>>?>(null) }
            DisposableEffect(tracker) {
                tracker?.onPreview = { b, k ->
                    frame = b to k
                    c.arenaCamFrame(b, k)  // anche alla TV, nel riquadro in basso
                }
                onDispose { tracker?.onPreview = null }
            }
            val pos by c.arenaCam.collectAsState()
            val p = pos
            frame?.let { (bmp, kp) -> CameraPreview(bmp, kp, p?.seen == true, tracker?.mirrored != false) }
            Text(
                when {
                    p == null -> "…"
                    p.seen -> s.arenaMoveSeen(p.fps.toInt())
                    else -> s.arenaMoveNotSeen + " · ${p.fps.toInt()} fps"
                },
                color = if (p?.seen == true) TsmColors.Ok else TsmColors.Orange, fontWeight = FontWeight.Bold,
            )
            if (p != null && p.seen && p.fps in 0.1..7.0) Text(s.arenaMoveSlow, color = TsmColors.Orange, fontSize = 13.sp)
            // Dove ti vede: da un bordo all'altro dell'inquadratura (le righe laterali del campo).
            val ball = TsmColors.Ball
            val dim = TsmColors.Outline
            androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                val y = size.height / 2
                drawLine(dim, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 4f)
                drawLine(dim, androidx.compose.ui.geometry.Offset(size.width / 2, 4f), androidx.compose.ui.geometry.Offset(size.width / 2, size.height - 4f), 3f)
                if (p != null && p.seen) {
                    val x = (size.width / 2 + (p.x / 0.5).coerceIn(-1.0, 1.0) * size.width / 2).toFloat()
                    drawCircle(ball, radius = size.height / 2.4f, center = androidx.compose.ui.geometry.Offset(x, y))
                }
            }
            SwitchRow(Icons.Filled.SwapHoriz, s.arenaMoveFlip, s.arenaMoveFlipHint, flip) { v -> c.updateArena { it.copy(moveFlip = v) } }
        }
    }
}

/**
 * L'immagine della fotocamera (a specchio, come uno specchio davanti a te) con lo scheletro sopra: verde se il busto si
 * vede e la posizione vale, arancione se no. Grande, per leggerla anche da un paio di metri.
 */
@Composable
private fun CameraPreview(bmp: android.graphics.Bitmap, kp: Array<FloatArray>, seen: Boolean, mirror: Boolean) {
    val img = remember(bmp) { bmp.asImageBitmap() }
    val color = if (seen) TsmColors.Ok else TsmColors.Orange
    Box(
        Modifier.fillMaxWidth().aspectRatio(bmp.width.toFloat() / bmp.height)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .graphicsLayer { scaleX = if (mirror) -1f else 1f },
    ) {
        androidx.compose.foundation.Image(img, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val k = size.width / bmp.width
            fun ok(i: Int) = kp[i][2] >= com.tennis.scoremanager.data.ServePose.MIN_SCORE
            fun at(i: Int) = androidx.compose.ui.geometry.Offset(kp[i][0] * k, kp[i][1] * k)
            for ((a, b) in com.tennis.scoremanager.arena.ArenaTracker.BONES) {
                if (ok(a) && ok(b)) drawLine(color, at(a), at(b), strokeWidth = 6f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
            for (i in kp.indices) if (ok(i)) drawCircle(color, radius = 7f, center = at(i))
        }
    }
}
