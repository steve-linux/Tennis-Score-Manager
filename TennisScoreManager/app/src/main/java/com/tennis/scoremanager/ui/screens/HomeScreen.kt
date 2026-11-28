// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import com.tennis.scoremanager.HomeTab
import com.tennis.scoremanager.ClubFeature
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.PlayerFeature
import com.tennis.scoremanager.Screen
import com.tennis.scoremanager.ble.LinkState
import com.tennis.scoremanager.ble.StrapState
import com.tennis.scoremanager.data.PlayerStats
import com.tennis.scoremanager.model.Side
import com.tennis.scoremanager.tv.DisplayActivity
import com.tennis.scoremanager.ui.LocalStrings
import com.tennis.scoremanager.ui.ScreenScaffold
import com.tennis.scoremanager.ui.ServeTrainingCard
import com.tennis.scoremanager.ui.TsmColors
import com.tennis.scoremanager.video.CameraActivity
import kotlinx.coroutines.launch

/**
 * Prima schermata: le schede in basso del ruolo attivo, ognuna per una cosa da fare (giocare, il circolo, allenarsi, i
 * progressi; per la segreteria oggi, planning, soci e tornei) e Altro per le impostazioni. Ogni voce porta alla sua
 * schermata; "Indietro" da lì torna alla scheda da cui si è partiti.
 */
@Composable
fun HomeScreen(c: MatchController) {
    val s = LocalStrings.current
    val tab by c.homeTab.collectAsState()
    val history by c.history.collectAsState()
    val saved by c.saved.collectAsState()
    // Partite arrivate da un altro telefono con un giocatore che si chiama come uno dei nostri: è lui?
    val questions by c.playersArea.playerQuestions.collectAsState()
    questions.firstOrNull()?.let { PlayerQuestionDialog(c, it) }
    // Prima accensione: le domande, solo a chi non ha ancora partite (gli altri la trovano in Altro).
    var tour by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var asked by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        c.refreshHistory()
        c.refreshSaved()
        // Le quattro cartelle dei colpi in Documenti (e le clip di prima spostate lì), una volta per avvio.
        c.prepareStrokeFolders()
        kotlinx.coroutines.delay(400)
        if (!asked && !c.storage.onboarded && c.history.value.isEmpty() && c.saved.value.isEmpty()) tour = true
        asked = true
    }
    if (tour) com.tennis.scoremanager.ui.OnboardingFlow(c) { tour = false }
    // Le schede del ruolo attivo (Tu, Allenatore, Circolo); una scheda che il ruolo non ha porta alla sua prima.
    val role by c.activeRole.collectAsState()
    // Le schede che restano vuote con quello che non si usa spariscono.
    val pf by c.features.playerFeatures.collectAsState()
    val cf by c.clubFeatures.collectAsState()
    val accounts by c.book.bookingAccounts.collectAsState()
    val tabs = role.tabs.filter { t ->
        when (t) {
            // Il circolo di chi gioca: solo dopo esserci entrati con l'invito della segreteria.
            HomeTab.BOOKING -> accounts.isNotEmpty()
            HomeTab.TRAIN -> PlayerFeature.HEART in pf || PlayerFeature.TRAINING in pf
            HomeTab.PROGRESS -> PlayerFeature.PROGRESS in pf || PlayerFeature.RACKETS in pf || PlayerFeature.TRAINING in pf || PlayerFeature.VIDEO in pf
            HomeTab.COURTS -> ClubFeature.PLANNING in cf
            HomeTab.PEOPLE -> ClubFeature.MEMBERS in cf || ClubFeature.PAYMENTS in cf || ClubFeature.SCHOOL in cf
            HomeTab.TOURNAMENTS -> ClubFeature.TOURNAMENTS in cf || ClubFeature.TEAMS in cf || ClubFeature.LADDER in cf
            else -> true
        }
    }
    LaunchedEffect(role, tab, tabs) { if (tab !in tabs) c.homeTab.value = tabs.first() }
    // Da un'altra scheda "Indietro" torna alla prima; dalla prima esce dall'app come sempre.
    BackHandler(enabled = tab != tabs.first()) { c.homeTab.value = tabs.first() }
    val (title, icon) = tabInfo(s, tab)
    ScreenScaffold(
        onHelp = { c.openHelp(tabHelp(tab)) },
        title = title, subtitle = null, icon = icon, bottomBar = { TabBar(tabs, tab) { c.homeTab.value = it } },
        // Il ruolo sempre in vista: un tocco e si passa a Tu, Allenatore o Circolo.
        action = { com.tennis.scoremanager.ui.RoleSwitchButton(c) },
    ) {
        // Tutto quello che chiede attenzione adesso, in un riquadro solo in cima: la casella del server, il backup, un
        // archivio illeggibile, un obiettivo raggiunto, i risultati da rimandare alla segreteria.
        val context = LocalContext.current
        val inbox by c.mailbox.inbox.collectAsState()
        val goals by c.progress.goals.collectAsState()
        val cards by c.cards.receivedCards.collectAsState()
        var officeBackup by remember { mutableStateOf(false) }
        val clubServer by c.clubServer.collectAsState()
        val todo = buildList {
            // I file arrivati dal server del circolo (convocazioni, schede corso, risultati da controllare): uno alla volta.
            if (inbox.isNotEmpty()) add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.MarkEmailUnread, s.ibTitle(inbox.size), s.ibHint) { c.mailbox.openInbox() })
            // Un archivio che non si leggeva è stato messo da parte (non sovrascritto): di qui al ripristino del backup.
            val unreadable = c.storage.unreadable.toList()
            if (unreadable.isNotEmpty()) add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.Warning, s.unreadableTitle, s.unreadableHint(unreadable.joinToString(", "))) {
                c.storage.unreadable.clear()
                c.go(Screen.DATA)
            })
            // Promemoria del backup (se acceso in Backup e dati): ogni 30 giorni.
            if (c.backupDue()) add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.Backup, s.backupDueTitle, s.backupDueHint(c.storage.lastBackupAt.takeIf { it > 0 }?.let { com.tennis.scoremanager.data.Reports.date(it, c.options.value.lang) })) { c.go(Screen.DATA) })
            // Chi aveva già l'app: il backup automatico ora è acceso di serie, lo si dice una volta.
            if (!c.storage.autoBackupNoticeSeen && c.storage.personalBackupAuto) add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.Backup, s.autoBackupOnTitle, s.autoBackupOnHint) {
                c.storage.autoBackupNoticeSeen = true
                c.go(Screen.DATA)
            })
            // Segreteria: i dati del circolo stanno su questo telefono. Si avvisa se l'ultimo invio al server non è
            // andato, o se senza backup automatico l'ultima copia ha più di 7 giorni.
            if (role == com.tennis.scoremanager.Role.CLUB) {
                val st = c.storage
                val lastText = st.officeBackupAt.takeIf { it > 0 }?.let { s.obLast(com.tennis.scoremanager.data.Reports.date(it, c.options.value.lang)) } ?: s.obNever
                when {
                    clubServer.paired && st.officeBackupServerError.isNotEmpty() ->
                        add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.CloudOff, s.obServerFail, lastText) { officeBackup = true })
                    !st.officeBackupAuto && System.currentTimeMillis() - st.officeBackupAt > 7L * 24 * 3600 * 1000 ->
                        add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.Backup, s.obDue, lastText) { officeBackup = true })
                }
            }
            if (role != com.tennis.scoremanager.Role.CLUB) {
                // Un obiettivo appena raggiunto: l'avviso resta finché non lo si guarda.
                for (g in goals.filter { it.reachedAt != null && !it.seen }) add(com.tennis.scoremanager.ui.TodoItem(Icons.Filled.EmojiEvents, s.goalReachedBanner(com.tennis.scoremanager.ui.goalLine(s, g)), s.goalsTitle) {
                    c.progress.goalSeen(g.id); c.progress.openProgress()
                })
                // Risultati di partite giocate da una scheda della segreteria e non ancora mandati.
                for (rc in cards.filter { it.result != null && it.sentAt == null }) {
                    val r = rc.result!!
                    add(com.tennis.scoremanager.ui.TodoItem(Icons.AutoMirrored.Filled.Send, s.mrPending("${r.side1} – ${r.side2}"), listOf(r.event, r.round).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }) {
                        com.tennis.scoremanager.ui.sendResult(context, c, rc.card.code)
                    })
                }
            }
        }
        com.tennis.scoremanager.ui.TodoCard(todo)
        if (officeBackup) com.tennis.scoremanager.ui.OfficeBackupDialog(c) { officeBackup = false }
        // I primi passi del ruolo, nella prima scheda, finché non sono fatti (o li si nasconde).
        if (tab == tabs.first()) FirstSteps(c, role)
        when (tab) {
            // Senza la scheda Progressi (spenta in Cosa usi) lo storico sta in Gioca.
            HomeTab.PLAY -> PlayTab(c, historyHere = HomeTab.PROGRESS !in tabs)
            HomeTab.BOOKING -> BookingTab(c)
            HomeTab.TRAIN -> TrainTab(c)
            HomeTab.PROGRESS -> ProgressTab(c)
            HomeTab.MORE -> MoreTab(c, role) { tour = true }
            HomeTab.STUDENTS -> CoachTab(c)
            HomeTab.COACH_TODAY -> CoachTodayTab(c)
            HomeTab.COACH_TRAIN -> CoachTrainTab(c)
            HomeTab.TOURNAMENTS -> TournamentsTab(c)
            HomeTab.COURTS -> PlanBody(c, inTab = true)
            HomeTab.PEOPLE -> PeopleTab(c)
            HomeTab.TODAY -> TodayTab(c)
        }
        // Le funzioni spente in Cosa usi: in fondo alla prima scheda e in Altro, per ritrovarle.
        if (tab == tabs.first() || tab == HomeTab.MORE) MoreFeaturesEntry(c, role)
    }
}

/**
 * I primi passi di ogni ruolo, con la spunta su quelli fatti: un tocco porta dove si fanno. Spariscono quando sono
 * tutti fatti o con Nascondi (per ruolo).
 */
@Composable
private fun FirstSteps(c: MatchController, role: com.tennis.scoremanager.Role) {
    val s = LocalStrings.current
    var hidden by remember(role) { mutableStateOf(c.storage.firstStepsHidden(role.name)) }
    if (hidden) return
    val players by c.players.collectAsState()
    val history by c.history.collectAsState()
    val bands by c.ble.bands.collectAsState()
    val pf by c.features.playerFeatures.collectAsState()
    val cf by c.clubFeatures.collectAsState()
    val book by c.coaching.coachBook.collectAsState()
    val courts by c.planning.clubCourts.collectAsState()
    val clubBook by c.clubBook.collectAsState()
    var profile by remember { mutableStateOf(false) }
    var club by remember { mutableStateOf(false) }
    var manage by remember { mutableStateOf(false) }
    val named = c.me() != null || c.storage.myName.isNotBlank()
    // Ogni passo: fatto?, titolo, cosa fare.
    val steps: List<Triple<Boolean, String, () -> Unit>> = when (role) {
        com.tennis.scoremanager.Role.PLAYER -> listOfNotNull(
            Triple(named, s.fsName) { profile = true },
            Triple(bands.isNotEmpty(), s.fsBands) { c.go(Screen.DEVICES) }.takeIf { PlayerFeature.BANDS in pf },
            Triple(history.isNotEmpty(), s.fsFirstMatch) { c.go(Screen.SETUP) },
        )
        com.tennis.scoremanager.Role.COACH -> listOf(
            Triple(named, s.fsName) { profile = true },
            Triple(players.any { it.student }, s.fsFirstStudent) { c.openStudents() },
            Triple(book.lessons.isNotEmpty(), s.fsFirstLesson) { c.coaching.openLessons() },
        )
        com.tennis.scoremanager.Role.CLUB -> listOfNotNull(
            Triple(c.storage.clubName.isNotBlank(), s.fsClubName) { club = true },
            Triple(courts.isNotEmpty(), s.fsCourts) { manage = true },
            Triple(players.any { it.member != null }, s.fsFirstMember) { c.openMembers() }.takeIf { ClubFeature.MEMBERS in cf },
            Triple(clubBook.fees.isNotEmpty(), s.fsFirstFee) { c.openPayments() }.takeIf { ClubFeature.PAYMENTS in cf },
        )
    }
    if (profile) com.tennis.scoremanager.ui.ProfileDialog(c) { profile = false }
    if (club) com.tennis.scoremanager.ui.ClubDialog(c) { club = false }
    if (manage) CourtsManageDialog(c) { manage = false }
    val done = steps.count { it.first }
    if (done == steps.size) return
    com.tennis.scoremanager.ui.StripeBox(com.tennis.scoremanager.ui.LocalArea.current) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.fsTitle(done, steps.size), color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            androidx.compose.material3.TextButton(onClick = { hidden = true; c.storage.setFirstStepsHidden(role.name) }) { Text(s.fsHide, color = TsmColors.TextDim) }
        }
        for ((ok, title, go) in steps) Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(enabled = !ok) { go() }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (ok) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, null, tint = if (ok) TsmColors.Ok else com.tennis.scoremanager.ui.LocalArea.current)
            Text(title, color = if (ok) TsmColors.TextDim else TsmColors.TextMain, fontSize = 15.sp, fontWeight = if (ok) FontWeight.Normal else FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 10.dp))
            if (!ok) Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TsmColors.TextDim, modifier = Modifier.size(18.dp))
        }
    }
}

/** Le funzioni spente (Cosa usi, Funzioni del circolo): una riga per ritrovarle, che apre gli interruttori. */
@Composable
private fun MoreFeaturesEntry(c: MatchController, role: com.tennis.scoremanager.Role) {
    val s = LocalStrings.current
    val pf by c.features.playerFeatures.collectAsState()
    val cf by c.clubFeatures.collectAsState()
    var open by remember { mutableStateOf(false) }
    val off = if (role == com.tennis.scoremanager.Role.CLUB) ClubFeature.entries.filter { it !in cf }.map { com.tennis.scoremanager.ui.featureInfo(s, it).first }
    else PlayerFeature.entries.filter { it !in pf }.map { com.tennis.scoremanager.ui.playerFeatureInfo(s, it).first }
    if (off.isEmpty()) return
    androidx.compose.runtime.CompositionLocalProvider(com.tennis.scoremanager.ui.LocalArea provides TsmColors.AreaSettings) {
        // Le prime due e quante altre: l'elenco intero si vede toccando.
        Entry(Icons.Filled.Tune, s.mfTitle(off.size), off.take(2).joinToString(", ") + if (off.size > 2) " +${off.size - 2}" else "") { open = true }
    }
    if (open) {
        if (role == com.tennis.scoremanager.Role.CLUB) com.tennis.scoremanager.ui.ClubFeaturesDialog(c) { open = false; c.storage.clubFeaturesSeen = true }
        else com.tennis.scoremanager.ui.PlayerFeaturesDialog(c) { open = false; c.storage.playerFeaturesSeen = true }
    }
}

/** Titolo e icona di una scheda. */
private fun tabInfo(s: com.tennis.scoremanager.ui.Strings, t: HomeTab): Pair<String, ImageVector> = when (t) {
    HomeTab.PLAY -> s.tabPlay to Icons.Filled.SportsTennis
    HomeTab.BOOKING -> s.roleClub to Icons.Filled.Business
    HomeTab.TRAIN -> s.tabTrain to Icons.Filled.FitnessCenter
    HomeTab.PROGRESS -> s.tabProgress to Icons.AutoMirrored.Filled.TrendingUp
    HomeTab.MORE -> s.tabMore to Icons.Filled.MoreHoriz
    HomeTab.STUDENTS -> s.studentsTitle to Icons.Filled.Groups
    HomeTab.COACH_TODAY -> s.tdTitle to Icons.Filled.Today
    HomeTab.COACH_TRAIN -> s.coTrainTab to com.tennis.scoremanager.ui.TsmIcons.Strokes
    HomeTab.TOURNAMENTS -> s.tabTournaments to Icons.Filled.EmojiEvents
    HomeTab.COURTS -> s.tabPlanning to Icons.Filled.CalendarMonth
    HomeTab.PEOPLE -> s.membersTitle to Icons.Filled.CardMembership
    HomeTab.TODAY -> s.tdTitle to Icons.Filled.Today
}

/** La sezione della guida che apre il "?" di ogni scheda. */
private fun tabHelp(t: HomeTab): String = when (t) {
    HomeTab.PLAY -> "7"
    HomeTab.BOOKING -> "7.18"
    HomeTab.TRAIN -> "7.1"
    HomeTab.PROGRESS -> "7.2"
    HomeTab.STUDENTS, HomeTab.COACH_TODAY -> "7.6"
    HomeTab.COACH_TRAIN -> "7.5"
    HomeTab.TOURNAMENTS -> "7.13"
    HomeTab.COURTS -> "7.15"
    HomeTab.PEOPLE -> "7.11"
    HomeTab.TODAY, HomeTab.MORE -> "3.1"
}

fun roleName(s: com.tennis.scoremanager.ui.Strings, r: com.tennis.scoremanager.Role) = when (r) {
    com.tennis.scoremanager.Role.PLAYER -> s.moreProfile
    com.tennis.scoremanager.Role.COACH -> s.roleCoach
    com.tennis.scoremanager.Role.CLUB -> s.roleClub
}

fun roleIcon(r: com.tennis.scoremanager.Role): ImageVector = when (r) {
    com.tennis.scoremanager.Role.PLAYER -> Icons.Filled.Person
    com.tennis.scoremanager.Role.COACH -> Icons.Filled.School
    com.tennis.scoremanager.Role.CLUB -> Icons.Filled.Business
}

/** Allenatore: le partite sospese, gli allievi, l'agenda e l'allenamento dei colpi di chi si allena con lui. */
@Composable
private fun CoachTab(c: MatchController) {
    val s = LocalStrings.current
    val students by c.students.collectAsState()
    Entry(Icons.Filled.Groups, s.studentsTitle, s.studentsHint, main = true) { c.openStudents() }
    for (st in students.take(10)) Entry(Icons.Filled.Person, st.name, c.playersArea.playerHint(st)) { c.openStudent(st.id) }
}

/**
 * Allenatore › Oggi: la prossima lezione (l'agenda), le partite lasciate a metà, i corsi della segreteria con le
 * presenze da mandare e il riepilogo del mese.
 */
@Composable
private fun CoachTodayTab(c: MatchController) {
    val s = LocalStrings.current
    val book by c.coaching.coachBook.collectAsState()
    val next = com.tennis.scoremanager.data.Coaching.upcoming(book.lessons, System.currentTimeMillis()).firstOrNull()
    Entry(Icons.Filled.CalendarMonth, s.coAgenda, next?.let { s.coNextLesson(c.coaching.lessonWhen(it)) } ?: s.coAgendaHint, main = true) { c.coaching.openLessons() }
    // Le partite lasciate a metà (da "Partita con…"), da riprendere con un tocco.
    ResumeEntries(c, club = false)
    // I corsi della scuola ricevuti dalla segreteria (scheda corso), con le presenze da mandare.
    com.tennis.scoremanager.ui.CoachCoursesSection(c)
    var month by remember { mutableStateOf(false) }
    Entry(Icons.Filled.EventNote, s.cmMonth, s.cmMonthHint) { month = true }
    if (month) com.tennis.scoremanager.ui.MonthSummaryDialog(c) { month = false }
}

/** Allenatore › Allenamenti: i colpi degli allievi, la raccolta di esercizi e TSM Arena. */
@Composable
private fun CoachTrainTab(c: MatchController) {
    val s = LocalStrings.current
    // Gli esercizi si scelgono e si gestiscono dentro l'allenamento (Esercizio › Gestisci), una strada sola.
    ServeTrainingCard(c, coach = true)
    // La raccolta di esercizi illustrati, per preparare le lezioni.
    Entry(Icons.AutoMirrored.Filled.MenuBook, s.dlTitle, s.dlHint) { c.go(Screen.DRILL_LIBRARY) }
    // TSM Arena: tennis sulla TV coi braccialetti.
    Entry(Icons.Filled.SportsEsports, s.arenaTitle, s.arenaHint) { c.openArena() }
}

/**
 * Circolo: i tornei, le squadre e le sfide. Il segnapunti parte da lì (Gioca col segnapunti) e le loro partite lasciate
 * a metà si riprendono da qui; il resto del segnapunti (partita libera, storico, tabellone) è del profilo Tu.
 */
@Composable
private fun TournamentsTab(c: MatchController) {
    val s = LocalStrings.current
    val f by c.clubFeatures.collectAsState()
    if (ClubFeature.TOURNAMENTS in f) Entry(Icons.Filled.EmojiEvents, s.ctTitle, s.ctHint, main = true) { c.competitions.openClubTournaments() }
    if (ClubFeature.TEAMS in f) Entry(Icons.Filled.Groups, s.tmTitle, s.tmHint, main = ClubFeature.TOURNAMENTS !in f) { c.competitions.openTeams() }
    if (ClubFeature.LADDER in f) Entry(Icons.Filled.Leaderboard, s.ldTitle, s.ldHint, main = ClubFeature.TOURNAMENTS !in f && ClubFeature.TEAMS !in f) { c.competitions.openLadders() }
    // La segreteria non segna punteggi: dal campo si passa al ruolo Tu (Gioca › Partite del circolo).
    if (ClubFeature.TOURNAMENTS in f || ClubFeature.TEAMS in f || ClubFeature.LADDER in f) Text(s.ctScoreFromYou, color = TsmColors.TextDim, fontSize = 13.sp)
}

/** Circolo: soci, quote, scuola tennis e il messaggio a tutti i soci. */
@Composable
private fun PeopleTab(c: MatchController) {
    val s = LocalStrings.current
    val f by c.clubFeatures.collectAsState()
    if (ClubFeature.MEMBERS in f) Entry(Icons.Filled.CardMembership, s.membersTitle, s.membersHint, main = true) { c.openMembers() }
    if (ClubFeature.PAYMENTS in f) Entry(Icons.Filled.Payments, s.paymentsTitle, s.paymentsHint, main = ClubFeature.MEMBERS !in f) { c.openPayments() }
    if (ClubFeature.SCHOOL in f) Entry(Icons.Filled.School, s.scTitle, s.scHint, main = ClubFeature.MEMBERS !in f && ClubFeature.PAYMENTS !in f) { c.school.openSchool() }
    if (ClubFeature.MEMBERS in f) Entry(Icons.Filled.Campaign, s.ntMembersAll, null) { c.notices.noticeMembersAll() }
}

@Composable
private fun RowScope.TabBar(tabs: List<HomeTab>, current: HomeTab, onSelect: (HomeTab) -> Unit) {
    val s = LocalStrings.current
    for (t in tabs) {
        val (label, icon) = tabInfo(s, t)
        val on = t == current
        Column(
            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(t) }
                .background(if (on) TsmColors.SurfaceHigh else Color.Transparent).padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ogni scheda col colore della sua area: lo stesso delle voci e delle schermate che apre.
            val area = com.tennis.scoremanager.ui.areaOf(t)
            Icon(icon, null, tint = if (on) area else TsmColors.TextDim)
            // In tedesco o francese le parole sono lunghe: il testo si rimpicciolisce invece di essere tagliato.
            androidx.compose.foundation.text.BasicText(
                label, maxLines = 1,
                style = androidx.compose.ui.text.TextStyle(color = if (on) area else TsmColors.TextDim, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal),
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp, stepSize = 0.5.sp),
            )
        }
    }
}

/** Una voce della prima schermata: icona, titolo, una riga di spiegazione; [main] = l'azione principale della scheda. */
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun Entry(icon: ImageVector, title: String, hint: String?, main: Boolean = false, onLongClick: (() -> Unit)? = null, tint: androidx.compose.ui.graphics.Color? = null, onClick: () -> Unit) {
    // Con [onLongClick] la voce si tiene premuta per un'altra azione (eliminare la partita sospesa).
    // Il colore dell'area (Gioca, Circolo, Progressi...) nella striscia a sinistra e nell'icona; la voce principale
    // è tutta di quel colore.
    val area = com.tennis.scoremanager.ui.LocalArea.current
    val on = com.tennis.scoremanager.ui.TsmColors.OnArea
    Surface(shape = RoundedCornerShape(18.dp), color = if (main) area else TsmColors.Surface,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).combinedClickable(onClick = onClick, onLongClick = onLongClick)) {
        Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            if (!main) Box(Modifier.width(5.dp).fillMaxHeight().background(tint ?: area))
            Row(Modifier.weight(1f).padding(start = if (main) 16.dp else 11.dp, end = 16.dp, top = if (main) 18.dp else 14.dp, bottom = if (main) 18.dp else 14.dp), verticalAlignment = Alignment.CenterVertically) {
                // [tint]: un colore per distinguere la voce (i corsi dell'allenatore da quelli della segreteria).
                Icon(icon, null, tint = if (main) on else tint ?: area, modifier = Modifier.size(if (main) 30.dp else 24.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = if (main) on else TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = if (main) 19.sp else 16.sp)
                    // Una riga di spiegazione (al massimo due col carattere grande): il resto sta nel "?".
                    hint?.let { Text(it, color = if (main) on else TsmColors.TextDim, fontSize = 13.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = if (main) on else TsmColors.TextDim)
            }
        }
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text, color = TsmColors.TextDim, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}

/** In cima a Gioca: cosa è collegato adesso (braccialetti, fasce, telecamera, TV); un tocco porta ai dispositivi. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeviceStatus(c: MatchController) {
    val s = LocalStrings.current
    val bands by c.ble.bands.collectAsState()
    val straps by c.straps.collectAsState()
    val relay by c.relay.ui.collectAsState()
    val tv by c.tv.collectAsState()
    val readyBands = Side.entries.count { bands[it]?.state == LinkState.READY }
    val readyStraps = straps.values.count { it.state == StrapState.READY }
    val chips = buildList {
        if (bands.isNotEmpty()) add(s.statusBands(readyBands) to (readyBands == bands.size))
        if (straps.isNotEmpty()) add(s.statusStraps(readyStraps) to (readyStraps == straps.size))
        if (relay.cameras > 0) add(s.statusCamera to true)
        if (tv.enabled) add(s.statusTv to true)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (chips.isEmpty()) Chip(s.statusNone, null) { c.go(Screen.DEVICES) }
        for ((label, ok) in chips) Chip(label, ok) { c.go(Screen.DEVICES) }
    }
}

@Composable
private fun Chip(label: String, ok: Boolean?, onClick: () -> Unit) {
    Text(
        label, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = when (ok) { true -> TsmColors.Ok; false -> TsmColors.Orange; null -> TsmColors.TextDim },
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(TsmColors.Surface).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun PlayTab(c: MatchController, historyHere: Boolean) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val history by c.history.collectAsState()
    LaunchedEffect(Unit) {
        c.refreshSaved()
        c.refreshHistory()
    }
    val pf by c.features.playerFeatures.collectAsState()
    // La prima volta: l'invito a tenere solo quello che si usa.
    com.tennis.scoremanager.ui.PlayerFeaturesHint(c)
    DeviceStatus(c)
    Entry(Icons.Filled.PlayArrow, s.newMatch, s.playNewMatchHint, main = true) { c.go(Screen.SETUP) }
    // Sotto la partita, gli altri due modi di giocare, affiancati e uguali: le partite del circolo (tornei, squadre,
    // sfide: si segnano da qui, il risultato torna lì) e il torneo tra amici. Il riquadro del circolo c'è sempre, così
    // si sa che esiste; senza partite pronte lo dice e un tocco spiega quando compaiono. Le partite sospese e "Come
    // l'ultima volta" stanno in cima a Nuova partita.
    val ready = com.tennis.scoremanager.ui.clubMatchesReady(c)
    var clubMatches by remember { mutableStateOf(false) }
    var clubEmpty by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Tile(Icons.Filled.Business, s.cmTitle, if (ready.isEmpty()) s.cmNone else s.cmHint(ready.size), badge = ready.size, dim = ready.isEmpty(), modifier = Modifier.weight(1f)) {
            if (ready.isEmpty()) clubEmpty = true else clubMatches = true
        }
        Tile(Icons.Filled.EmojiEvents, s.playTournament, s.playTournamentHint, modifier = Modifier.weight(1f)) { c.friends.show() }
    }
    if (clubMatches) com.tennis.scoremanager.ui.ClubMatchesDialog(c, ready) { clubMatches = false }
    if (clubEmpty) androidx.compose.material3.AlertDialog(
        onDismissRequest = { clubEmpty = false },
        icon = { Icon(Icons.Filled.Business, null, tint = com.tennis.scoremanager.ui.LocalArea.current) },
        title = { Text(s.cmTitle) },
        text = { Text(s.cmEmptyText) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { clubEmpty = false }) { Text(s.ok) } },
    )
    // L'ultima partita finita, col risultato in grande: un tocco apre lo storico.
    val last = remember(history) { history.filter { it.state.winner != null }.maxByOrNull { it.record.endedAt ?: it.record.updatedAt } }
    if (last != null) {
        val names = remember(last.record.id, s) { com.tennis.scoremanager.data.Names(last.record.setup, s) }
        val w = last.state.winner!!
        val lang = c.options.collectAsState().value.lang
        val day = com.tennis.scoremanager.ui.shortDay(last.record.endedAt ?: last.record.updatedAt, lang.locale)
        com.tennis.scoremanager.ui.HeroCard(
            // I set dalla parte di chi ha vinto; un ritiro prima della fine lo dice sotto.
            label = s.heroLastMatch(day),
            value = if (last.state.sets.isEmpty()) com.tennis.scoremanager.data.Reports.resultLine(last.state, w, s) else com.tennis.scoremanager.data.Reports.scoreLine(last.state, w),
            detail = s.heroWinner(names.short(w), names.short(w.other)) + (last.state.retired?.let { " · " + (if (last.state.disqualified) s.ctDisqualified else s.ctRetired) } ?: ""),
            onClick = { c.openHistory() },
        )
    }
    // Senza la scheda Progressi (spenta in Cosa usi) lo storico, con le partite sospese, resta qui.
    if (historyHere) Entry(Icons.Filled.History, s.historyTitle, s.progressHistoryHint) { c.openHistory() }
    // Questo telefono come tabellone, come telecamera dell'arbitro o per riprendere da solo.
    SectionLabel(s.playThisPhone)
    Entry(Icons.Filled.Tv, s.displayMode, s.playAsBoardHint) { context.startActivity(Intent(context, DisplayActivity::class.java)) }
    if (PlayerFeature.VIDEO in pf) Entry(Icons.Filled.Videocam, s.playAsCamera, s.playAsCameraHint) { c.go(Screen.DEVICES) }
    if (PlayerFeature.VIDEO in pf) Entry(Icons.Filled.FiberManualRecord, s.videoRecord, s.videoRecordHint) { context.startActivity(Intent(context, CameraActivity::class.java)) }
    // TSM Arena: tennis sulla TV coi braccialetti come racchette (sta col tabellone: è un gioco sulla TV).
    if (PlayerFeature.BANDS in pf || PlayerFeature.TRAINING in pf) Entry(Icons.Filled.SportsEsports, s.arenaTitle, s.arenaHint) { c.openArena() }
}

/**
 * Un riquadro quadrato per due scelte affiancate (Partite del circolo, Torneo tra amici): icona nel colore dell'area,
 * titolo e una riga di spiegazione; [badge] = quante cose aspettano; [dim] = per ora non c'è niente.
 */
@Composable
private fun Tile(icon: ImageVector, title: String, hint: String, modifier: Modifier = Modifier, badge: Int = 0, dim: Boolean = false, onClick: () -> Unit) {
    val area = com.tennis.scoremanager.ui.LocalArea.current
    Column(
        modifier.fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(TsmColors.Surface).clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(if (dim) TsmColors.SurfaceHigh else area),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = if (dim) TsmColors.TextDim else com.tennis.scoremanager.ui.TsmColors.OnArea) }
            Spacer(Modifier.weight(1f))
            if (badge > 0) Text(
                "$badge", color = com.tennis.scoremanager.ui.TsmColors.OnArea, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(com.tennis.scoremanager.ui.TsmColors.AreaTodo).padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        Text(title, color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 19.sp)
        Text(hint, color = TsmColors.TextDim, fontSize = 12.sp, lineHeight = 15.sp)
    }
}

/**
 * In cima a Nuova partita: le partite sospese da riprendere e, con la pagina ancora vuota ([likeLast]), "Come
 * l'ultima volta" (stessi giocatori e regole, dritti al sorteggio). Stanno qui e non nella prima schermata: servono quando si sta per giocare.
 */
@Composable
internal fun SetupShortcuts(c: MatchController, likeLast: Boolean) {
    val s = LocalStrings.current
    val saved by c.saved.collectAsState()
    val history by c.history.collectAsState()
    LaunchedEffect(Unit) { c.refreshSaved(); c.refreshHistory() }
    ResumeEntries(c, club = null)
    if (likeLast) history.maxByOrNull { it.record.endedAt ?: it.record.updatedAt }?.takeIf { it.record.finished }?.let { last ->
        val su = last.record.setup
        if (Side.entries.all { PlayerStats.names(su, it).isNotEmpty() }) {
            val names = Side.entries.joinToString(" – ") { PlayerStats.names(su, it).joinToString(" / ") }
            Entry(Icons.Filled.Replay, s.playLikeLast(names), s.playLikeLastHint) { c.startLikeLast(last.record) }
        }
    }
}

/**
 * "Riprendi partita": una voce sola con quante sono le partite sospese, che apre l'elenco per scegliere quale
 * riprendere (il cestino accanto la elimina, con conferma). In Nuova partita tutte ([club] null), anche quelle di
 * tornei, squadre e sfide del circolo; in Allievi le altre ([club] false).
 */
@Composable
private fun ResumeEntries(c: MatchController, club: Boolean?) {
    val s = LocalStrings.current
    val saved by c.saved.collectAsState()
    LaunchedEffect(Unit) { c.refreshSaved() }
    val lang = c.options.collectAsState().value.lang
    val list = saved.filter { club == null || c.isClubRecord(it.id) == club }.sortedByDescending { it.updatedAt }
    var open by remember { mutableStateOf(false) }
    if (list.isNotEmpty()) {
        // Una voce sola: quante sono e l'ultima; un tocco apre l'elenco per scegliere quale riprendere.
        Entry(Icons.Filled.History, s.resumeMatch, s.historySuspended(list.size) + " · " + matchNames(list.first(), s)) { open = true }
    }
    if (open) androidx.compose.material3.AlertDialog(
        onDismissRequest = { open = false },
        icon = { Icon(Icons.Filled.History, null, tint = com.tennis.scoremanager.ui.LocalArea.current) },
        title = { Text(s.savedMatchesTitle) },
        text = {
            if (list.isEmpty()) Text(s.noSavedMatches)
            else androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list.size, key = { list[it].id }) { k ->
                    val rec = list[k]
                    SavedRow(rec, lang, onOpen = { open = false; c.resumeSaved(rec) }, onDelete = { c.deleteSaved(rec); if (list.size <= 1) open = false })
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { open = false }) { Text(s.back) } },
    )

}

/**
 * Il circolo di chi gioca (dopo l'invito della segreteria): le novità (bacheca, chat, annunci), prenotare un campo, le
 * proprie prenotazioni, Cerco compagno e la chat del circolo. Se il server non risponde la voce lo dice.
 */
@Composable
private fun BookingTab(c: MatchController) {
    val s = LocalStrings.current
    ClubNews(c)
    val accounts by c.book.bookingAccounts.collectAsState()
    val reach by c.book.bookingReach.collectAsState()
    val down = accounts.filter { reach[it.url] == false }
    val names = { l: List<com.tennis.scoremanager.data.BookingAccount> -> l.joinToString(", ") { it.club.ifBlank { it.url } } }
    // Server che non risponde: una riga sottile sopra, col tasto per riprovare; "Prenota un campo" resta com'è (dentro
    // si vedono comunque le proprie prenotazioni dall'ultimo controllo).
    if (down.isNotEmpty()) {
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        var checking by remember { mutableStateOf(false) }
        Row(
            Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .background(TsmColors.Orange.copy(alpha = 0.14f)).padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.CloudOff, null, tint = TsmColors.Orange, modifier = Modifier.size(20.dp))
            Text(
                if (down.size == accounts.size) s.pbOfflineShort else s.pbSomeOffline(names(down)),
                color = TsmColors.TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            )
            androidx.compose.material3.TextButton(enabled = !checking, onClick = {
                checking = true
                scope.launch { try { c.book.checkBookingServers() } finally { checking = false } }
            }) { Text(s.pbRetry, color = TsmColors.Orange, fontWeight = FontWeight.Bold) }
        }
    }
    Entry(Icons.Filled.CalendarMonth, s.pbTitle, s.pbEntryJoined(names(accounts)), main = true) { c.go(Screen.BOOK_COURT) }
    Entry(Icons.Filled.EventNote, s.pbMine, s.pbMineEntryHint) { c.book.bookTabRequest.value = 1; c.go(Screen.BOOK_COURT) }
    Entry(Icons.Filled.PersonSearch, s.pbSeekTitle, s.pbSeekEntryHint) { c.book.bookTabRequest.value = 2; c.go(Screen.BOOK_COURT) }
    // La chat del circolo, sempre a portata: l'ultimo messaggio e quanti da leggere.
    for (a in accounts.filter { it.joined }) {
        val title = listOfNotNull(s.pbClubChat, a.club.takeIf { accounts.size > 1 && it.isNotBlank() }).joinToString(" · ") +
            if (a.clubUnread > 0) " (${a.clubUnread})" else ""
        Entry(Icons.Filled.Forum, title, a.clubPreview.ifBlank { s.pbClubEntryHint }) { c.book.selectBooking(a.url); c.book.chatRequest.value = "club"; c.go(Screen.BOOK_COURT) }
    }
}

/** Tu: l'allenamento con la fascia e l'allenamento dei tuoi colpi (quello degli allievi è nel profilo Allenatore). */
@Composable
private fun TrainTab(c: MatchController) {
    val s = LocalStrings.current
    val pf by c.features.playerFeatures.collectAsState()
    // L'ultimo allenamento dei colpi, con la percentuale di colpi dentro in grande: un tocco apre le sue sessioni.
    val sessions by c.serveSessions.collectAsState()
    LaunchedEffect(Unit) { c.refreshServeSessions() }
    val lastSession = sessions.filter { it.student == null && com.tennis.scoremanager.data.ServeTraining.count(it.serves).pct != null }.maxByOrNull { it.startedAt }
    if (PlayerFeature.TRAINING in pf && lastSession != null) {
        val n = com.tennis.scoremanager.data.ServeTraining.count(lastSession.serves)
        val lang = c.options.collectAsState().value.lang
        val day = com.tennis.scoremanager.ui.shortDay(lastSession.startedAt, lang.locale)
        com.tennis.scoremanager.ui.HeroCard(
            label = s.heroLastTraining("${com.tennis.scoremanager.ui.strokeLabel(s, lastSession.stroke)} · $day"),
            value = s.heroInOf("${n.pct}%"), detail = s.serveCountLine(n.inPlay, n.total),
            onClick = { c.setTrainStudent(null); c.openStrokeSessions(lastSession.stroke) },
        )
    }
    if (PlayerFeature.HEART in pf) Entry(Icons.Filled.MonitorHeart, s.trainCardio, s.trainCardioHint, main = true) { c.workoutArea.openWorkouts() }
    // Servizio, dritto, rovescio e volée: avvio, sessioni salvate, clip e analisi del movimento.
    if (PlayerFeature.TRAINING in pf) ServeTrainingCard(c, coach = false)
    // La raccolta di esercizi illustrati (da aggiungere ai propri).
    Entry(Icons.AutoMirrored.Filled.MenuBook, s.dlTitle, s.dlHint) { c.go(Screen.DRILL_LIBRARY) }
}

@Composable
private fun ProgressTab(c: MatchController) {
    val s = LocalStrings.current
    // Col proprio nome (Altro › Tu) la voce mostra subito il proprio rating.
    val history by c.history.collectAsState()
    val me = c.me()?.name ?: c.storage.myName
    val mine = remember(history, me) {
        if (me.isBlank()) null else c.progress.ratingSports().firstOrNull()?.let { c.progress.ratingTable(it).player(c.myKey()) }
    }
    val pf by c.features.playerFeatures.collectAsState()
    // Il numero protagonista: il proprio rating, grande, con l'andamento; con meno di 5 partite in grigio, "in calcolo".
    if (PlayerFeature.PROGRESS in pf && mine != null) com.tennis.scoremanager.ui.HeroCard(
        label = "${s.ratingTitle} · $me", value = mine.rating.toString(),
        detail = if (mine.provisional) s.ratingCalc(com.tennis.scoremanager.data.Rating.PROVISIONAL - mine.matches)
        else listOfNotNull(
            s.ratingMatches(mine.matches, mine.wins),
            mine.history.size.takeIf { it >= 2 }?.let { s.ratingLast(com.tennis.scoremanager.ui.ratingDelta(mine.history[it - 1].second - mine.history[it - 2].second)) },
        ).joinToString(" · "),
        dim = mine.provisional, onClick = { c.progress.openProgress() },
    ) {
        if (!mine.provisional && mine.history.size >= 2) {
            com.tennis.scoremanager.ui.RatingTrend(mine.history.takeLast(12).map { it.second }, com.tennis.scoremanager.ui.LocalArea.current, 40.dp)
        }
    }
    else if (PlayerFeature.PROGRESS in pf) Entry(Icons.AutoMirrored.Filled.TrendingUp, "${s.ratingTitle} · ${s.progressTitle}", s.progressTrendHint, main = true) {
        c.progress.openProgress()
    }
    // La scheda progressi mandata dal proprio allenatore (valutazione, obiettivi, test, lezioni).
    com.tennis.scoremanager.ui.MyCoachSection(c)
    Entry(Icons.Filled.History, s.historyTitle, s.progressHistoryHint) { c.openHistory() }
    // Le partite riprese: capitoli, highlights e moviola stanno coi propri progressi.
    if (PlayerFeature.VIDEO in pf) Entry(Icons.Filled.VideoLibrary, s.videoLibrary, s.videoLibraryHint) { c.go(Screen.VIDEOS) }
    var year by remember { mutableStateOf(false) }
    Entry(Icons.Filled.CalendarMonth, s.yrTitle, s.yrHint) { year = true }
    if (year) com.tennis.scoremanager.ui.YearReviewDialog(c) { year = false }
    if (PlayerFeature.RACKETS in pf) Entry(com.tennis.scoremanager.ui.TsmIcons.Racket, s.racketMine, s.progressRacketsHint) { c.racketArea.openRackets() }
    // Allenamento dei tuoi colpi: per ogni colpo la percentuale di colpi dentro, sessione dopo sessione (quelli degli
    // allievi stanno nelle loro schede).
    val sessions by c.serveSessions.collectAsState()
    LaunchedEffect(Unit) { c.refreshServeSessions() }
    val ofTrainee = sessions.filter { it.student == null }
    val done = com.tennis.scoremanager.data.TrainedStroke.entries.filter { t -> ofTrainee.any { it.stroke == t } }
    // Qui solo il riassunto (l'ultima percentuale di ogni colpo): i grafici e le sessioni stanno in Allenati.
    if (done.isNotEmpty() && PlayerFeature.TRAINING in pf) {
        val line = done.joinToString(" · ") { t ->
            val last = ofTrainee.filter { it.stroke == t }.maxByOrNull { it.startedAt }
            val pct = last?.let { com.tennis.scoremanager.data.ServeTraining.count(it.serves).pct }
            com.tennis.scoremanager.ui.strokeLabel(s, t) + (pct?.let { " $it%" } ?: "")
        }
        val trainTab by c.activeRole.collectAsState()
        Entry(com.tennis.scoremanager.ui.TsmIcons.Strokes, s.progressStrokes, line) {
            if (HomeTab.TRAIN in trainTab.tabs) c.homeTab.value = HomeTab.TRAIN
            else { c.setTrainStudent(null); c.openStrokeSessions(done.first()) }
        }
    }
}

/**
 * Altro: prima le cose del profilo (chi gioca il suo profilo e i giocatori, la segreteria il circolo), poi quelle
 * dell'app, uguali per tutti: le impostazioni (lingua, voce, dispositivi, ruoli e funzioni, backup, versione) e l'aiuto.
 */
@Composable
private fun MoreTab(c: MatchController, role: com.tennis.scoremanager.Role, onTour: () -> Unit) {
    val s = LocalStrings.current
    when (role) {
        com.tennis.scoremanager.Role.CLUB -> ClubGroup(c)
        // Tu e Allenatore: il tuo nome (va sui report dell'allenatore), il database dei giocatori e l'invito del circolo.
        com.tennis.scoremanager.Role.PLAYER, com.tennis.scoremanager.Role.COACH -> {
            var profile by remember { mutableStateOf(false) }
            val players by c.players.collectAsState()
            val mine = remember(players) { c.me() }
            val me = mine?.name ?: c.storage.myName
            // Col tuo giocatore si apre la tua scheda; senza, si sceglie chi sei.
            Entry(Icons.Filled.Person, if (me.isBlank()) s.moreProfile else "${s.moreProfile}: $me", s.moreProfileHint) {
                if (mine != null) c.openStudent(mine.id) else profile = true
            }
            if (profile) com.tennis.scoremanager.ui.ProfileDialog(c) { profile = false }
            Entry(Icons.Filled.Groups, s.playersTitle, s.playersHint) { c.openPlayers() }
            // L'allenatore dal computer di casa: schede, ricevute, registro, da stampare.
            if (role == com.tennis.scoremanager.Role.COACH) Entry(Icons.Filled.Computer, s.ccDeskTitle, s.ccDeskHint) { c.go(Screen.DESK) }
            // L'allenatore non ha Progressi: le racchette (sue e degli allievi) stanno qui.
            if (role == com.tennis.scoremanager.Role.COACH && PlayerFeature.RACKETS in c.features.playerFeatures.collectAsState().value) {
                Entry(com.tennis.scoremanager.ui.TsmIcons.Racket, s.racketMine, s.progressRacketsHint) { c.racketArea.openRackets() }
            }
            // Prima di entrare in un circolo: da qui si usa l'invito (poi c'è la scheda Circolo).
            val bookingAccounts by c.book.bookingAccounts.collectAsState()
            if (bookingAccounts.isEmpty()) Entry(Icons.Filled.CalendarMonth, s.pbHaveInvite, s.pbHaveInviteHint) { c.go(Screen.BOOK_COURT) }
        }
    }
    Entry(Icons.Filled.Settings, s.settingsTitle, s.settingsHint) { c.go(Screen.SETTINGS) }
    SectionLabel(s.moreGroupHelp)
    Entry(Icons.AutoMirrored.Filled.Help, s.moreHelp, s.moreHelpHint) { c.go(Screen.HELP) }
    Entry(Icons.Filled.School, s.moreTour, s.moreTourHint) { onTour() }
}

/** Altro del Circolo: il circolo e i suoi strumenti, nome, server, segreteria da PC, backup (campi e orari nel Planning). */
@Composable
private fun ClubGroup(c: MatchController) {
    val s = LocalStrings.current
    val f by c.clubFeatures.collectAsState()
    val courts by c.planning.clubCourts.collectAsState()
    var edit by remember { mutableStateOf(false) }
    var manage by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf(false) }
    var backup by remember { mutableStateOf(false) }
    SectionLabel(s.moreGroupClub)
    Entry(Icons.Filled.Business, c.storage.clubName.ifBlank { s.clubNoName }, s.clubNameHint) { edit = true }
    // Campi, orari e prezzi stanno nel Planning; senza Planning i campi (per tornei e Nuova partita) si scrivono qui.
    if (ClubFeature.PLANNING !in f) Entry(com.tennis.scoremanager.ui.TsmIcons.Court, s.crtTitle, if (courts.isEmpty()) s.clubNoCourts else courts.joinToString(" · ")) { manage = true }
    if (ClubFeature.SERVER in f) {
        val srv by c.clubServer.collectAsState()
        Entry(Icons.Filled.Cloud, s.srvTitle, if (srv.paired) s.srvConnected(srv.club.ifBlank { srv.url }) else s.srvButtonHint) { server = true }
    }
    if (ClubFeature.DESK in f) Entry(Icons.Filled.Computer, s.deskTitle, s.deskHint) { c.go(Screen.DESK) }
    Entry(Icons.Filled.Backup, s.obTitle, s.obHint) { backup = true }
    if (edit) com.tennis.scoremanager.ui.ClubDialog(c) { edit = false }
    if (manage) CourtsManageDialog(c) { manage = false }
    if (server) ClubServerDialog(c) { server = false }
    if (backup) com.tennis.scoremanager.ui.OfficeBackupDialog(c) { backup = false }
}

/** Una domanda alla volta: il giocatore arrivato è uno dei nostri con quel nome, o un'altra persona? */
@Composable
private fun PlayerQuestionDialog(c: MatchController, q: com.tennis.scoremanager.data.Players.Question) {
    val s = LocalStrings.current
    androidx.compose.material3.AlertDialog(
        onDismissRequest = {},
        title = { Text(s.questionTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.questionText(q.name))
                for (id in q.candidates) {
                    val p = c.playerById(id) ?: continue
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(TsmColors.SurfaceHigh).clickable { c.playersArea.answerPlayerQuestion(q, p.id) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        com.tennis.scoremanager.ui.PlayerAvatar(c, p.name, TsmColors.Ball, 32.dp)
                        Text(" " + s.questionYes(p.name) + (c.playersArea.playerHint(p)?.let { " · $it" } ?: ""), color = TsmColors.TextMain, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { c.playersArea.answerPlayerQuestion(q, null) }) { Text(s.questionNo) } },
    )
}

/**
 * Le novità dai circoli in cui si è entrati: gli annunci di Cerco compagno degli altri non ancora letti, i più
 * vicini prima. Con più circoli, ogni riga dice di quale. Restano finché non si leggono (✓) o si aprono.
 */
@Composable
private fun ClubNews(c: MatchController) {
    val s = LocalStrings.current
    val accounts by c.book.bookingAccounts.collectAsState()
    val many = accounts.size > 1
    val news = accounts.flatMap { a -> a.unreadSeeks.map { a to it } }.sortedWith(compareBy({ it.second.date }, { it.second.fromMin }))
    // Le chat con messaggi nuovi: la bacheca del circolo e quelle degli annunci in cui si è.
    // Nell'elenco restano le chat degli annunci; bacheca, chat del circolo e private hanno la loro striscia.
    val chats = accounts.flatMap { a -> a.chatNews.filterKeys { it.startsWith("s-") }.map { (room, title) -> Triple(a, room, title) } }
    LaunchedEffect(Unit) { c.book.refreshClubNews() }
    // La bacheca ha la sua striscia, in cima, col numero degli avvisi da leggere: si tocca e si apre.
    for (a in accounts.filter { it.boardUnread > 0 }) {
        BoardBanner(listOfNotNull(a.club.takeIf { many && it.isNotBlank() }, s.pbBoardUnread(a.boardUnread)).joinToString(" · ")) {
            c.book.selectBooking(a.url); c.book.chatRequest.value = "board"; c.go(Screen.BOOK_COURT)
        }
    }
    for (a in accounts) {
        val where = a.club.takeIf { many && it.isNotBlank() }
        if (a.clubUnread > 0) BoardBanner(listOfNotNull(where, s.pbClubUnread(a.clubUnread)).joinToString(" · "), Icons.Filled.Forum) {
            c.book.selectBooking(a.url); c.book.chatRequest.value = "club"; c.go(Screen.BOOK_COURT)
        }
        for ((room, name) in a.chatNews.filterKeys { it.startsWith("d-") }) BoardBanner(listOfNotNull(where, s.pbDmFrom(name)).joinToString(" · "), Icons.Filled.Mail) {
            c.book.selectBooking(a.url); c.book.chatRequest.value = room; c.go(Screen.BOOK_COURT)
        }
    }
    if (news.isEmpty() && chats.isEmpty()) return
    androidx.compose.foundation.layout.Column(
        Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp)).background(TsmColors.Surface).padding(14.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
    ) {
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.NotificationsActive, null, tint = TsmColors.Ball)
            Text(s.pbNewsTitle(news.size + chats.size), color = TsmColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
        }
        Text(s.pbNewsHint, color = TsmColors.TextDim, fontSize = 12.sp)
        for ((a, room, title) in chats) {
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(TsmColors.SurfaceHigh)
                    .clickable { c.book.selectBooking(a.url); if (room.startsWith("s-")) c.book.bookTabRequest.value = 2 else c.book.chatRequest.value = room; c.go(Screen.BOOK_COURT) }.padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.layout.Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                    Text(if (room == "board") s.pbBoardTitle else s.pbChatNew, color = TsmColors.Ball, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(listOfNotNull(a.club.takeIf { many && it.isNotBlank() }, title.ifBlank { null }).joinToString(" · ").ifBlank { s.pbBoardRead }, color = TsmColors.TextMain, fontSize = 14.sp)
                }
                androidx.compose.material3.IconButton(onClick = { c.book.markChatRead(a.url, room, System.currentTimeMillis()) }) { Icon(Icons.Filled.Check, s.tdNewsRead, tint = TsmColors.TextDim) }
            }
        }
        for ((a, k) in news.take(6)) {
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(TsmColors.SurfaceHigh)
                    .clickable { c.book.openSeekNews(a.url, k.id) }.padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.layout.Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                    Text(s.pbSeekTitle, color = TsmColors.Ball, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(c.book.seekLine(k, if (many) a.club.ifBlank { null } else null), color = TsmColors.TextMain, fontSize = 14.sp)
                }
                androidx.compose.material3.IconButton(onClick = { c.book.readSeeks(a.url, listOf(k.id)) }) { Icon(Icons.Filled.Check, s.tdNewsRead, tint = TsmColors.TextDim) }
            }
        }
        if (news.size + chats.size > 1) androidx.compose.material3.TextButton(onClick = {
            accounts.forEach { a -> c.book.readSeeks(a.url); a.chatNews.keys.forEach { c.book.markChatRead(a.url, it, System.currentTimeMillis()) } }
        }) { Text(s.tdNewsReadAll) }
    }
}

