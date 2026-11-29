// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tennis.scoremanager.HomeTab
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.data.PlayMode
import com.tennis.scoremanager.model.Lang

/** Come si userà l'app: decide la modalità di serie e la scheda da cui si parte. */
private enum class Use { REFEREE, BANDS, TRAIN, VIDEO }

/**
 * I passi della prima apertura; alcuni solo per certi ruoli. Il primo è "Cosa vuoi fare oggi?" (la lingua è quella
 * del telefono e si cambia lì sopra, in piccolo).
 */
private enum class Step { ROLES, YOU, USE, CLUB, PRIVACY }

/**
 * Prima accensione: lingua, come si userà l'app e il proprio nome, a tutto schermo. Si può saltare; alla fine
 * l'app parte dalla scheda giusta (coi braccialetti, dai dispositivi da collegare).
 */
@Composable
fun OnboardingFlow(c: MatchController, onDone: () -> Unit) {
    val s = LocalStrings.current
    val o by c.options.collectAsState()
    var step by remember { mutableIntStateOf(0) }
    // La prima volta l'app parla la lingua del telefono (se è una delle sei): niente passo apposta.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!c.storage.onboarded) {
            val sys = java.util.Locale.getDefault().language
            Lang.entries.firstOrNull { it.code == sys }?.let { l -> if (l != o.lang) c.updateOptions { it.copy(lang = l) } }
        }
    }
    var use by remember { mutableStateOf<Use?>(null) }
    // Il ruolo (Tu, Allenatore o Circolo), il circolo e il promemoria del backup.
    var role by remember { mutableStateOf(c.activeRole.value) }
    var club by remember { mutableStateOf(c.storage.clubName) }
    var courts by remember { mutableStateOf(c.storage.clubCourts.joinToString("\n")) }
    // La prima volta acceso; rifatta da Altro, com'era.
    var reminder by remember { mutableStateOf(if (c.storage.onboarded) c.storage.backupReminder else true) }
    var autoBackup by remember { mutableStateOf(c.storage.personalBackupAuto) }
    val steps = Step.entries.filter { st ->
        when (st) {
            Step.USE -> role == com.tennis.scoremanager.Role.PLAYER
            Step.CLUB -> role == com.tennis.scoremanager.Role.CLUB
            // La segreteria non ha una scheda da giocatore: il nome non serve.
            Step.YOU -> role != com.tennis.scoremanager.Role.CLUB
            else -> true
        }
    }
    val current = steps[step.coerceIn(0, steps.size - 1)]
    // Tu: nome e cognome (obbligatori per la tua scheda di giocatore) e soprannome.
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var nick by remember { mutableStateOf("") }
    fun finish() {
        // Solo alla prima presentazione si propone cosa tenere: rifatta da Altro, non spegne niente.
        val firstTime = !c.storage.onboarded
        c.storage.onboarded = true
        c.setRole(role)
        if (role == com.tennis.scoremanager.Role.CLUB) {
            c.storage.clubName = club
            c.planning.setClubCourts(courts.lines())
            if (c.setup.value.club.isBlank() && club.isNotBlank()) c.updateSetup { it.copy(club = club.trim()) }
        }
        c.storage.backupReminder = reminder
        c.backups.setPersonalBackupAuto(autoBackup)
        // Il backup automatico l'ha appena visto qui: niente avviso nella prima schermata.
        c.storage.autoBackupNoticeSeen = true
        if (first.isNotBlank() && last.isNotBlank()) {
            // Se c'è già (stesso nome e cognome) sei tu, sennò la tua scheda nasce ora.
            val p = com.tennis.scoremanager.data.Players.sameFullName(c.players.value, first, last).singleOrNull()
                ?: com.tennis.scoremanager.data.PlayerProfile(
                    com.tennis.scoremanager.data.Players.newId(), com.tennis.scoremanager.data.PlayerProfile.display(first, last, nick),
                    first.trim(), last.trim(), nick.trim(), createdAt = System.currentTimeMillis(),
                ).also { c.savePlayer(it) }
            c.setMe(p)
            if (c.setup.value.p1a.isBlank()) c.updateSetup { it.copy(p1a = p.name, p1aId = p.id) }
        }
        // Si parte dalla prima scheda del ruolo; per chi gioca, da quella dell'uso detto.
        if (role == com.tennis.scoremanager.Role.PLAYER) when (use) {
            Use.REFEREE -> { if (firstTime) c.features.suggestPlayerFeatures(emptySet()); c.updateOptions { it.copy(mode = PlayMode.REFEREE) }; c.home(HomeTab.PLAY) }
            Use.BANDS -> { if (firstTime) c.features.suggestPlayerFeatures(setOf(com.tennis.scoremanager.PlayerFeature.BANDS)); c.updateOptions { it.copy(mode = PlayMode.BANDS) }; c.home(HomeTab.PLAY); c.go(Screen.DEVICES) }
            Use.TRAIN -> { if (firstTime) c.features.suggestPlayerFeatures(setOf(com.tennis.scoremanager.PlayerFeature.HEART, com.tennis.scoremanager.PlayerFeature.TRAINING)); c.home(HomeTab.TRAIN) }
            Use.VIDEO -> { if (firstTime) c.features.suggestPlayerFeatures(setOf(com.tennis.scoremanager.PlayerFeature.VIDEO)); c.home(HomeTab.PLAY) }
            null -> c.home(HomeTab.PLAY)
        }
        onDone()
    }
    // Il tasto Indietro di Android torna al passo prima (dal primo non fa niente: per uscire c'è Salta).
    Dialog(onDismissRequest = { if (step > 0) step-- }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Column(
            Modifier.fillMaxSize().background(TsmColors.Background).systemBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(14.dp), color = TsmColors.Ball, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.SportsTennis, null, tint = TsmColors.OnBall, modifier = Modifier.padding(10.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.onbWelcome, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("${step + 1} / ${steps.size}", color = TsmColors.TextDim, fontSize = 13.sp)
                }
                TextButton(onClick = { finish() }) { Text(s.onbSkip, color = TsmColors.TextDim) }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (current) {
                    Step.ROLES -> {
                        // La lingua in piccolo, in cima: ognuna scritta in sé stessa, si ritrova anche se non si legge quella di adesso.
                        Segmented(Lang.entries.map { SegOption(it.flag) }, o.lang.ordinal, { i -> c.updateOptions { it.copy(lang = Lang.entries[i]) } })
                        Text(s.onbToday, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        RolePicker(role, tasks = true) { role = it }
                        Text(s.onbTodayHint, color = TsmColors.TextDim, fontSize = 13.sp)
                        // Solo la prima volta: chi aveva già l'app (e l'ha reinstallata) riprende i suoi dati da una copia.
                        if (!c.storage.onboarded) FirstStartRestore(c)
                    }
                    Step.CLUB -> {
                        Text(s.onbClubTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        ClubFields(club, courts, { club = it }, { courts = it })
                    }
                    Step.PRIVACY -> {
                        Text(s.onbPrivacyTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(s.onbPrivacyText, color = TsmColors.TextMain, fontSize = 15.sp)
                        SwitchRow(Icons.Filled.Schedule, s.autoBackup, s.autoBackupHint, autoBackup) { autoBackup = it }
                        SwitchRow(Icons.Filled.Alarm, s.backupReminder, s.backupReminderHint, reminder) { reminder = it }
                    }
                    Step.USE -> {
                        Text(s.onbUseTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        for ((u, icon, title, hint) in listOf(
                            Quad(Use.REFEREE, Icons.Filled.Gavel, s.onbUseReferee, s.onbUseRefereeHint),
                            Quad(Use.BANDS, Icons.Filled.Watch, s.onbUseBands, s.onbUseBandsHint),
                            Quad(Use.TRAIN, Icons.Filled.MonitorHeart, s.onbUseTrain, s.onbUseTrainHint),
                            Quad(Use.VIDEO, Icons.Filled.Videocam, s.onbUseVideo, s.onbUseVideoHint),
                        )) {
                            Choice(icon, title, hint, use == u) { use = u }
                        }
                    }
                    Step.YOU -> {
                        Text(s.onbNameTitle, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        @Composable fun field(v: String, label: String, onChange: (String) -> Unit) = OutlinedTextField(
                            v, { onChange(it.take(40)) }, label = { Text(label) }, leadingIcon = { Icon(Icons.Filled.Person, null) }, singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth(),
                        )
                        field(first, s.playerFirstName) { first = it }
                        field(last, s.playerLastName) { last = it }
                        field(nick, s.playerNickname) { nick = it }
                        Text(s.onbNameHint, color = TsmColors.TextDim, fontSize = 13.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Indietro su ogni passo tranne il primo (anche sull'ultimo, prima di Inizia); Salta sta in alto.
                if (step > 0) GhostButton(s.back, Icons.AutoMirrored.Filled.ArrowBack, { step-- }, Modifier.weight(1f))
                val lastStep = step >= steps.size - 1
                BigButton(if (!lastStep) s.next else s.onbStart, Icons.AutoMirrored.Filled.ArrowForward, { if (!lastStep) step++ else finish() }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

private data class Quad(val use: Use, val icon: ImageVector, val title: String, val hint: String)

@Composable
private fun Choice(icon: ImageVector, title: String, hint: String, on: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = if (on) TsmColors.Ball else TsmColors.Surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (on) TsmColors.OnBall else TsmColors.Ball, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = if (on) TsmColors.OnBall else TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(hint, color = if (on) TsmColors.OnBall else TsmColors.TextDim, fontSize = 13.sp)
            }
        }
    }
}

/**
 * Altro › Tu, senza il tuo giocatore: chi sei? Uno dei giocatori del database (hai già giocato partite) o una scheda
 * nuova con nome e cognome.
 */
@Composable
fun ProfileDialog(c: MatchController, onDone: () -> Unit) {
    val s = LocalStrings.current
    val players by c.players.collectAsState()
    var query by remember { mutableStateOf(c.storage.myName) }
    var create by remember { mutableStateOf(false) }
    if (create) {
        PlayerEditDialog(c, null, prefill = query) { p ->
            create = false
            if (p != null) { c.setMe(p); onDone() }
        }
        return
    }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.meWho) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.moreProfileHint, color = TsmColors.TextDim, fontSize = 13.sp)
                OutlinedTextField(query, { query = it.take(40) }, label = { Text(s.playersSearch) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                val list = (if (query.isBlank()) players else com.tennis.scoremanager.data.Players.search(players, query)).take(6)
                for (p in list) Row(
                    Modifier.fillMaxWidth().clickable { c.setMe(p); onDone() }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerAvatar(c, p.name, TsmColors.Ball, 32.dp)
                    Text(" " + p.name + (p.fullName.takeIf { it.isNotBlank() && it != p.name }?.let { " ($it)" } ?: ""), color = TsmColors.TextMain, fontSize = 14.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = { create = true }) { Text(s.meNew) } },
        dismissButton = { TextButton(onClick = onDone) { Text(s.back) } },
    )
}
