// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.Screen

/** Il nome di una schermata per l'elenco delle funzioni usate; null = non la si mostra. */
fun screenLabel(s: Strings, screen: Screen): String? = when (screen) {
    Screen.SETUP -> s.newMatch
    Screen.HISTORY -> s.historyTitle
    Screen.TOURNAMENT -> s.playTournament
    Screen.WORKOUT -> s.workoutTitle
    Screen.PROGRESS -> s.progressTitle
    Screen.VIDEOS -> s.videoLibrary
    Screen.RACKETS -> s.racketTitle
    Screen.DEVICES -> s.moreDevices
    Screen.VOICE -> s.moreVoice
    Screen.STROKE_SESSIONS -> s.strokeTrainingTitle
    Screen.HELP -> s.moreHelp
    Screen.STUDENTS, Screen.STUDENT -> s.studentsTitle
    Screen.LESSONS -> s.coAgenda
    Screen.PLAYERS -> s.playersTitle
    Screen.DATA -> s.dataTitle
    Screen.SETTINGS -> s.settingsTitle
    Screen.DRILLS -> s.drillsTitle
    Screen.MEMBERS -> s.membersTitle
    Screen.PAYMENTS -> s.paymentsTitle
    Screen.CLUB_TOURNAMENTS, Screen.CLUB_TOURNAMENT -> s.ctTitle
    Screen.COURTS_PLAN -> s.tabPlanning
    Screen.SCHOOL, Screen.COURSE -> s.scTitle
    Screen.TEAMS, Screen.TEAM, Screen.FIXTURE -> s.tmTitle
    Screen.BOOK_COURT -> s.pbTitle
    Screen.COURT_STATS -> s.stTitle
    Screen.LADDERS, Screen.LADDER -> s.ldTitle
    Screen.DESK -> s.deskTitle
    Screen.ARENA -> s.arenaTitle
    Screen.DRILL_LIBRARY -> s.dlTitle
    else -> null
}

/** Impostazioni › Informazioni: le cinque funzioni aperte più spesso, contate solo su questo telefono. */
@Composable
fun FeatureUsesSection(c: MatchController) {
    val s = LocalStrings.current
    var uses by remember { mutableStateOf(c.storage.featureUses()) }
    // Più schermate con lo stesso nome (l'elenco dei tornei e un torneo) contano insieme.
    val rows = uses.entries.mapNotNull { (k, n) -> runCatching { Screen.valueOf(k) }.getOrNull()?.let { screenLabel(s, it) }?.let { it to n } }
        .groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }.entries.sortedByDescending { it.value }.take(5)
    Text(s.usesTitle, color = TsmColors.TextMain, fontSize = 15.sp)
    Text(s.usesHint, color = TsmColors.TextDim, fontSize = 13.sp)
    if (rows.isEmpty()) Text(s.usesNone, color = TsmColors.TextDim, fontSize = 13.sp)
    for ((label, n) in rows) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TsmColors.TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(s.usesTimes(n), color = TsmColors.TextDim, fontSize = 14.sp)
    }
    if (rows.isNotEmpty()) TextButton(onClick = { c.storage.resetUses(); uses = emptyMap() }) { Text(s.usesReset, color = TsmColors.Ball) }
}
