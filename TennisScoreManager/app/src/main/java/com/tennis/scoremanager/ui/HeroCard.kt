// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Il numero protagonista in cima a una scheda (il rating, il risultato dell'ultima partita, la percentuale
 * dell'ultimo allenamento): grande, nel colore dell'area, con una riga sopra che dice cos'è e una sotto col dettaglio.
 * [dim] = numero ancora poco affidabile (il rating con meno di 5 partite): più piccolo e grigio.
 */
@Composable
fun HeroCard(
    label: String,
    value: String,
    detail: String?,
    dim: Boolean = false,
    onClick: () -> Unit,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val area = LocalArea.current
    Surface(
        onClick = onClick, shape = RoundedCornerShape(20.dp), color = TsmColors.Surface,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = TsmColors.TextDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TsmColors.TextDim)
            }
            Text(
                value, color = if (dim) TsmColors.TextDim else area, fontWeight = FontWeight.Black,
                fontSize = if (dim) 30.sp else 42.sp, lineHeight = if (dim) 34.sp else 46.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            detail?.let { Text(it, color = TsmColors.TextMain, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            extra?.invoke(this)
        }
    }
}

/** "27 nov" (con l'anno solo se non è quest'anno), nella lingua dell'app. */
fun shortDay(t: Long, locale: java.util.Locale): String {
    val year = java.util.Calendar.getInstance().apply { timeInMillis = t }.get(java.util.Calendar.YEAR)
    val thisYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, if (year == thisYear) "dMMM" else "dMMMyyyy")
    return java.text.SimpleDateFormat(pattern, locale).format(java.util.Date(t))
}
