// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.tennis.scoremanager.MainActivity
import com.tennis.scoremanager.R
import com.tennis.scoremanager.data.Coaching
import com.tennis.scoremanager.data.Notices
import com.tennis.scoremanager.data.Reports
import com.tennis.scoremanager.data.SeenBooking
import com.tennis.scoremanager.data.Storage
import com.tennis.scoremanager.service.RemindersJob
import com.tennis.scoremanager.ui.stringsFor

/**
 * Il widget della schermata Home: l'impegno in corso o il prossimo (la lezione dell'allenatore o la prossima
 * prenotazione del campo) e il tasto "Nuova partita". Si aggiorna ogni mezz'ora e ogni volta che si lascia l'app.
 */
class TsmWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = update(context)

    companion object {
        /** La prenotazione da mostrare: quella in corso (finché non finisce), altrimenti la prima che deve cominciare. */
        fun nextBooking(all: List<SeenBooking>, now: Long): SeenBooking? =
            all.filter { it.start > now || it.end > now }.minByOrNull { it.start }

        fun update(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TsmWidget::class.java))
            if (ids.isEmpty()) return
            val storage = Storage(context)
            val lang = storage.options.lang
            val s = stringsFor(lang)
            val now = System.currentTimeMillis()
            fun at(t: Long) = "${Notices.day(t, lang)}, ${Reports.time(t, lang)}"
            // La lezione più vicina e la prenotazione più vicina: si mostra quella che viene prima.
            val lesson = Coaching.upcoming(storage.loadCoachBook().lessons, now).firstOrNull()
            val booking = nextBooking(storage.loadBookingAccounts().flatMap { it.mine?.values.orEmpty() }, now)
            val (text, target) = when {
                lesson != null && (booking == null || lesson.start <= booking.start) ->
                    listOfNotNull(at(lesson.start), lesson.place.ifBlank { null }).joinToString(" · ")
                        .let { if (lesson.start <= now) s.widgetLessonNow(it) else s.widgetLesson(it) } to "lessons"
                booking != null -> (if (booking.start <= now) s.widgetBookingNow(booking.label) else s.widgetBooking(booking.label)) to "book"
                else -> s.widgetNone to null
            }
            fun open(code: Int, what: String?): PendingIntent = PendingIntent.getActivity(
                context, code,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .apply { what?.let { putExtra(RemindersJob.EXTRA_TARGET, it) } },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val views = RemoteViews(context.packageName, R.layout.widget_tsm).apply {
                setTextViewText(R.id.widget_next, text)
                setTextViewText(R.id.widget_new, s.newMatch)
                setOnClickPendingIntent(R.id.widget_root, open(7401, target))
                setOnClickPendingIntent(R.id.widget_new, open(7402, "new_match"))
            }
            manager.updateAppWidget(ids, views)
        }
    }
}
