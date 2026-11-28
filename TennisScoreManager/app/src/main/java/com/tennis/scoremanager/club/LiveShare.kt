// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.club

import com.tennis.scoremanager.data.BookingAccount
import com.tennis.scoremanager.data.ClubServerClient
import com.tennis.scoremanager.data.ClubServerError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * La partita in diretta sul server del circolo: lo stato del tabellone (lo stesso JSON della TV, senza foto né video)
 * va al server al massimo una volta al secondo; il server dà il codice della pagina /live/CODICE/, che chiunque abbia il
 * link apre nel browser. Serve essere entrati in un circolo col server TSM ([account]).
 */
class LiveShare(
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    private val account: () -> BookingAccount,
) {
    /** Il codice della pagina (null = non ancora, o diretta spenta) e l'ultimo errore (null = tutto bene). */
    val code = MutableStateFlow<String?>(null)
    val error = MutableStateFlow<String?>(null)

    @Volatile private var pending: String? = null
    private var job: Job? = null

    /** Il link da mandare: l'indirizzo del server del circolo così come lo usa l'app, più /live/CODICE/. */
    fun link(): String? = code.value?.let { c -> account().url.trimEnd('/').takeIf { it.isNotBlank() }?.let { "$it/live/$c/" } }

    /** Lo stato nuovo: parte subito se non si è mandato niente nell'ultimo secondo, altrimenti appena si può (l'ultimo vince). */
    fun offer(state: String) {
        val a = account()
        if (!a.joined) return
        pending = state
        if (job?.isActive == true) return
        job = scope.launch(io) {
            while (true) {
                val s = pending ?: break
                pending = null
                try {
                    code.value = ClubServerClient(a.url, a.token).live(s).code
                    error.value = null
                } catch (e: ClubServerError) {
                    error.value = e.code
                }
                delay(1_000)
            }
        }
    }

    /** Diretta spenta: la pagina non mostra più niente. */
    fun stop() {
        val a = account()
        pending = null
        job?.cancel()
        code.value = null
        error.value = null
        if (a.joined) scope.launch(io) { runCatching { ClubServerClient(a.url, a.token).liveStop() } }
    }
}
