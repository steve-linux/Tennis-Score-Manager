// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.server

import com.tennis.scoremanager.data.ClubSync
import com.tennis.scoremanager.data.CourtSettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import java.nio.file.Files

/** La partita in diretta: chi segna manda lo stato del tabellone, chi ha il codice lo legge senza chiave. */
class LiveApiTest {
    private var now = 1_796_000_000_000L
    private lateinit var store: Store
    private lateinit var api: Api
    private lateinit var admin: String

    private fun call(method: String, path: String, body: String = "", token: String? = null) = api.handle(Req(method, "/api/v1$path", body = body, token = token, ip = "1.1.1.1"))
    private fun field(j: String, k: String) = Json.parseToJsonElement(j).jsonObject[k]!!.jsonPrimitive.content

    private fun player(id: String, name: String): String {
        val code = field(call("POST", "/admin/invites", """{"player":"$id","name":"$name"}""", admin).body, "code")
        return field(call("POST", "/claim", """{"code":"$code"}""").body, "token")
    }

    private fun send(t: String, state: String) = call("POST", "/live", Json.encodeToString(com.tennis.scoremanager.data.SrvLiveIn.serializer(), com.tennis.scoremanager.data.SrvLiveIn(state)), t)

    @Before fun setUp() {
        store = Store(Files.createTempDirectory("tsm-live").toFile()) { now }
        api = Api(store, Limiter { now }, async = false)
        admin = field(call("POST", "/admin/pair", """{"code":"${store.ensureSetupCode()}"}""").body, "token")
        call("PUT", "/admin/sync", Json.encodeToString(ClubSync.serializer(), ClubSync(club = "TC Prova", courts = listOf("Campo 1"), settings = CourtSettings())), admin)
    }

    @Test fun sendReadAndStop() {
        val mario = player("p1", "Mario")
        val code = field(send(mario, """{"phase":"play","points":["15","0"]}""").body, "code")
        // Lo stesso giocatore tiene lo stesso codice: il link mandato prima continua a valere.
        now += 4_000
        assertEquals(code, field(send(mario, """{"phase":"play","points":["30","0"]}""").body, "code"))
        now += 1_500
        val read = call("GET", "/live/$code")
        assertEquals(200, read.status)
        assertEquals("1500", field(read.body, "ageMs"))
        assertEquals("play", field(read.body, "phase"))
        // Un altro giocatore ha un'altra diretta.
        assertNotEquals(code, field(send(player("p2", "Luca"), """{"phase":"ready"}""").body, "code"))
        // Finita: la pagina non trova più niente.
        call("DELETE", "/live", token = mario)
        assertEquals(404, call("GET", "/live/$code").status)
    }

    @Test fun withoutKeyOrWithJunkNothingIsStored() {
        assertEquals(401, send("chiave-falsa", """{"phase":"play"}""").status)
        assertEquals(400, send(player("p1", "Mario"), "non è json").status)
        assertEquals(404, call("GET", "/live/abcdefgh").status)
    }

    @Test fun oldLivesExpire() {
        val code = field(send(player("p1", "Mario"), """{"phase":"play"}""").body, "code")
        now += LIVE_KEEP_MS + 1
        assertEquals(404, call("GET", "/live/$code").status)
    }
}
