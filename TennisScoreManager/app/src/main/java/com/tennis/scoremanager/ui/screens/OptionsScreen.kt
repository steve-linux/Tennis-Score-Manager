// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui.screens

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ble.BandInfo
import com.tennis.scoremanager.ble.BleManager
import com.tennis.scoremanager.ble.FoundBand
import com.tennis.scoremanager.ble.LinkState
import com.tennis.scoremanager.data.LocationHelper
import com.tennis.scoremanager.data.MatchOptions
import com.tennis.scoremanager.data.Names
import com.tennis.scoremanager.data.PlayMode
import com.tennis.scoremanager.data.Sport
import com.tennis.scoremanager.model.Lang
import com.tennis.scoremanager.model.MatchFormat
import com.tennis.scoremanager.model.Side
import com.tennis.scoremanager.remote.RemoteInfo
import com.tennis.scoremanager.ui.BandSettingsPanel
import com.tennis.scoremanager.ui.HeartSection
import com.tennis.scoremanager.ui.RelaySection
import com.tennis.scoremanager.ui.BigButton
import com.tennis.scoremanager.ui.GhostButton
import com.tennis.scoremanager.ui.LocalStrings
import com.tennis.scoremanager.ui.Picker
import com.tennis.scoremanager.ui.RequirementRow
import com.tennis.scoremanager.ui.ScreenScaffold
import com.tennis.scoremanager.ui.SectionCard
import com.tennis.scoremanager.ui.SegOption
import com.tennis.scoremanager.ui.Segmented
import com.tennis.scoremanager.ui.Strings
import com.tennis.scoremanager.ui.SwitchRow
import com.tennis.scoremanager.ui.TsmColors
import com.tennis.scoremanager.ui.TvSection
import com.tennis.scoremanager.voice.Phrases
import com.tennis.scoremanager.voice.TtsStatus
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Pagina 2: modalità, braccialetti, lingua, voce, formato e sorteggio. */
/** Pagina 2 della partita, oppure (da Altro) i dispositivi o lingua e voce: stessi riquadri, permessi compresi. */
enum class OptionsPage { MATCH, DEVICES, VOICE }

@Composable
fun OptionsScreen(c: MatchController, page: OptionsPage = OptionsPage.MATCH) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val o by c.options.collectAsState()
    val su by c.setup.collectAsState()
    val env by c.envTick.collectAsState()
    val btOn by c.ble.adapterOn.collectAsState()
    // Bluetooth e posizione si seguono in tempo reale (anche se li si spegne dalla tendina senza lasciare l'app).
    val locOn by c.ble.locationOn.collectAsState()
    var permTick by remember { mutableIntStateOf(0) }
    val names = remember(su, s) { Names(su, s) }

    val blePerms = remember(env, permTick) { c.ble.hasPermissions() }
    val locPerm = remember(env, permTick) { LocationHelper.hasPermission(context) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permTick++
        c.ble.reconnectAll()
        c.heart.reconnectAll()
    }
    val btLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { permTick++ }

    fun requestBandPermissions() {
        val extra = if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.POST_NOTIFICATIONS) else emptyArray()
        permLauncher.launch(BleManager.requiredPermissions() + extra)
    }

    fun requestLocation() = permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))

    // Col tabellone TV il servizio in primo piano parte anche senza braccialetti: su Android 13+ senza questo
    // permesso la sua notifica non compare e non si torna all'app toccandola.
    val tvOn = c.tv.collectAsState().value.enabled
    LaunchedEffect(tvOn) {
        if (tvOn && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
        }
    }
    fun openLocationSettings() = runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
    fun enableBluetooth() {
        if (!blePerms) requestBandPermissions() else runCatching { btLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
    }

    var locationDialog by remember { mutableStateOf(false) }
    var bandsRequired by remember { mutableStateOf(false) }
    var missingBands by remember { mutableStateOf<List<String>?>(null) }
    var missingRemotes by remember { mutableStateOf<List<String>?>(null) }
    val bandsReadyEnv = blePerms && btOn && locPerm && locOn
    BackHandler { c.back() }

    // La posizione serve solo al luogo nel riepilogo: si chiede una volta, poi decide l'interruttore in Altri dettagli.
    fun askLocation() = c.storage.matchPlace && !(locPerm && locOn) && !c.storage.locationAsked

    fun onNext() {
        if (o.mode == PlayMode.BANDS) {
            if (!bandsReadyEnv) {
                bandsRequired = true
                return
            }
            val bands = c.ble.bands.value
            val missing = Side.entries.filter { bands[it] == null }.map { names.short(it) }
            if (missing.isNotEmpty()) {
                missingBands = missing
                return
            }
        } else {
            if (o.mode == PlayMode.REMOTES) {
                val remotes = c.remotes.assigned.value
                val missing = Side.entries.filter { remotes[it] == null }.map { names.short(it) }
                if (missing.isNotEmpty()) {
                    missingRemotes = missing
                    return
                }
            }
            if (askLocation()) {
                locationDialog = true
                return
            }
        }
        c.go(Screen.TOSS)
    }

    val match = page == OptionsPage.MATCH
    val devices = page == OptionsPage.DEVICES
    if (!match) androidx.activity.compose.BackHandler { c.back() }
    ScreenScaffold(
        title = when (page) { OptionsPage.MATCH -> s.optionsTitle; OptionsPage.DEVICES -> s.moreDevices; OptionsPage.VOICE -> s.moreVoice },
        subtitle = when (page) { OptionsPage.MATCH -> s.step2Hint; OptionsPage.DEVICES -> s.moreDevicesHint; OptionsPage.VOICE -> s.moreVoiceHint },
        icon = when (page) { OptionsPage.MATCH -> Icons.Filled.Tune; OptionsPage.DEVICES -> Icons.Filled.Bluetooth; OptionsPage.VOICE -> Icons.Filled.Language },
        bottomBar = {
            GhostButton(s.back, Icons.AutoMirrored.Filled.ArrowBack, { c.back() }, Modifier.weight(1f))
            if (match) BigButton(s.next, Icons.AutoMirrored.Filled.ArrowForward, { onNext() }, Modifier.weight(1f))
        },
    ) {
        // Dispositivi (da Altro): braccialetti, telecomandi e fasce si collegano qui una volta, valgono per tutte le partite.
        // Una riga per dispositivo con com'è adesso; se ne apre una alla volta. I braccialetti anche passo passo.
        var openPart by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
        fun toggle(k: String) { openPart = if (openPart == k) "" else k }
        var bandWizard by remember { mutableStateOf(false) }
        if (devices) {
            val bandsNow by c.ble.bands.collectAsState()
            val readyBands = Side.entries.count { bandsNow[it]?.state == com.tennis.scoremanager.ble.LinkState.READY }
            BigButton(s.bwTitle, Icons.Filled.Watch, { bandWizard = true }, Modifier.fillMaxWidth())
            com.tennis.scoremanager.ui.ExpandRow(Icons.Filled.Watch, s.modeBands, s.statusBands(readyBands), openPart == "bands", ok = if (bandsNow.isEmpty()) null else readyBands == bandsNow.size) { toggle("bands") }
            if (openPart == "bands") SectionCard(s.modeBands, Icons.Filled.Watch) {
                Text(s.requirements, style = MaterialTheme.typography.titleMedium, color = TsmColors.TextMain)
                RequirementRow(Icons.Filled.Bluetooth, s.bluetooth, btOn, s.enable) { enableBluetooth() }
                RequirementRow(Icons.Filled.LocationOn, s.location, blePerms && locPerm, s.allow) { requestBandPermissions() }
                RequirementRow(Icons.Filled.MyLocation, s.locationServices, locOn, s.enable) { openLocationSettings() }
                BandsSection(c, names, enabled = bandsReadyEnv, devicesPage = true)
            }
            val remotesNow by c.remotes.assigned.collectAsState()
            com.tennis.scoremanager.ui.ExpandRow(Icons.Filled.SettingsRemote, s.modeRemotes, s.dvRemotes(remotesNow.size), openPart == "remotes", ok = if (remotesNow.isEmpty()) null else true) { toggle("remotes") }
            if (openPart == "remotes") SectionCard(s.modeRemotes, Icons.Filled.SettingsRemote) { RemotesSection(c, names) }
            val strapsNow by c.straps.collectAsState()
            com.tennis.scoremanager.ui.ExpandRow(Icons.Filled.MonitorHeart, s.heartSection, s.statusStraps(strapsNow.size), openPart == "heart", ok = if (strapsNow.isEmpty()) null else true) { toggle("heart") }
        }
        if (bandWizard) BandWizard(
            c, names, btOn = btOn, permsOk = blePerms && locPerm, locOn = locOn,
            onBluetooth = { enableBluetooth() }, onPermissions = { requestBandPermissions() }, onLocation = { openLocationSettings() },
        ) { bandWizard = false }
        // Come l'ultima volta: le regole in una riga, e si va dritti al sorteggio (Cambia le riapre tutte).
        val quick by c.quickStart.collectAsState()
        val short = match && quick
        if (short) SectionCard(s.likeLastTitle, Icons.Filled.Replay) {
            Text(likeLastLine(o, su.sport == Sport.PADEL, s), color = TsmColors.TextMain)
            GhostButton(s.likeLastChange, Icons.Filled.Tune, { c.quickStart.value = false }, Modifier.fillMaxWidth())
        }
        // Modalità (come l'ultima volta si vede solo coi braccialetti o i telecomandi: vanno collegati)
        if (match && (!short || o.mode != PlayMode.REFEREE)) SectionCard(s.modeSection, com.tennis.scoremanager.ui.TsmIcons.Umpire) {
            // Una modalità per riga: tre nomi affiancati non ci stanno in tutte le lingue. Senza braccialetti e
            // telecomandi (Altro › Cosa usi) si segna solo da arbitro: niente scelta.
            if (c.features.uses(com.tennis.scoremanager.PlayerFeature.BANDS) || o.mode != PlayMode.REFEREE) Segmented(
                listOf(
                    SegOption(s.modeReferee, Icons.Filled.Gavel),
                    SegOption(s.modeBands, Icons.Filled.Watch),
                    SegOption(s.modeRemotes, Icons.Filled.SettingsRemote),
                ),
                selected = o.mode.ordinal,
                onSelect = { i -> c.updateOptions { it.copy(mode = PlayMode.entries[i]) } },
                columns = 1,
            )
            if (c.features.uses(com.tennis.scoremanager.PlayerFeature.BANDS) || o.mode != PlayMode.REFEREE) Text(
                when (o.mode) {
                    PlayMode.REFEREE -> s.modeRefereeHint
                    PlayMode.BANDS -> s.modeBandsHint
                    PlayMode.REMOTES -> s.modeRemotesHint
                },
                color = TsmColors.TextDim,
            )
            SwitchRow(Icons.Filled.BarChart, s.detailedStats, s.detailedStatsHint, o.detailedStats) { v ->
                c.updateOptions { it.copy(detailedStats = v) }
            }
            if (o.mode == PlayMode.BANDS) {
                Text(s.requirements, style = MaterialTheme.typography.titleMedium, color = TsmColors.TextMain)
                RequirementRow(Icons.Filled.Bluetooth, s.bluetooth, btOn, s.enable) { enableBluetooth() }
                RequirementRow(Icons.Filled.LocationOn, s.location, blePerms && locPerm, s.allow) { requestBandPermissions() }
                RequirementRow(Icons.Filled.MyLocation, s.locationServices, locOn, s.enable) { openLocationSettings() }
                BandsSection(c, names, enabled = bandsReadyEnv)
            }
            if (o.mode == PlayMode.REMOTES) RemotesSection(c, names)
        }

        // Fasce cardio: in tutte le modalità. Fino ad Android 11 la ricerca vuole anche la posizione.
        if ((devices && openPart == "heart") || (match && c.features.uses(com.tennis.scoremanager.PlayerFeature.HEART))) HeartSection(
            c, names, btOn = btOn,
            permsOk = blePerms && (Build.VERSION.SDK_INT >= 31 || locPerm && locOn),
            onEnableBluetooth = { enableBluetooth() },
            onRequestPermissions = { if (blePerms && !locOn) openLocationSettings() else requestBandPermissions() },
        )

        // Secondo telefono a fondo campo: ponte per fasce e braccialetti, e tabellone.
        if (devices) {
            val relayNow by c.relay.ui.collectAsState()
            com.tennis.scoremanager.ui.ExpandRow(Icons.Filled.PhonelinkRing, s.relayTitle, if (relayNow.cameras > 0) s.statusCamera else null, openPart == "relay", ok = if (relayNow.cameras > 0) true else null) { toggle("relay") }
            if (openPart == "relay") RelaySection(c, names)
        }

        // Audio e voce (la lingua si sceglie in Impostazioni)
        if (page == OptionsPage.VOICE) VoiceSection(c, o)

        // Tabellone su TV
        if (devices) {
            val tvNow by c.tv.collectAsState()
            com.tennis.scoremanager.ui.ExpandRow(Icons.Filled.Tv, s.tvSection, if (tvNow.enabled) s.dvOn else s.dvOff, openPart == "tv", ok = if (tvNow.enabled) true else null) { toggle("tv") }
            if (openPart == "tv") TvSection(c)
        }

        // Formato
        if (match && !short) SectionCard(s.formatSection, Icons.Filled.EmojiEvents) {
            // Il pro set ha 8 o 10 game, gli altri set 6 o 4: cambiando formato si torna a un valore valido.
            fun pick(f: MatchFormat) = c.updateOptions {
                val pro = f == MatchFormat.PRO_SET
                val games = when {
                    pro && it.gamesPerSet !in listOf(8, 10) -> 8
                    !pro && it.gamesPerSet !in listOf(4, 6) -> 6
                    else -> it.gamesPerSet
                }
                it.copy(format = f, gamesPerSet = games)
            }
            FormatOption(s.formatBestOfThree, s.formatBestOfThreeHint, o.format == MatchFormat.BEST_OF_THREE) { pick(MatchFormat.BEST_OF_THREE) }
            FormatOption(s.formatBestOfFive, s.formatBestOfFiveHint, o.format == MatchFormat.BEST_OF_FIVE) { pick(MatchFormat.BEST_OF_FIVE) }
            FormatOption(s.formatMatchTiebreak, s.formatMatchTiebreakHint, o.format == MatchFormat.TWO_SETS_MATCH_TIEBREAK) {
                pick(MatchFormat.TWO_SETS_MATCH_TIEBREAK)
            }
            FormatOption(s.formatProSet, s.formatProSetHint, o.format == MatchFormat.PRO_SET) { pick(MatchFormat.PRO_SET) }
            FormatOption(s.formatMatchTiebreakOnly, s.formatMatchTiebreakOnlyHint, o.format == MatchFormat.MATCH_TIEBREAK_ONLY) {
                pick(MatchFormat.MATCH_TIEBREAK_ONLY)
            }
            // Solo super tie-break: niente game, quindi niente game per set, tie-break dei set né vantaggi.
            val onlyTiebreak = o.format == MatchFormat.MATCH_TIEBREAK_ONLY
            val padel = su.sport == Sport.PADEL
            // Le altre regole, chiuse in una riga finché non servono (si aprono da sole se non sono quelle di sempre).
            var moreRules by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
            val line = otherRulesLine(o, padel, s)
            if (!moreRules && line.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.otherRules, color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
                        Text(line, color = TsmColors.TextDim, fontSize = 13.sp)
                    }
                    TextButton(onClick = { moreRules = true }) { Text(s.setupChange, color = TsmColors.Ball) }
                }
            }
            if (moreRules && !onlyTiebreak) {
                Text(s.gamesPerSetTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
                val choices = if (o.format == MatchFormat.PRO_SET) listOf(8, 10) else listOf(6, 4)
                Segmented(
                    choices.map { SegOption(if (it == 4) s.gamesShort else s.gamesN(it)) },
                    selected = choices.indexOf(o.gamesPerSet).coerceAtLeast(0),
                    onSelect = { i -> c.updateOptions { it.copy(gamesPerSet = choices[i]) } },
                )
                if (o.gamesPerSet == 4) Text(s.gamesShortHint, color = TsmColors.TextDim, fontSize = 13.sp)
                SwitchRow(Icons.Filled.SportsScore, s.setTiebreak, s.setTiebreakHint(o.gamesPerSet), o.setTiebreak) { v ->
                    c.updateOptions { it.copy(setTiebreak = v) }
                }
            }
            if (moreRules && !onlyTiebreak) SwitchRow(Icons.Filled.Timer, if (padel) s.goldenPoint else s.noAd, if (padel) s.goldenPointHint else s.noAdHint, o.noAd) { v ->
                c.updateOptions { it.copy(noAd = v, starPoint = if (v) false else it.starPoint) }
            }
            // Golden point e star point si escludono: accenderne uno spegne l'altro; spenti tutti e due = vantaggi.
            if (moreRules && padel && !onlyTiebreak) {
                SwitchRow(Icons.Filled.Star, s.starPoint, s.starPointHint, o.starPoint && !o.noAd) { v ->
                    c.updateOptions { it.copy(starPoint = v, noAd = if (v) false else it.noAd) }
                }
            }
            // Cambio palle dei tornei: niente, 7/9, 9/11, 11/13; con l'animazione facoltativa.
            if (moreRules && !padel) {
                Text(s.newBalls, color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
                Text(s.newBallsHint, color = TsmColors.TextDim, fontSize = 13.sp)
                val choices = listOf(0 to 0) + com.tennis.scoremanager.model.NewBalls.choices
                Segmented(
                    choices.map { (a, b) -> SegOption(if (a == 0) s.newBallsOff else "$a / $b") },
                    choices.indexOf(o.newBallsFirst to o.newBallsEvery).coerceAtLeast(0),
                    { i -> c.updateOptions { it.copy(newBallsFirst = choices[i].first, newBallsEvery = choices[i].second) } },
                )
                if (o.newBallsFirst > 0) {
                    SwitchRow(Icons.Filled.SportsTennis, s.newBallsAnim, s.newBallsAnimHint, o.newBallsAnimation) { v -> c.updateOptions { it.copy(newBallsAnimation = v) } }
                    if (o.newBallsAnimation) GhostButton(s.newBallsPreview, Icons.Filled.PlayArrow, { c.playBallsAnimation() }, Modifier.fillMaxWidth())
                }
            }
        }

    }

    if (locationDialog) {
        AlertDialog(
            onDismissRequest = { locationDialog = false },
            icon = { Icon(Icons.Filled.LocationOn, null, tint = TsmColors.Orange) },
            title = { Text(s.locationDialogTitle) },
            text = { Text(s.locationDialogText) },
            confirmButton = {
                Button(onClick = {
                    locationDialog = false
                    c.storage.locationAsked = true
                    if (!locPerm) requestLocation() else openLocationSettings()
                }) { Text(s.enable) }
            },
            dismissButton = {
                TextButton(onClick = {
                    locationDialog = false
                    c.storage.locationAsked = true
                    // Senza posizione: niente luogo nel riepilogo (si riaccende in Nuova partita › Altri dettagli).
                    c.setMatchPlace(false)
                    c.go(Screen.TOSS)
                }) { Text(s.continueWithout) }
            },
        )
    }
    if (bandsRequired) {
        AlertDialog(
            onDismissRequest = { bandsRequired = false },
            icon = { Icon(Icons.Filled.Bluetooth, null, tint = TsmColors.Orange) },
            title = { Text(s.bandsRequiredTitle) },
            text = { Text(s.bandsRequiredText) },
            confirmButton = {
                Button(onClick = {
                    bandsRequired = false
                    when {
                        !(blePerms && locPerm) -> requestBandPermissions()
                        !btOn -> enableBluetooth()
                        !locOn -> openLocationSettings()
                    }
                }) { Text(s.enable) }
            },
            dismissButton = { TextButton(onClick = { bandsRequired = false }) { Text(s.cancel) } },
        )
    }
    missingRemotes?.let { list ->
        AlertDialog(
            onDismissRequest = { missingRemotes = null },
            icon = { Icon(Icons.Filled.SettingsRemote, null, tint = TsmColors.Orange) },
            title = { Text(s.remotesMissingTitle) },
            text = { Text(s.remotesMissingText(list)) },
            confirmButton = {
                Button(onClick = {
                    missingRemotes = null
                    if (askLocation()) locationDialog = true else c.go(Screen.TOSS)
                }) { Text(s.continueAnyway) }
            },
            dismissButton = { TextButton(onClick = { missingRemotes = null }) { Text(s.cancel) } },
        )
    }
    missingBands?.let { list ->
        AlertDialog(
            onDismissRequest = { missingBands = null },
            icon = { Icon(Icons.Filled.Watch, null, tint = TsmColors.Orange) },
            title = { Text(s.bandsMissingTitle) },
            text = { Text(s.bandsMissingText(list)) },
            confirmButton = {
                Button(onClick = {
                    missingBands = null
                    c.go(Screen.TOSS)
                }) { Text(s.continueAnyway) }
            },
            dismissButton = { TextButton(onClick = { missingBands = null }) { Text(s.cancel) } },
        )
    }
}

@Composable
private fun BandsSection(c: MatchController, names: Names, enabled: Boolean, devicesPage: Boolean = false) {
    val s = LocalStrings.current
    val o by c.options.collectAsState()
    val found by c.ble.found.collectAsState()
    val scanning by c.ble.scanning.collectAsState()
    val bands by c.ble.bands.collectAsState()
    val batteries by c.bandBattery.collectAsState()

    // Ricerca automatica e continua finché questa pagina è aperta e l'app è in primo piano.
    LifecycleResumeEffect(enabled) {
        c.setBandScan(enabled, devicesPage)
        onPauseOrDispose { c.setBandScan(false, devicesPage) }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        if (scanning) {
            CircularProgressIndicator(Modifier.size(22.dp), color = TsmColors.Ball, strokeWidth = 3.dp)
            Spacer(Modifier.width(10.dp))
        } else {
            Icon(Icons.AutoMirrored.Filled.BluetoothSearching, null, tint = TsmColors.TextDim)
            Spacer(Modifier.width(10.dp))
        }
        Text(if (scanning) s.autoSearch else s.autoSearchOff, color = if (scanning) TsmColors.TextMain else TsmColors.Orange, fontSize = 13.sp)
    }
    for (side in Side.entries) {
        BandPicker(c, side, names.short(side), bands[side], found, bands, batteries[side])
    }
    if (bands.size == 2) {
        GhostButton(s.swapBands, Icons.Filled.SwapHoriz, { c.swapBands() }, Modifier.fillMaxWidth())
    }
    SwitchRow(Icons.Filled.PowerSettingsNew, s.bandsOffAtEnd, s.bandsOffAtEndHint, o.bandsOffAtEnd) { v ->
        c.updateOptions { it.copy(bandsOffAtEnd = v) }
    }
}

/**
 * Telecomandini Bluetooth: si accoppiano dalle impostazioni di Android, poi "Associa" e un tasto del telecomando.
 * Ogni clic di un telecomando associato si vede qui ("Tasto ricevuto"): così si prova prima di giocare.
 */
@Composable
private fun RemotesSection(c: MatchController, names: Names) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val assigned by c.remotes.assigned.collectAsState()
    val connected by c.remotes.connected.collectAsState()
    val capture by c.remotes.capture.collectAsState()
    val lastPress by c.remotes.lastPress.collectAsState()
    // Un'associazione lasciata a metà non deve prendersi il primo tasto premuto più tardi.
    DisposableEffect(Unit) { onDispose { c.remotes.cancelCapture() } }

    Text(s.remotesHowTo, color = TsmColors.TextMain, fontSize = 14.sp)
    GhostButton(
        s.bluetoothSettings, Icons.Filled.Bluetooth,
        { runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } },
        Modifier.fillMaxWidth(),
    )
    for (side in Side.entries) {
        val current = assigned[side]
        RemotePicker(
            c, side, names.short(side), current,
            online = current != null && current.descriptor in connected,
            capturing = capture == side,
            pressedAt = lastPress?.takeIf { it.first == side }?.second,
        )
    }
    if (assigned.size == 2) {
        GhostButton(s.swapBands, Icons.Filled.SwapHoriz, { c.remotes.swap() }, Modifier.fillMaxWidth())
    }
    Text(s.remotesScreenOn, color = TsmColors.TextDim, fontSize = 13.sp)
}

@Composable
private fun RemotePicker(
    c: MatchController,
    side: Side,
    playerName: String,
    current: RemoteInfo?,
    online: Boolean,
    capturing: Boolean,
    pressedAt: Long?,
) {
    val s = LocalStrings.current
    val accent = TsmColors.player(side)
    // "Tasto ricevuto" per 2 secondi dopo ogni clic (non per un clic di prima, ritrovato tornando sulla pagina).
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(pressedAt) {
        val left = pressedAt?.let { 2_000 - (SystemClock.uptimeMillis() - it) } ?: 0L
        if (left <= 0) return@LaunchedEffect
        pressed = true
        delay(left)
        pressed = false
    }
    Column(Modifier.fillMaxWidth()) {
        Text(s.remoteFor(playerName), color = accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .border(1.dp, if (capturing) accent else TsmColors.Outline, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val (icon, tint) = when {
                capturing -> Icons.Filled.TouchApp to accent
                current == null -> Icons.Filled.SettingsRemote to TsmColors.TextDim
                online -> Icons.Filled.BluetoothConnected to TsmColors.Ok
                else -> Icons.Filled.BluetoothDisabled to TsmColors.Orange
            }
            Icon(icon, null, tint = tint)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (capturing) s.pressRemoteKey else current?.name ?: s.noRemote,
                    color = TsmColors.TextMain, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (!capturing && current != null) {
                    Text(
                        when {
                            pressed -> s.remotePressed
                            online -> s.remoteConnected
                            else -> s.remoteNotConnected
                        },
                        color = if (pressed) TsmColors.Ok else TsmColors.TextDim, fontSize = 12.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (capturing) {
                SmallAction(s.cancel, Icons.Filled.Close, Modifier.weight(1f)) { c.remotes.cancelCapture() }
            } else {
                SmallAction(s.assignRemote, Icons.Filled.TouchApp, Modifier.weight(1f)) { c.remotes.startCapture(side) }
            }
            SmallAction(s.removeRemote, Icons.Filled.DeleteOutline, Modifier.weight(1f), enabled = current != null && !capturing) {
                c.remotes.remove(side)
            }
        }
    }
}

@Composable
private fun BandPicker(
    c: MatchController,
    side: Side,
    playerName: String,
    current: BandInfo?,
    found: List<FoundBand>,
    all: Map<Side, BandInfo>,
    battery: com.tennis.scoremanager.BandBattery?,
) {
    val s = LocalStrings.current
    val locale = c.options.collectAsState().value.lang.locale
    var open by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    val accent = TsmColors.player(side)
    Column(Modifier.fillMaxWidth()) {
        Text(s.bandFor(playerName), color = accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Box {
            OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                val (icon, tint) = when (current?.state) {
                    LinkState.READY -> Icons.Filled.BluetoothConnected to TsmColors.Ok
                    LinkState.CONNECTING -> Icons.Filled.Bluetooth to TsmColors.Orange
                    LinkState.POWERED_OFF -> Icons.Filled.PowerSettingsNew to TsmColors.Danger
                    else -> Icons.Filled.BluetoothDisabled to TsmColors.TextDim
                }
                Icon(icon, null, tint = tint)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(current?.name ?: s.noBand, color = TsmColors.TextMain, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (current != null) {
                        val st = when (current.state) {
                            LinkState.READY -> if (current.relayed) s.strapRelayed else s.bandConnected
                            LinkState.CONNECTING -> s.bandConnecting
                            LinkState.POWERED_OFF -> s.bandOff
                            LinkState.IDLE -> s.bandIdle
                        }
                        val volts = current.millivolts?.let { String.format(locale, " (%.2f V)", it / 1000.0) } ?: ""
                        val batteryText = when {
                            current.chargeFull -> " · ${s.bandChargeFull}"
                            current.charging && current.battery != null -> " · ${s.bandCharging(current.battery)}$volts"
                            else -> current.battery?.let { " · ${s.battery} $it%$volts" } ?: ""
                        }
                        Text(
                            st + batteryText +
                                (battery?.leftText()?.let { " · ${s.autonomy(it)}" } ?: ""),
                            color = TsmColors.TextDim, fontSize = 12.sp,
                        )
                    }
                }
                Icon(Icons.Filled.ArrowDropDown, null, tint = TsmColors.TextDim)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                DropdownMenuItem(text = { Text(s.noBand) }, onClick = {
                    open = false
                    c.assignBand(side, null, null)
                })
                val options = (found.map { it.address to "${it.name}  (${it.rssi} dBm)" } +
                    all.values.map { it.address to it.name }).distinctBy { it.first }
                for ((address, label) in options) {
                    val usedBy = all.entries.firstOrNull { it.value.address == address && it.key != side }?.key
                    DropdownMenuItem(
                        text = { Text(label + (usedBy?.let { " → ${s.playerTag(it.ordinal + 1)}" } ?: "")) },
                        leadingIcon = { Icon(Icons.Filled.Watch, null) },
                        onClick = {
                            open = false
                            c.assignBand(side, address, label.substringBefore("  ("))
                        },
                    )
                }
            }
        }
        if (current != null) {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val ready = current.state == LinkState.READY
                SmallAction(s.identify, Icons.Filled.FlashOn, Modifier.weight(1f), enabled = ready) { c.identifyBand(side) }
                SmallAction(
                    s.settingsShort, if (settingsOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, Modifier.weight(1f),
                ) { settingsOpen = !settingsOpen }
            }
            if (settingsOpen) {
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
                ) { BandSettingsPanel(c, side) }
            }
        }
    }
}

/**
 * Collegare i braccialetti passo passo: il telefono pronto (Bluetooth, permesso, posizione), il braccialetto del
 * giocatore 1, quello del giocatore 2, e il riepilogo. Valgono per tutte le partite, come dalla pagina Dispositivi.
 */
@Composable
private fun BandWizard(
    c: MatchController, names: Names, btOn: Boolean, permsOk: Boolean, locOn: Boolean,
    onBluetooth: () -> Unit, onPermissions: () -> Unit, onLocation: () -> Unit, onDone: () -> Unit,
) {
    val s = LocalStrings.current
    var step by remember { mutableIntStateOf(0) }
    val ready = btOn && permsOk && locOn
    val found by c.ble.found.collectAsState()
    val bands by c.ble.bands.collectAsState()
    val batteries by c.bandBattery.collectAsState()
    val scanning by c.ble.scanning.collectAsState()
    val titles = listOf(s.bwPrep, s.bandFor(names.short(Side.P1)), s.bandFor(names.short(Side.P2)), s.bwReady)
    // La ricerca gira mentre si sceglie un braccialetto.
    val searching = ready && step in 1..2
    LifecycleResumeEffect(searching) {
        c.setBandScan(searching, true)
        onPauseOrDispose { c.setBandScan(false, true) }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDone, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(24.dp)).background(TsmColors.Background).padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(s.bwTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            com.tennis.scoremanager.ui.StepHeader(step, titles)
            when (step) {
                0 -> {
                    Text(s.bwPrepHint, color = TsmColors.TextMain)
                    RequirementRow(Icons.Filled.Bluetooth, s.bluetooth, btOn, s.enable) { onBluetooth() }
                    RequirementRow(Icons.Filled.LocationOn, s.location, permsOk, s.allow) { onPermissions() }
                    RequirementRow(Icons.Filled.MyLocation, s.locationServices, locOn, s.enable) { onLocation() }
                }
                1, 2 -> {
                    val side = if (step == 1) Side.P1 else Side.P2
                    Text(s.bwBandHint(names.short(side)), color = TsmColors.TextMain)
                    if (scanning) Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = com.tennis.scoremanager.ui.LocalArea.current, strokeWidth = 3.dp)
                        Text(s.autoSearch, color = TsmColors.TextDim, fontSize = 13.sp, modifier = Modifier.padding(start = 10.dp))
                    }
                    BandPicker(c, side, names.short(side), bands[side], found, bands, batteries[side])
                }
                else -> {
                    for (side in Side.entries) {
                        val b = bands[side]
                        val ok = b?.state == LinkState.READY
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (ok) Icons.Filled.BluetoothConnected else Icons.Filled.BluetoothDisabled, null, tint = if (ok) TsmColors.Ok else TsmColors.Orange)
                            Text("${names.short(side)}: ${b?.name ?: s.noBand}", color = TsmColors.TextMain, modifier = Modifier.padding(start = 10.dp))
                        }
                    }
                    Text(s.bwDoneHint, color = TsmColors.TextDim, fontSize = 13.sp)
                    if (bands.size == 2) GhostButton(s.swapBands, Icons.Filled.SwapHoriz, { c.swapBands() }, Modifier.fillMaxWidth())
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(s.back, Icons.AutoMirrored.Filled.ArrowBack, { if (step == 0) onDone() else step-- }, Modifier.weight(1f))
                if (step < titles.lastIndex) BigButton(s.next, Icons.AutoMirrored.Filled.ArrowForward, { step++ }, Modifier.weight(1f), enabled = step != 0 || ready)
                else BigButton(s.done, Icons.Filled.Check, onDone, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VoiceSection(c: MatchController, o: MatchOptions) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val generated by c.voiceArea.voiceCount.collectAsState()
    val custom by c.voiceArea.customVoiceCount.collectAsState()
    val progress by c.voiceArea.voiceProgress.collectAsState()
    val tts by c.announcer.status.collectAsState()
    val engines by c.announcer.engines.collectAsState()
    val voices by c.announcer.voices.collectAsState()
    val currentVoice by c.announcer.currentVoice.collectAsState()
    val currentEngine by c.announcer.currentEngineFlow.collectAsState()
    val zipLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { c.voiceArea.importVoiceZip(it) } }
    val total = Phrases.keys.size
    // Durante "Genera file" motore, voce, lingua, prova e audio non si toccano: i file uscirebbero misti o interrotti.
    val generating = progress != null
    var confirmDelete by remember { mutableStateOf(false) }

    SectionCard(s.audioSection, Icons.AutoMirrored.Filled.VolumeUp) {
        SwitchRow(Icons.Filled.RecordVoiceOver, s.voiceCalls, null, o.audio, enabled = !generating) { v -> c.updateOptions { it.copy(audio = v) } }

        // Motore: Samsung, Google, ... (i nomi delle voci cambiano col motore, quindi si riparte da "automatica")
        val engineLabel = engines.firstOrNull { it.pkg == (o.ttsEngine ?: currentEngine) }?.label
        Picker(
            label = s.ttsEngine,
            value = if (o.ttsEngine == null) "${s.engineDefault}${engineLabel?.let { " ($it)" } ?: ""}" else engineLabel ?: o.ttsEngine,
            options = listOf<Pair<String?, String>>(null to s.engineDefault) + engines.map { it.pkg to it.label },
            enabled = !generating,
        ) { pkg -> c.updateOptions { it.copy(ttsEngine = pkg, ttsVoice = null) } }

        // Le voci si chiamano "Voce 1", "Voce 2"... (la stessa voce, sul telefono o da internet, ha lo stesso numero).
        val voiceCodes = remember(voices) { voices.mapNotNull { voiceCode(it.name) }.distinct().sorted() }
        Picker(
            label = s.ttsVoice,
            value = if (o.ttsVoice == null) "${s.voiceAuto}${currentVoice?.let { " · ${voiceLabel(it, voiceCodes, s)}" } ?: ""}"
            else voiceLabel(o.ttsVoice, voiceCodes, s),
            options = listOf<Pair<String?, String>>(null to s.voiceAuto) +
                voices.map { it.name to "${voiceLabel(it.name, voiceCodes, s)} · ${if (it.online) s.voiceNet else s.voiceLocal}" },
            enabled = !generating,
        ) { name -> c.updateOptions { it.copy(ttsVoice = name) } }

        if (tts == TtsStatus.MISSING_LANGUAGE) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.ttsMissing, color = TsmColors.Orange, modifier = Modifier.weight(1f), fontSize = 13.sp)
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)) }
                }) { Text(s.installVoice) }
            }
        }
        // Il motore non parte: installare una voce non serve, si apre la pagina "Sintesi vocale" di Android
        // (o le Impostazioni, se il telefono non ce l'ha).
        if (tts == TtsStatus.ERROR) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.ttsEngineError, color = TsmColors.Orange, modifier = Modifier.weight(1f), fontSize = 13.sp)
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
                        .onFailure { runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
                }) { Text(s.openTtsSettings) }
            }
        }
        // Lo stesso tasto avvia e ferma la prova; uscendo dalla pagina si ferma da sola.
        val playing by c.announcer.playing.collectAsState()
        val testing = playing == MatchController.VOICE_TEST
        DisposableEffect(Unit) { onDispose { c.voiceArea.stopVoiceTest() } }
        SmallAction(
            if (testing) s.stopVoiceTest else s.testVoice,
            if (testing) Icons.Filled.StopCircle else Icons.Filled.PlayCircle,
            Modifier.fillMaxWidth(),
            enabled = !generating,
        ) { if (testing) c.voiceArea.stopVoiceTest() else c.voiceArea.testVoice() }
        Text(s.voiceFilesHint, color = TsmColors.TextDim, fontSize = 13.sp)

        // Registrazioni personalizzate (voce vera): sempre prioritarie
        Text(s.customRecordings(custom, total), color = if (custom > 0) TsmColors.Ok else TsmColors.TextDim, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallAction(s.importVoiceZip, Icons.Filled.FolderZip, Modifier.weight(1f)) {
                zipLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
            }
            SmallAction(s.deleteCustomVoice, Icons.Filled.DeleteOutline, Modifier.weight(1f), enabled = custom > 0) { confirmDelete = true }
        }

        // File pre-generati (facoltativi)
        SwitchRow(Icons.Filled.FolderZip, s.voiceFilesMode, s.voiceFilesModeHint, o.voiceFiles, enabled = !generating) { v ->
            c.updateOptions { it.copy(voiceFiles = v) }
        }
        if (o.voiceFiles) {
            Text(s.voiceFiles(generated, total), color = if (generated == total) TsmColors.Ok else TsmColors.Orange, fontWeight = FontWeight.Bold)
            progress?.let { (i, n) ->
                Text(s.generating(i, n), color = TsmColors.TextMain)
                LinearProgressIndicator(progress = { if (n == 0) 0f else i / n.toFloat() }, modifier = Modifier.fillMaxWidth(), color = TsmColors.Ball)
            }
            SmallAction(s.generateVoice, Icons.Filled.RecordVoiceOver, Modifier.fillMaxWidth(), enabled = !generating) { c.voiceArea.generateVoice() }
        }
        Text(c.voice.baseDir.absolutePath, color = TsmColors.TextDim, fontSize = 12.sp)
    }

    // Le registrazioni rimosse non si recuperano: si chiede conferma come per "Nuova partita" ed "Esci".
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Filled.DeleteOutline, null, tint = TsmColors.Orange) },
            title = { Text(s.deleteCustomConfirmTitle) },
            text = { Text(s.deleteCustomConfirmText(custom)) },
            confirmButton = {
                Button(onClick = {
                    confirmDelete = false
                    c.voiceArea.deleteCustomVoice()
                }) { Text(s.deleteCustomVoice) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(s.cancel) } },
        )
    }
}

/** "it-it-x-itb-local" -> "Voce ITB"; gli altri nomi restano come sono. */
/** Il codice della voce nel nome del motore ("it-it-x-itb-local" → "itb"); null se il nome non ne ha uno. */
private fun voiceCode(name: String): String? =
    if ("-x-" in name) name.substringAfter("-x-").substringBefore('-').lowercase() else null

/** Il nome da mostrare: "Voce 2" (secondo codice in ordine) o "Voce standard" per le voci senza codice. */
private fun voiceLabel(name: String, codes: List<String>, s: Strings): String {
    val i = voiceCode(name)?.let { codes.indexOf(it) } ?: -1
    return if (i >= 0) s.voiceName((i + 1).toString()) else s.voiceStandard
}

@Composable
private fun SmallAction(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 46.dp),
        // Tre pulsanti in una riga: poco margine, così il testo ci sta (al massimo su due righe).
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TsmColors.SurfaceHigh, contentColor = TsmColors.TextMain),
    ) {
        Icon(icon, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 13.sp, maxLines = 2, lineHeight = 15.sp, overflow = TextOverflow.Ellipsis)
    }
}

/** Le altre regole in una riga: "6 game · Tie-break nei set · No-Ad · Cambio palle 7/9". */
internal fun otherRulesLine(o: MatchOptions, padel: Boolean, s: Strings): String {
    if (o.format == MatchFormat.MATCH_TIEBREAK_ONLY) return ""
    return listOfNotNull(
        s.gamesN(o.gamesPerSet),
        s.setTiebreak.takeIf { o.setTiebreak },
        (if (padel) s.goldenPoint else s.noAd).takeIf { o.noAd },
        s.starPoint.takeIf { padel && o.starPoint && !o.noAd },
        "${s.newBalls} ${o.newBallsFirst}/${o.newBallsEvery}".takeIf { !padel && o.newBallsFirst > 0 },
    ).joinToString(" · ")
}

/**
 * Passo 3 di Nuova partita: il sorteggio, chi serve e i lati. Con "Come l'ultima volta" ci si arriva subito, con le
 * regole di allora in una riga (Cambia le riapre).
 */
@Composable
fun TossScreen(c: MatchController) {
    val s = LocalStrings.current
    val o by c.options.collectAsState()
    val su by c.setup.collectAsState()
    val quick by c.quickStart.collectAsState()
    val names = remember(su, s) { Names(su, s) }
    BackHandler { c.back() }
    ScreenScaffold(
        onHelp = { c.openHelp("7") },
        title = s.coinToss,
        subtitle = s.step3Hint,
        icon = Icons.Filled.Casino,
        bottomBar = {
            GhostButton(s.back, Icons.AutoMirrored.Filled.ArrowBack, { c.back() }, Modifier.weight(1f))
            BigButton(s.next, Icons.AutoMirrored.Filled.ArrowForward, { c.go(Screen.START) }, Modifier.weight(1f))
        },
    ) {
        if (quick) SectionCard(s.likeLastTitle, Icons.Filled.Replay) {
            Text(likeLastLine(o, su.sport == Sport.PADEL, s), color = TsmColors.TextMain)
            GhostButton(s.likeLastChange, Icons.Filled.Tune, { c.quickStart.value = false; c.go(Screen.OPTIONS) }, Modifier.fillMaxWidth())
        }
        CoinTossSection(c, o, names, su.doubles)
    }
}

/** Modalità, formato e regole in una riga, per "Come l'ultima volta": "Arbitro · 3 set · No-Ad". */
private fun likeLastLine(o: MatchOptions, padel: Boolean, s: Strings): String {
    val mode = when (o.mode) { PlayMode.REFEREE -> s.modeReferee; PlayMode.BANDS -> s.modeBands; PlayMode.REMOTES -> s.modeRemotes }
    val format = when (o.format) {
        MatchFormat.BEST_OF_THREE -> s.formatBestOfThree
        MatchFormat.BEST_OF_FIVE -> s.formatBestOfFive
        MatchFormat.TWO_SETS_MATCH_TIEBREAK -> s.formatMatchTiebreak
        MatchFormat.PRO_SET -> s.formatProSet
        MatchFormat.MATCH_TIEBREAK_ONLY -> s.formatMatchTiebreakOnly
    }
    val extra = when {
        o.format == MatchFormat.MATCH_TIEBREAK_ONLY -> null
        o.noAd -> if (padel) s.goldenPoint else s.noAd
        o.starPoint -> s.starPoint
        else -> null
    }
    // Il pro set e i set brevi dicono a quanti game: "Pro set · 8 game".
    val games = s.gamesN(o.gamesPerSet).takeIf { o.format == MatchFormat.PRO_SET || (o.format != MatchFormat.MATCH_TIEBREAK_ONLY && o.gamesPerSet != 6) }
    return listOfNotNull(mode, format, games, extra).joinToString(" · ")
}

@Composable
private fun FormatOption(title: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .border(2.dp, if (selected) TsmColors.Ball else TsmColors.Outline, RoundedCornerShape(14.dp))
            .background(if (selected) TsmColors.Ball.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) TsmColors.Ball else TsmColors.TextDim, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Box(Modifier.size(12.dp).clip(CircleShape).background(TsmColors.Ball)) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = TsmColors.TextMain, fontWeight = FontWeight.Bold)
            Text(hint, color = TsmColors.TextDim, fontSize = 13.sp)
        }
    }
}

@Composable
private fun CoinTossSection(c: MatchController, o: MatchOptions, names: Names, doubles: Boolean) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val angle = remember { Animatable(if (o.tossWinner == Side.P2) 180f else 0f) }
    var flipping by remember { mutableStateOf(false) }

    SectionCard(s.coinToss, Icons.Filled.Casino) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Coin(angle.value, names)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton(s.tossCoin, Icons.Filled.Casino, enabled = !flipping, onClick = {
                    flipping = true
                    scope.launch {
                        val w = if (Random.nextBoolean()) Side.P1 else Side.P2
                        angle.snapTo(angle.value % 360f)
                        val target = angle.value - angle.value % 360f + 360f * 6 + if (w == Side.P2) 180f else 0f
                        angle.animateTo(target, tween(1700, easing = FastOutSlowInEasing))
                        c.updateOptions { it.copy(tossWinner = w, firstServer = w) }
                        flipping = false
                    }
                })
                o.tossWinner?.let {
                    if (!flipping) Text(s.tossWinner(names.short(it)), color = TsmColors.player(it), fontWeight = FontWeight.Black)
                }
            }
        }
        Text(s.tossHint, color = TsmColors.TextDim, fontSize = 13.sp)

        Text(s.serving, style = MaterialTheme.typography.titleMedium, color = TsmColors.TextMain)
        Segmented(
            Side.entries.map { SegOption(names.short(it), Icons.Filled.SportsTennis, TsmColors.player(it), TsmColors.onPlayer(it)) },
            selected = o.firstServer.ordinal,
            onSelect = { i -> c.updateOptions { it.copy(firstServer = Side.entries[i]) } },
        )
        if (doubles) {
            for (side in Side.entries) {
                Text(s.firstServerOf(names.short(side)), color = TsmColors.player(side), fontSize = 13.sp)
                Segmented(
                    names.players(side).map { SegOption(it, null, TsmColors.player(side), TsmColors.onPlayer(side)) },
                    selected = if (side == Side.P1) o.firstServerP1 else o.firstServerP2,
                    onSelect = { i -> c.updateOptions { if (side == Side.P1) it.copy(firstServerP1 = i) else it.copy(firstServerP2 = i) } },
                )
            }
        }

        Text("${s.courtSides} · ${s.umpireView}", style = MaterialTheme.typography.titleMedium, color = TsmColors.TextMain)
        CourtDiagram(o.p1Left, o.firstServer, names, s)
        GhostButton(s.swapSides, Icons.Filled.SwapHoriz, { c.updateOptions { it.copy(p1Left = !it.p1Left) } }, Modifier.fillMaxWidth())
    }
}

/** Moneta che gira: fronte = Giocatore 1 (giallo), retro = Giocatore 2 (rosso). */
@Composable
private fun Coin(angle: Float, names: Names) {
    val a = ((angle % 360f) + 360f) % 360f
    val back = a in 90f..270f
    val side = if (back) Side.P2 else Side.P1
    Box(
        Modifier.size(96.dp).graphicsLayer {
            rotationY = angle
            cameraDistance = 14f * density
        }.clip(CircleShape).background(
            Brush.radialGradient(listOf(Color(0xFFFFF3B0), Color(0xFFD4A017), Color(0xFF8C6A00))),
        ).border(4.dp, TsmColors.player(side), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.graphicsLayer { if (back) rotationY = 180f }) {
            Text(if (side == Side.P1) "1" else "2", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFF3B2B00))
            Text(names.short(side).take(10), fontSize = 10.sp, color = Color(0xFF3B2B00), maxLines = 1)
        }
    }
}

/** Campo visto dall'alto con il giudice di sedia a bordo rete: i giocatori sono a sinistra e a destra. */
@Composable
fun CourtDiagram(p1Left: Boolean, server: Side, names: Names, s: Strings) {
    val left = if (p1Left) Side.P1 else Side.P2
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(2.1f).clip(RoundedCornerShape(14.dp)).background(TsmColors.Court)) {
            Canvas(Modifier.fillMaxSize()) {
                val pad = 10.dp.toPx()
                val w = size.width
                val h = size.height
                val line = TsmColors.CourtLine
                drawRect(line, topLeft = Offset(pad, pad), size = Size(w - 2 * pad, h - 2 * pad), style = Stroke(3f))
                val alley = (h - 2 * pad) * 0.125f
                drawLine(line, Offset(pad, pad + alley), Offset(w - pad, pad + alley), 2f)
                drawLine(line, Offset(pad, h - pad - alley), Offset(w - pad, h - pad - alley), 2f)
                val cx = w / 2
                val svc = (w - 2 * pad) / 2 * 0.538f
                drawLine(line, Offset(cx - svc, pad + alley), Offset(cx - svc, h - pad - alley), 2f)
                drawLine(line, Offset(cx + svc, pad + alley), Offset(cx + svc, h - pad - alley), 2f)
                drawLine(line, Offset(cx - svc, h / 2), Offset(cx + svc, h / 2), 2f)
                drawLine(Color.White, Offset(cx, pad - 6f), Offset(cx, h - pad + 6f), 6f)
            }
            Row(Modifier.fillMaxSize()) {
                for (side in listOf(left, left.other)) {
                    Column(
                        Modifier.weight(1f).fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            Modifier.clip(RoundedCornerShape(10.dp)).background(TsmColors.player(side)).padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                names.short(side), color = TsmColors.onPlayer(side), fontWeight = FontWeight.Bold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, fontSize = 13.sp,
                            )
                        }
                        // Lo spazio della pallina c'è sempre, così i due nomi restano allineati.
                        Spacer(Modifier.height(4.dp))
                        Icon(
                            Icons.Filled.SportsTennis, null,
                            tint = if (side == server) TsmColors.Ball else Color.Transparent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            Text("◀ ${s.left}", color = TsmColors.TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("▲ ${s.umpireChair}", color = TsmColors.TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${s.right} ▶", color = TsmColors.TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}
