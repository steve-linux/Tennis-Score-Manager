// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.tennis.scoremanager.MatchController
import com.tennis.scoremanager.data.IcsCalendar
import java.io.File

/**
 * Manda [events] al calendario del telefono come file .ics: si sceglie se aprirlo (Samsung e altri lo importano
 * subito) o mandarlo (Google Calendar via Drive o email, Outlook…). Senza eventi lo dice e basta.
 */
fun shareCalendar(context: Context, c: MatchController, name: String, events: List<IcsCalendar.Event>) {
    val s = stringsFor(c.options.value.lang)
    if (events.isEmpty()) {
        Toast.makeText(context, s.icsNone, Toast.LENGTH_SHORT).show()
        return
    }
    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val file = File(dir, name.replace(Regex("[^\\p{L}\\p{N}]+"), "-").trim('-') + ".ics")
    file.writeText(IcsCalendar.build(events, name))
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    // Una scelta sola con tutte e due le strade: le app che aprono il file (i calendari che lo importano) e quelle a
    // cui mandarlo (Google Calendar via Drive o email, Outlook…).
    val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "text/calendar").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val send = Intent(Intent.ACTION_SEND).setType("text/calendar").putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_SUBJECT, name).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        .also { it.clipData = android.content.ClipData.newRawUri("", uri) }
    val chooser = Intent.createChooser(send, s.icsAdd).putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(view))
    runCatching { context.startActivity(chooser) }
}
