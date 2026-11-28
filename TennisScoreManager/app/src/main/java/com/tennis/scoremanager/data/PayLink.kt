// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

/**
 * Il link per pagare scritto dalla segreteria nelle informazioni di pagamento ("PayPal: paypal.me/tcprova", un link
 * di Satispay o della banca): se c'è, il giocatore ha il tasto Paga accanto alle sue prenotazioni. Niente incasso
 * automatico: il link si apre e si paga lì.
 */
object PayLink {
    private val URL = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val PAYPAL = Regex("""(?<![\w.])(?:www\.)?paypal\.me/[\w.-]+""", RegexOption.IGNORE_CASE)

    /** Il primo link (con https davanti se manca); null se non ce n'è. */
    fun find(payInfo: String): String? {
        URL.find(payInfo)?.let { return it.value.trimEnd('.', ',', ';', ')') }
        PAYPAL.find(payInfo)?.let { return "https://" + it.value.trimEnd('.', ',', ';', ')') }
        return null
    }

    /** Per PayPal.me si può aggiungere l'importo in fondo (paypal.me/nome/12.50EUR): così il giocatore non lo scrive. */
    fun withAmount(link: String, cents: Int): String =
        if (cents > 0 && Regex("""^https://(?:www\.)?paypal\.me/[\w.-]+/?$""", RegexOption.IGNORE_CASE).matches(link))
            link.trimEnd('/') + "/" + "%d.%02dEUR".format(java.util.Locale.ROOT, cents / 100, cents % 100)
        else link
}
