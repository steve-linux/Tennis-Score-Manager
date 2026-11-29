// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import java.util.UUID

/**
 * Lo stesso protocollo dei braccialetti TSM (vedi ble/BandProtocol.kt nell'app e TSM_Band.ino): l'orologio è un
 * braccialetto. Eventi all'app su EVENT come [tipo, sequenza] (senza id di accensione: l'app non chiede conferme);
 * dall'app su DISPLAY il testo "P|mio|avversario|servizio|intestazione", "G|...", "M|...", che qui si mostra.
 */
object WatchProtocol {
    val SERVICE: UUID = UUID.fromString("7a1e0001-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val EVENT: UUID = UUID.fromString("7a1e0002-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val DISPLAY: UUID = UUID.fromString("7a1e0003-5c3b-4f6e-9d2a-3e7b1c9a0f10")
    val BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    val BATTERY_LEVEL: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    val CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    const val EVT_POINT = 1
    const val EVT_UNDO = 2
    const val EVT_POWER_OFF = 3
    const val OFF_KEY = 0

    fun event(type: Int, seq: Int, extra: Int? = null): ByteArray =
        if (extra == null) byteArrayOf(type.toByte(), seq.toByte()) else byteArrayOf(type.toByte(), seq.toByte(), extra.toByte())

    /** Cosa mostrare: [big] il punteggio grande, [line] la riga sotto, [serving] = serve chi ha l'orologio. */
    data class Screen(val big: String, val line: String, val serving: Boolean? = null, val seconds: Int = 0)

    fun parse(text: String): Screen? {
        val f = text.split('|')
        return when (f.firstOrNull()) {
            "P" -> if (f.size >= 5) Screen("${f[1]}  ${f[2]}", f[4], serving = when (f[3]) { "1" -> true; "2" -> false; else -> null }) else null
            "G" -> if (f.size >= 6) Screen("${f[1]}-${f[2]}", "SET ${f[3]}-${f[4]} · ${f[5]}".trim(' ', '·')) else null
            "M", "I" -> if (f.size >= 3) Screen(f[1], f[2], seconds = f.getOrNull(3)?.toIntOrNull() ?: 3) else null
            "O" -> Screen(f.getOrElse(1) { "" }, f.getOrElse(2) { "" })
            else -> null  // H, K, C, U, X, A: per i braccialetti veri, qui non servono
        }
    }
}
