// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.server

import com.tennis.scoremanager.data.BookingRules
import com.tennis.scoremanager.data.Cell
import com.tennis.scoremanager.data.ClubSync
import com.tennis.scoremanager.data.SrvMail
import com.tennis.scoremanager.data.SrvMailIn
import com.tennis.scoremanager.data.CourtInfo
import com.tennis.scoremanager.data.CourtOnline
import com.tennis.scoremanager.data.OnlineBooking
import com.tennis.scoremanager.data.SrvAdmin
import com.tennis.scoremanager.data.SrvBackup
import com.tennis.scoremanager.data.SrvBackupData
import kotlinx.serialization.builtins.ListSerializer
import com.tennis.scoremanager.data.SrvBookIn
import com.tennis.scoremanager.data.SrvDay
import com.tennis.scoremanager.data.SrvMe
import com.tennis.scoremanager.data.SrvMyBooking
import com.tennis.scoremanager.data.SrvQuote
import com.tennis.scoremanager.data.SrvCode
import com.tennis.scoremanager.data.SrvError
import com.tennis.scoremanager.data.SrvInfo
import com.tennis.scoremanager.data.SrvInvite
import com.tennis.scoremanager.data.SrvInviteIn
import com.tennis.scoremanager.data.SrvOk
import com.tennis.scoremanager.data.SrvPlayer
import com.tennis.scoremanager.data.SrvPushKey
import com.tennis.scoremanager.data.Seek
import com.tennis.scoremanager.data.SeekPlayer
import com.tennis.scoremanager.data.Seeks
import com.tennis.scoremanager.data.SrvSeek
import com.tennis.scoremanager.data.SrvSeekIn
import com.tennis.scoremanager.data.SrvWait
import com.tennis.scoremanager.data.SrvWaitIn
import com.tennis.scoremanager.data.Wait
import com.tennis.scoremanager.data.WaitProblem
import com.tennis.scoremanager.data.SrvChatIn
import com.tennis.scoremanager.data.SrvChatMsg
import com.tennis.scoremanager.data.SrvChatRoom
import com.tennis.scoremanager.data.CHAT_EDIT_MINUTES
import com.tennis.scoremanager.data.SrvPerson
import com.tennis.scoremanager.data.SrvBlockIn
import com.tennis.scoremanager.data.SrvPinIn
import com.tennis.scoremanager.data.SrvPrefsIn
import com.tennis.scoremanager.data.SrvPushSub
import com.tennis.scoremanager.data.SrvToken
import com.tennis.scoremanager.data.SrvTunnel
import com.tennis.scoremanager.data.SrvTunnelIn
import com.tennis.scoremanager.data.SrvLive
import com.tennis.scoremanager.data.SrvLiveIn
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val API_VERSION = 1
/** PIN sbagliati di fila prima di aspettare un quarto d'ora, e in tutto prima che il PIN non valga più. */
/** Quanti giorni restano i messaggi, quanto è lungo un messaggio, quanti se ne scrivono in dieci minuti. */
/** Il testo di un messaggio eliminato, per chi legge. */
const val DELETED_MARK = "🚫"
const val CHAT_DAYS = 30
const val CHAT_MAX = 500
const val CHAT_BURST = 30
const val PIN_TRIES = 5
const val PIN_MAX = 20
/** La diretta: stato al massimo di 64 kB, dimenticata dopo 3 ore senza aggiornamenti. */
const val LIVE_MAX = 64 * 1024
const val LIVE_KEEP_MS = 3 * 3_600_000L

/** Una risposta: codice HTTP e corpo JSON. */
data class Resp(val status: Int, val body: String)

/** Una richiesta già letta: metodo, percorso, parametri, corpo, chiave (Authorization: Bearer) e indirizzo. */
data class Req(
    val method: String, val path: String, val query: Map<String, String> = emptyMap(), val body: String = "", val token: String? = null, val ip: String = "",
    /** Arrivata da internet, attraverso Caddy (HTTPS), e non dalla rete del circolo. */
    val viaProxy: Boolean = false,
)

class ApiError(val status: Int, val code: String) : Exception(code)

/** Manda una notifica push e restituisce il codice HTTP del servizio push. */
fun interface Pusher { fun send(vapid: WebPush.Vapid, sub: PushSub, payload: String, ttlSeconds: Int): Int }

/** Il contatto nelle notifiche (richiesto da Apple): un indirizzo https o mailto. */
val PUSH_SUBJECT: String = System.getenv("TSM_PUSH_CONTACT") ?: "https://github.com/steve-linux/Tennis-Score-Manager"

/**
 * Le chiamate del server, /api/v1/…: la segreteria si abbina col codice di setup, manda il planning e crea gli
 * inviti; i giocatori usano l'invito, guardano i giorni e prenotano o disdicono.
 */
class Api(
    private val store: Store, private val limiter: Limiter = Limiter(),
    /** Abbinare la segreteria anche da internet (TSM_PAIR_REMOTE=1); di solito solo dalla rete del circolo. */
    private val pairRemote: Boolean = System.getenv("TSM_PAIR_REMOTE") == "1",
    /** Chi manda le notifiche push (nei test, uno finto che le conta). */
    private val pusher: Pusher = Pusher { v, sub, payload, ttl -> WebPush.send(v, PUSH_SUBJECT, sub, payload, ttl) },
    /** Le notifiche partono in un filo a parte, per non far aspettare chi prenota (nei test, subito). */
    private val async: Boolean = true,
    /** Il tunnel da internet (nei test, file temporanei). */
    private val tunnel: Tunnel? = null,
) {
    private val sender = java.util.concurrent.Executors.newSingleThreadExecutor { r -> Thread(r, "push").apply { isDaemon = true } }
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }

    private fun <T> ok(ser: KSerializer<T>, v: T, status: Int = 200) = Resp(status, json.encodeToString(ser, v))
    private fun <T> read(ser: KSerializer<T>, r: Req): T =
        try { json.decodeFromString(ser, r.body) } catch (_: Exception) { throw ApiError(400, "BAD_REQUEST") }

    fun handle(r: Req): Resp = try {
        route(r)
    } catch (e: ApiError) {
        Resp(e.status, json.encodeToString(SrvError.serializer(), SrvError(e.code)))
    }

    private fun route(r: Req): Resp {
        val p = r.path.removePrefix("/api/v1").trimEnd('/').split('/').filter { it.isNotEmpty() }
        return when {
            r.method == "GET" && p == listOf("info") -> info()
            r.method == "POST" && p == listOf("admin", "pair") -> pair(r)
            r.method == "PUT" && p == listOf("admin", "sync") -> { admin(r); sync(r) }
            r.method == "GET" && p == listOf("admin", "state") -> { admin(r); adminState() }
            r.method == "GET" && p == listOf("admin", "tunnel") -> { admin(r); ok(SrvTunnel.serializer(), tunnel?.read() ?: SrvTunnel()) }
            r.method == "POST" && p == listOf("admin", "tunnel") -> { admin(r); setTunnel(r) }
            r.method == "POST" && p == listOf("admin", "invites") -> { admin(r); invite(r) }
            r.method == "DELETE" && p.size == 3 && p[0] == "admin" && p[1] == "bookings" -> { admin(r); adminCancel(p[2]) }
            r.method == "DELETE" && p.size == 3 && p[0] == "admin" && p[1] == "players" -> { admin(r); removePlayer(p[2]) }
            r.method == "POST" && p == listOf("admin", "backups") -> { admin(r); putBackup(r) }
            r.method == "GET" && p == listOf("admin", "backups") -> { admin(r); ok(ListSerializer(SrvBackup.serializer()), backups()) }
            r.method == "GET" && p == listOf("admin", "backup") -> { admin(r); getBackup(r.query["name"].orEmpty()) }
            r.method == "DELETE" && p.size == 3 && p[0] == "admin" && p[1] == "waits" -> { admin(r); adminRemove { s -> s.copy(waits = s.waits.filter { it.id != p[2] }) } }
            r.method == "DELETE" && p.size == 3 && p[0] == "admin" && p[1] == "seeks" -> { admin(r); adminRemove { s -> s.copy(seeks = s.seeks.filter { it.id != p[2] }) } }
            r.method == "DELETE" && p.size == 4 && p[0] == "admin" && p[1] == "players" && p[3] == "pin" -> { admin(r); resetPin(p[2]) }
            r.method == "POST" && p == listOf("claim") -> claim(r)
            r.method == "POST" && p == listOf("login") -> login(r)
            r.method == "POST" && p == listOf("pin") -> setPin(player(r), r)
            r.method == "POST" && p == listOf("prefs") -> setPrefs(player(r), r)
            r.method == "GET" && p == listOf("people") -> people(player(r))
            r.method == "GET" && p == listOf("chats") -> myChats(player(r))
            r.method == "POST" && p == listOf("block") -> block(player(r), r)
            r.method == "POST" && p.size == 4 && p[0] == "chat" && p[1] == "msg" && p[3] == "report" -> report(player(r), p[2])
            r.method == "PUT" && p.size == 3 && p[0] == "chat" && p[1] == "msg" -> editMine(player(r), p[2], r)
            r.method == "DELETE" && p.size == 3 && p[0] == "chat" && p[1] == "msg" -> deleteMine(player(r), p[2])
            r.method == "GET" && p.size == 2 && p[0] == "chat" -> chatRead(player(r), p[1], r.query["after"])
            r.method == "POST" && p.size == 2 && p[0] == "chat" -> chatWrite(player(r), p[1], r)
            r.method == "GET" && p == listOf("admin", "chats") -> { admin(r); ok(ListSerializer(SrvChatRoom.serializer()), chatRooms()) }
            r.method == "GET" && p.size == 3 && p[0] == "admin" && p[1] == "chat" -> { admin(r); chatList(null, p[2], null, onlyReported = p[2].startsWith("d-")) }
            r.method == "POST" && p == listOf("admin", "chat", "board") -> { admin(r); chatPost(null, "board", r) }
            r.method == "DELETE" && p.size == 4 && p[0] == "admin" && p[1] == "chat" && p[2] == "msg" -> { admin(r); chatDelete(p[3]) }
            r.method == "GET" && p == listOf("me") -> me(player(r))
            // La casella dei file (schede partita, risultati, schede corso, presenze, proposte, schede progressi).
            r.method == "POST" && p == listOf("admin", "mail") -> { admin(r); leaveMail(read(SrvMailIn.serializer(), r), "", "") }
            r.method == "GET" && p == listOf("admin", "mail") -> { admin(r); takeMail("") }
            r.method == "DELETE" && p.size == 3 && p[0] == "admin" && p[1] == "mail" -> { admin(r); dropMail("", p[2]) }
            r.method == "POST" && p == listOf("mail") -> player(r).let { pl -> leaveMail(read(SrvMailIn.serializer(), r).copy(to = ""), pl.id, pl.name) }
            r.method == "GET" && p == listOf("mail") -> takeMail(player(r).id)
            r.method == "DELETE" && p.size == 2 && p[0] == "mail" -> dropMail(player(r).id, p[1])
            r.method == "GET" && p == listOf("day") -> day(player(r), r.query["date"])
            r.method == "GET" && p == listOf("quote") -> quote(player(r), r.query)
            r.method == "POST" && p == listOf("bookings") -> book(player(r), r)
            r.method == "DELETE" && p.size == 2 && p[0] == "bookings" -> cancel(player(r), p[1])
            r.method == "POST" && p == listOf("waits") -> addWait(player(r), r)
            r.method == "GET" && p == listOf("seeks") -> seeks(player(r))
            r.method == "POST" && p == listOf("seeks") -> addSeek(player(r), r)
            r.method == "POST" && p.size == 3 && p[0] == "seeks" && p[2] == "join" -> joinSeek(player(r), p[1])
            r.method == "POST" && p.size == 3 && p[0] == "seeks" && p[2] == "leave" -> leaveSeek(player(r), p[1])
            r.method == "DELETE" && p.size == 2 && p[0] == "seeks" -> removeSeek(player(r), p[1])
            r.method == "DELETE" && p.size == 2 && p[0] == "waits" -> removeWait(player(r), p[1])
            r.method == "POST" && p == listOf("logout") -> logout(player(r), r.token!!)
            r.method == "GET" && p == listOf("push", "key") -> { player(r); ok(SrvPushKey.serializer(), SrvPushKey(vapid().publicKey)) }
            r.method == "POST" && p == listOf("push", "subscribe") -> subscribe(player(r), r)
            r.method == "POST" && p == listOf("push", "unsubscribe") -> unsubscribe(player(r), r)
            // La partita in diretta: chi segna manda lo stato, chiunque abbia il codice lo legge (senza chiave).
            r.method == "POST" && p == listOf("live") -> liveSend(player(r), r)
            r.method == "DELETE" && p == listOf("live") -> liveStop(player(r))
            r.method == "GET" && p.size == 2 && p[0] == "live" -> liveRead(p[1])
            else -> throw ApiError(404, "NOT_FOUND")
        }
    }

    // --- Partita in diretta ---

    /** Una diretta: di chi è, l'ultimo stato del tabellone e quando è arrivato. Solo in memoria: dura finché gira il server. */
    private class Live(val player: String, val code: String, @Volatile var state: String, @Volatile var at: Long)
    private val lives = java.util.concurrent.ConcurrentHashMap<String, Live>()

    private fun liveSend(pl: Player, r: Req): Resp {
        val state = read(SrvLiveIn.serializer(), r).state
        // Un oggetto JSON non troppo grande: è lo stato della pagina del tabellone, pochi kB.
        if (state.length > LIVE_MAX || !state.trimStart().startsWith("{")) throw ApiError(400, "BAD_REQUEST")
        val now = store.now()
        val l = lives.values.firstOrNull { it.player == pl.id }?.also { it.state = state; it.at = now }
            ?: Live(pl.id, Secrets.code(8).lowercase(), state, now).also { lives[it.code] = it }
        // Le dirette ferme da ore spariscono.
        lives.values.removeIf { now - it.at > LIVE_KEEP_MS }
        return ok(SrvLive.serializer(), SrvLive(l.code))
    }

    private fun liveStop(pl: Player): Resp {
        lives.values.removeIf { it.player == pl.id }
        return ok(SrvLive.serializer(), SrvLive(""))
    }

    /** Lo stato per la pagina, con quanti millisecondi ha ([ageMs]): la pagina rimette in passo orologio e cronometri. */
    private fun liveRead(code: String): Resp {
        val l = lives[code.lowercase()]?.takeIf { store.now() - it.at <= LIVE_KEEP_MS } ?: throw ApiError(404, "NOT_FOUND")
        val body = l.state.trimStart().removePrefix("{")
        return Resp(200, "{\"ageMs\":${store.now() - l.at}" + (if (body.trimStart().startsWith("}")) "" else ",") + body)
    }

    private fun setTunnel(r: Req): Resp {
        val t = tunnel?.takeIf { it.read().available } ?: throw ApiError(409, "TUNNEL_UNAVAILABLE")
        t.set(read(SrvTunnelIn.serializer(), r).on)
        return ok(SrvTunnel.serializer(), t.read())
    }

    // --- Chiavi ---

    private fun guard(r: Req) { if (limiter.blocked(r.ip)) throw ApiError(429, "TOO_MANY_TRIES") }

    private fun admin(r: Req) {
        guard(r)
        val a = store.state.admin
        if (a == null || r.token == null || Secrets.hash(r.token) != a) { limiter.fail(r.ip); throw ApiError(401, "UNAUTHORIZED") }
    }

    private fun player(r: Req): Player {
        guard(r)
        val h = r.token?.let(Secrets::hash)
        val pl = h?.let { t -> store.state.players.firstOrNull { t in it.tokens } }
        if (pl == null) { limiter.fail(r.ip); throw ApiError(401, "UNAUTHORIZED") }
        val now = store.now()
        // L'ultimo accesso, al più una volta l'ora per non riscrivere il file a ogni pagina.
        if (now - pl.lastSeen > 3_600_000L) store.update { s -> s.copy(players = s.players.map { if (it.id == pl.id) it.copy(lastSeen = now) else it }) to Unit }
        return pl
    }

    // --- Segreteria ---

    private fun info(): Resp {
        val s = store.state
        return ok(SrvInfo.serializer(), SrvInfo(s.sync.club, API_VERSION, s.admin != null, s.syncedAt > 0, s.sync.timeZone, s.sync.payInfo))
    }

    private fun pair(r: Req): Resp {
        guard(r)
        // Il codice di abbinamento non si prova da internet: si abbina dal circolo, con l'indirizzo di casa.
        if (r.viaProxy && !pairRemote) throw ApiError(403, "PAIR_LOCAL_ONLY")
        val code = Secrets.normalize(read(SrvCode.serializer(), r).code)
        val token = Secrets.token()
        val done = store.update { s ->
            if (s.setup == null || Secrets.hash(code) != s.setup) s to false
            else s.copy(admin = Secrets.hash(token), setup = null) to true
        }
        if (!done) { limiter.fail(r.ip); throw ApiError(403, "BAD_CODE") }
        store.forgetSetupCode()
        return ok(SrvToken.serializer(), SrvToken(token))
    }

    private fun sync(r: Req): Resp {
        val sync = read(ClubSync.serializer(), r)
        if (sync.timeZone !in java.util.TimeZone.getAvailableIDs()) throw ApiError(400, "BAD_TIME_ZONE")
        Store.applyTimeZone(sync.timeZone)
        val now = store.now()
        store.update { s ->
            s.copy(
                sync = sync, syncedAt = now,
                // Le prenotazioni finite da più di 60 giorni e gli inviti scaduti non servono più.
                bookings = s.bookings.filter { it.end > now - 60L * 86_400_000L },
                invites = s.invites.filter { it.expires > now },
            ) to Unit
        }
        // Il planning nuovo può aver liberato delle caselle.
        checkWaits(now)
        return adminState()
    }

    private fun adminState(): Resp {
        val s = store.state
        val now = store.now()
        val today = java.time.Instant.ofEpochMilli(now).atZone(java.time.ZoneId.of(s.sync.timeZone)).toLocalDate().toString()
        return ok(SrvAdmin.serializer(), SrvAdmin(
            s.syncedAt, s.bookings.sortedBy { it.start }, s.players.map { SrvPlayer(it.id, it.name, it.since, it.lastSeen, it.tokens.size, it.pin != null) },
            s.waits.filter { it.start > now }.sortedBy { it.start }, s.seeks.filter { it.date >= today }.sortedWith(compareBy({ it.date }, { it.fromMin })),
        ))
    }

    // --- Backup della segreteria ---

    private val backupDir get() = java.io.File(store.dir, "backups")
    private val backupName = Regex("[\\p{L}\\p{N} ._-]{1,150}\\.tsmclub")

    private fun backups(): List<SrvBackup> = backupDir.listFiles { f -> f.isFile && backupName.matches(f.name) }.orEmpty()
        .map { SrvBackup(it.name, it.lastModified(), it.length()) }.sortedByDescending { it.at }

    /** Tiene la copia mandata dalla segreteria e le ultime 14; il file è com'è (compresso), non lo legge. */
    private fun putBackup(r: Req): Resp {
        val i = read(SrvBackupData.serializer(), r)
        if (!backupName.matches(i.name)) throw ApiError(400, "BAD_REQUEST")
        val bytes = runCatching { java.util.Base64.getDecoder().decode(i.data) }.getOrNull() ?: throw ApiError(400, "BAD_REQUEST")
        if (bytes.isEmpty()) throw ApiError(400, "BAD_REQUEST")
        backupDir.mkdirs()
        val tmp = java.io.File(backupDir, ".${i.name}.tmp")
        tmp.writeBytes(bytes)
        val f = java.io.File(backupDir, i.name)
        if (!tmp.renameTo(f)) { f.writeBytes(bytes); tmp.delete() }
        f.setLastModified(store.now())
        backups().drop(14).forEach { java.io.File(backupDir, it.name).delete() }
        return ok(SrvOk.serializer(), SrvOk())
    }

    private fun getBackup(name: String): Resp {
        if (!backupName.matches(name)) throw ApiError(400, "BAD_REQUEST")
        val f = java.io.File(backupDir, name).takeIf { it.isFile } ?: throw ApiError(404, "NOT_FOUND")
        return ok(SrvBackupData.serializer(), SrvBackupData(name, java.util.Base64.getEncoder().encodeToString(f.readBytes())))
    }

    /** Lascia un file nella casella di [MailItem.to]: la segreteria a un giocatore invitato, un giocatore alla segreteria. */
    private fun leaveMail(i: SrvMailIn, from: String, fromName: String): Resp {
        if (i.kind !in MailItem.KINDS || i.text.isBlank() || i.text.length > MailItem.MAX_TEXT) throw ApiError(400, "BAD_REQUEST")
        val now = store.now()
        store.update { s ->
            if (i.to.isNotEmpty() && s.players.none { it.id == i.to }) throw ApiError(404, "NOT_FOUND")
            val fresh = s.mail.filter { now - it.at < MailItem.KEEP_DAYS * 86_400_000L }
            val box = fresh.filter { it.to == i.to }
            val keep = fresh - box.dropLast(MailItem.MAX_PER_BOX - 1).toSet()
            s.copy(mail = keep + MailItem(Secrets.id("m"), i.to, from, fromName, i.kind, i.text, now)) to Unit
        }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** I file della casella di [to] ("" = la segreteria), dal più vecchio. */
    private fun takeMail(to: String): Resp {
        val now = store.now()
        val list = store.state.mail.filter { it.to == to && now - it.at < MailItem.KEEP_DAYS * 86_400_000L }.sortedBy { it.at }
        return ok(ListSerializer(SrvMail.serializer()), list.map { SrvMail(it.id, it.from, it.fromName, it.kind, it.text, it.at) })
    }

    /** Preso: il file esce dalla casella (solo dalla propria). */
    private fun dropMail(to: String, id: String): Resp {
        store.update { s -> s.copy(mail = s.mail.filterNot { it.id == id && it.to == to }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** La segreteria toglie un'attesa o un annuncio (fuori luogo, o già sistemato a voce). */
    private fun adminRemove(f: (State) -> State): Resp {
        store.update { s -> f(s) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    private fun invite(r: Req): Resp {
        val i = read(SrvInviteIn.serializer(), r)
        if (i.player.isBlank() || i.name.isBlank()) throw ApiError(400, "BAD_REQUEST")
        val code = Secrets.code()
        val expires = store.now() + i.days.coerceIn(1, 90) * 86_400_000L
        store.update { s ->
            // Un nuovo invito per lo stesso giocatore sostituisce il vecchio.
            s.copy(invites = s.invites.filter { it.player != i.player } + Invite(Secrets.hash(code), i.player, i.name.trim().take(60), expires)) to Unit
        }
        return ok(SrvInvite.serializer(), SrvInvite(code, expires))
    }

    private fun adminCancel(id: String): Resp {
        val gone = store.update { s -> s.copy(bookings = s.bookings.filter { it.id != id }) to s.bookings.firstOrNull { it.id == id } }
            ?: throw ApiError(404, "NOT_FOUND")
        // Tolta (o spostata) dalla segreteria: il giocatore lo sa subito, se la partita non è già passata.
        if (gone.start > store.now()) push(gone.player, ttl = 24 * 3600) { PushTexts.removed(it.lang, gone, store.state.sync.timeZone) }
        checkWaits(store.now())
        return ok(SrvOk.serializer(), SrvOk())
    }

    // --- Notifiche push ---

    private fun vapid(): WebPush.Vapid = store.state.vapid ?: store.update { s -> (s.vapid ?: WebPush.newVapid()).let { s.copy(vapid = it) to it } }

    /** Manda a tutti i telefoni del giocatore; gli abbonamenti scaduti (404, 410) si tolgono. */
    private fun push(player: String, ttl: Int, payload: (PushSub) -> String) {
        val subs = store.state.pushSubs.filter { it.player == player }
        if (subs.isEmpty()) return
        val v = vapid()
        val job = Runnable {
            val dead = subs.filter { sub -> pusher.send(v, sub, payload(sub), ttl).let { it == 404 || it == 410 } }.map { it.endpoint }.toSet()
            if (dead.isNotEmpty()) store.update { s -> s.copy(pushSubs = s.pushSubs.filter { it.endpoint !in dead }) to Unit }
        }
        if (async) sender.execute(job) else job.run()
    }

    private fun subscribe(pl: Player, r: Req): Resp {
        val sub = read(SrvPushSub.serializer(), r)
        val host = runCatching { java.net.URI(sub.endpoint) }.getOrNull()
        if (host?.scheme != "https" || host.host.isNullOrBlank() || sub.endpoint.length > 1000 || sub.p256dh.isBlank() || sub.auth.isBlank()) throw ApiError(400, "BAD_REQUEST")
        runCatching { require(WebPush.dec(sub.p256dh).size == 65 && WebPush.dec(sub.auth).size == 16) }.getOrElse { throw ApiError(400, "BAD_REQUEST") }
        val now = store.now()
        val ps = PushSub(pl.id, sub.endpoint, sub.p256dh, sub.auth, sub.lang.take(2).lowercase(), now)
        // Lo stesso browser sostituisce il suo abbonamento; al massimo 5 per giocatore.
        store.update { s -> s.copy(pushSubs = (s.pushSubs.filter { it.endpoint != ps.endpoint } + ps).let { all -> all.filter { it.player != pl.id } + all.filter { it.player == pl.id }.takeLast(5) }) to Unit }
        // Una prima notifica: così si vede subito che funziona.
        val job = Runnable { pusher.send(vapid(), ps, PushTexts.welcome(ps.lang, store.state.sync.club), 3600) }
        if (async) sender.execute(job) else job.run()
        return ok(SrvOk.serializer(), SrvOk())
    }

    private fun unsubscribe(pl: Player, r: Req): Resp {
        val sub = read(SrvPushSub.serializer(), r)
        store.update { s -> s.copy(pushSubs = s.pushSubs.filter { !(it.player == pl.id && it.endpoint == sub.endpoint) }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /**
     * Ogni minuto: i promemoria delle partite che cominciano entro le ore decise dal circolo. Chi prenota già dentro
     * quelle ore non lo riceve (lo sa); ognuno parte una volta sola.
     */
    fun tick(now: Long = store.now()) {
        val hours = store.state.sync.rules.remindHours
        val due = store.update { s ->
            val window = hours * 3_600_000L
            val inWindow = if (hours <= 0) emptyList() else s.bookings.filter { it.id !in s.reminded && it.start > now && it.start - now <= window }
            val send = inWindow.filter { it.createdAt < it.start - window }
            val ids = s.bookings.map { it.id }.toSet()
            s.copy(reminded = (s.reminded.filter { it in ids } + inWindow.map { it.id }).distinct()) to send
        }
        for (b in due) push(b.player, ttl = ((b.start - now) / 1000).toInt().coerceAtLeast(60)) { PushTexts.reminder(it.lang, b, store.state.sync.timeZone) }
        checkWaits(now)
        val today = Instant.ofEpochMilli(now).atZone(zone()).toLocalDate().toString()
        if (store.state.seeks.any { it.date < today }) store.update { s -> s.copy(seeks = s.seeks.filter { it.date >= today }) to Unit }
        // I messaggi vecchi se ne vanno: dopo CHAT_DAYS giorni, e quelli di un annuncio che non c'è più dopo tre.
        val old = now - CHAT_DAYS * 86_400_000L
        val gone = now - 3 * 86_400_000L
        val ids = store.state.seeks.map { "s-" + it.id }.toSet()
        fun stale(m: ChatMsg) = m.at < old || (m.room.startsWith("s-") && m.room !in ids && m.at < gone)
        if (store.state.chats.any(::stale)) store.update { s -> s.copy(chats = s.chats.filterNot(::stale)) to Unit }
    }

    /** Il giocatore non entra più (le sue prenotazioni restano, la segreteria le vede e le toglie se serve). */
    private fun removePlayer(id: String): Resp {
        store.update { s -> s.copy(players = s.players.filter { it.id != id }, invites = s.invites.filter { it.player != id }, pushSubs = s.pushSubs.filter { it.player != id }, waits = s.waits.filter { it.player != id }, seeks = s.seeks.filter { it.owner.id != id }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** La segreteria azzera il PIN di un giocatore (l'ha dimenticato): rientra con un invito e se ne sceglie un altro. */
    private fun resetPin(id: String): Resp {
        store.update { s -> s.copy(players = s.players.map { if (it.id == id) it.copy(pin = null, pinFails = 0, pinLockUntil = 0) else it }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    // --- Giocatori ---

    /**
     * Numero e PIN scelti dal giocatore già entrato: dopo, su un telefono nuovo o dopo un errore, rientra da solo.
     * Il PIN ha da 4 a 8 cifre; lo stesso numero non può servire a due giocatori.
     */
    private fun setPin(pl: Player, r: Req): Resp {
        val i = read(SrvPinIn.serializer(), r)
        val pin = i.pin.trim()
        if (pin.length !in 4..8 || !pin.all(Char::isDigit)) throw ApiError(400, "BAD_PIN")
        val phone = Secrets.phoneKey(i.phone)
        if (phone.length < 9) throw ApiError(400, "BAD_PHONE")
        val hash = Secrets.pinHash(pin)
        val taken = store.update { s ->
            if (s.players.any { it.id != pl.id && it.phone == phone && it.pin != null }) return@update s to true
            s.copy(players = s.players.map { if (it.id == pl.id) it.copy(phone = phone, pin = hash, pinFails = 0, pinLockUntil = 0) else it }) to false
        }
        if (taken) throw ApiError(409, "PHONE_TAKEN")
        return ok(SrvOk.serializer(), SrvOk())
    }

    // --- Chat del circolo ---

    /** Il giocatore può leggere in [room]? La bacheca e la chat del circolo tutti, un annuncio chi c'è, una privata i due. */
    private fun canRead(pl: Player, room: String): Boolean = room == "board" || room == "club" ||
        room.startsWith("s-") && store.state.seeks.any { k -> "s-" + k.id == room && k.everyone.any { it.id == pl.id } } ||
        dmOther(pl.id, room) != null

    /** La stanza privata tra due soci: sempre la stessa, chiunque scriva per primo. */
    private fun dmRoom(a: String, b: String) = "d-" + listOf(a, b).sorted().joinToString("~")

    /** In una chat privata di [me], l'altro; null se la stanza non è una privata di [me]. */
    private fun dmOther(me: String, room: String): String? {
        if (!room.startsWith("d-")) return null
        val two = room.removePrefix("d-").split("~")
        return if (two.size == 2 && me in two && two[0] != two[1]) two.first { it != me } else null
    }

    private fun chatList(pl: Player?, room: String, after: String?, onlyReported: Boolean = false): Resp {
        val since = after?.toLongOrNull() ?: 0L
        // Chi ho bloccato non lo leggo più, neanche nella chat di tutti.
        val hidden = pl?.blocked.orEmpty().toSet()
        val list = store.state.chats.filter { it.room == room && it.at > since && it.from !in hidden && (!onlyReported || it.reported) }
            .sortedBy { it.at }.takeLast(200)
            .map {
                // Un messaggio eliminato: ai giocatori resta il posto (con 🚫, anche per le app di prima, che non sanno
                // di [SrvChatMsg.deleted]); la segreteria ne vede il testo se era segnalato.
                val text = if (it.deleted && (pl != null || !it.reported)) DELETED_MARK else it.text
                SrvChatMsg(it.id, it.name, text, it.at, mine = pl != null && it.from == pl.id, office = it.from.isEmpty(), edited = it.edited > 0, deleted = it.deleted)
            }
        return ok(ListSerializer(SrvChatMsg.serializer()), list)
    }

    /** Correggere un proprio messaggio, nei primi [CHAT_EDIT_MINUTES] minuti. */
    private fun editMine(pl: Player, id: String, r: Req): Resp {
        val text = read(SrvChatIn.serializer(), r).text.trim().take(CHAT_MAX)
        if (text.isEmpty()) throw ApiError(400, "EMPTY")
        val m = store.state.chats.firstOrNull { it.id == id } ?: throw ApiError(404, "NOT_FOUND")
        if (m.from != pl.id || m.deleted) throw ApiError(403, "NOT_YOURS")
        val now = store.now()
        if (now - m.at > CHAT_EDIT_MINUTES * 60_000L) throw ApiError(409, "EDIT_TOO_LATE")
        store.update { s -> s.copy(chats = s.chats.map { if (it.id == id) it.copy(text = text, edited = now) else it }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** Eliminare un proprio messaggio: per tutti resta "Messaggio eliminato". */
    private fun deleteMine(pl: Player, id: String): Resp {
        val m = store.state.chats.firstOrNull { it.id == id } ?: throw ApiError(404, "NOT_FOUND")
        if (m.from != pl.id) throw ApiError(403, "NOT_YOURS")
        // Il testo resta solo se era stato segnalato (la segreteria deve poterlo vedere); se no se ne va davvero.
        store.update { s -> s.copy(chats = s.chats.map { if (it.id == id) it.copy(deleted = true, text = if (it.reported) it.text else "") else it }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** I soci a cui si può scrivere: chi ha acceso "Possono scrivermi i soci", senza chi si è bloccato da una parte o dall'altra. */
    private fun people(pl: Player): Resp {
        val list = store.state.players.filter { it.id != pl.id && it.dmOpen && it.id !in pl.blocked && pl.id !in it.blocked }
            .sortedBy { it.name.lowercase() }.map { SrvPerson(it.id, it.name, dmRoom(pl.id, it.id)) }
        return ok(ListSerializer(SrvPerson.serializer()), list)
    }

    /** Le chat del giocatore: quella del circolo e le private con dei messaggi, le più recenti prima. */
    private fun myChats(pl: Player): Resp {
        val s = store.state
        val names = s.players.associate { it.id to it.name }
        val hidden = pl.blocked.toSet()
        val mine = s.chats.filter { it.from !in hidden && (it.room == "club" || dmOther(pl.id, it.room) != null) }.groupBy { it.room }
        val rooms = mine.map { (room, msgs) ->
            val lastMsg = msgs.filter { !it.deleted }.maxByOrNull { it.at } ?: msgs.maxBy { it.at }
            SrvChatRoom(room, if (room == "club") "club" else names[dmOther(pl.id, room)] ?: "?", msgs.size, msgs.maxOf { it.at },
                (if (room == "club" && lastMsg.from != pl.id) "${lastMsg.name}: " else "") + lastMsg.text.take(120), lastMsg.from == pl.id)
        }.let { l -> if (l.none { it.room == "club" }) l + SrvChatRoom("club", "club", 0, 0) else l }
        return ok(ListSerializer(SrvChatRoom.serializer()), rooms.sortedByDescending { it.last })
    }

    /** Bloccare un socio: non mi scrive più e non lo leggo più. Si toglie con [SrvBlockIn.on] false. */
    private fun block(pl: Player, r: Req): Resp {
        val i = read(SrvBlockIn.serializer(), r)
        if (i.player == pl.id || store.state.players.none { it.id == i.player }) throw ApiError(404, "NOT_FOUND")
        store.update { s -> s.copy(players = s.players.map {
            if (it.id != pl.id) it else it.copy(blocked = if (i.on) (it.blocked + i.player).distinct() else it.blocked - i.player)
        }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** Segnalare alla segreteria un messaggio ricevuto: solo allora lo vede, anche in una chat privata. */
    private fun report(pl: Player, id: String): Resp {
        val m = store.state.chats.firstOrNull { it.id == id } ?: throw ApiError(404, "NOT_FOUND")
        if (m.from == pl.id || m.deleted || !canRead(pl, m.room)) throw ApiError(403, "NOT_IN_CHAT")
        store.update { s -> s.copy(chats = s.chats.map { if (it.id == id) it.copy(reported = true) else it }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    private fun chatRead(pl: Player, room: String, after: String?): Resp {
        if (!canRead(pl, room)) throw ApiError(403, "NOT_IN_CHAT")
        return chatList(pl, room, after)
    }

    /**
     * Un messaggio: negli annunci solo chi c'è, in bacheca solo la segreteria, nella chat del circolo tutti. In una
     * privata si scrive a chi ha acceso "Possono scrivermi i soci", o a chi ci ha già scritto; mai se uno ha bloccato l'altro.
     */
    private fun chatWrite(pl: Player, room: String, r: Req): Resp {
        if (room == "board" || !canRead(pl, room)) throw ApiError(403, "NOT_IN_CHAT")
        dmOther(pl.id, room)?.let { id ->
            val other = store.state.players.firstOrNull { it.id == id } ?: throw ApiError(404, "NOT_FOUND")
            if (pl.id in other.blocked || id in pl.blocked) throw ApiError(403, "USER_BLOCKED")
            if (!other.dmOpen && store.state.chats.none { it.room == room && it.from == id }) throw ApiError(403, "DM_CLOSED")
        }
        return chatPost(pl, room, r)
    }

    /** [pl] null = la segreteria. Avvisa gli altri della stanza (in bacheca: tutti i giocatori). */
    private fun chatPost(pl: Player?, room: String, r: Req): Resp {
        val text = read(SrvChatIn.serializer(), r).text.trim().take(CHAT_MAX)
        if (text.isEmpty()) throw ApiError(400, "EMPTY")
        val now = store.now()
        val msg = ChatMsg(Secrets.id("m"), room, pl?.id.orEmpty(), pl?.name ?: store.state.sync.club.ifBlank { "Segreteria" }, text, now)
        val ok = store.update { s ->
            // Chi scrive a raffica si ferma un po' (la segreteria no).
            if (pl != null && s.chats.count { it.from == pl.id && it.at > now - 10 * 60_000L } >= CHAT_BURST) s to false
            else s.copy(chats = s.chats + msg) to true
        }
        if (!ok) throw ApiError(429, "TOO_MANY_MESSAGES")
        val to = when {
            room == "board" -> store.state.players.map { it.id }
            // Nella chat di tutti: chi vuole le sue notifiche e non ha bloccato chi scrive.
            room == "club" -> store.state.players.filter { it.clubChat && pl?.id !in it.blocked }.map { it.id }
            pl != null && dmOther(pl.id, room) != null -> listOf(dmOther(pl.id, room)!!)
            else -> store.state.seeks.firstOrNull { "s-" + it.id == room }?.everyone?.map { it.id }.orEmpty()
        }
        for (id in to.filter { it != pl?.id }) push(id, ttl = 12 * 3600) { PushTexts.chat(it.lang, room, msg.name, text) }
        return ok(SrvChatMsg.serializer(), SrvChatMsg(msg.id, msg.name, msg.text, msg.at, mine = pl != null, office = pl == null), 201)
    }

    /** La segreteria toglie un messaggio (moderazione). */
    private fun chatDelete(id: String): Resp {
        store.update { s -> s.copy(chats = s.chats.filter { it.id != id }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /**
     * Le stanze con dei messaggi, per la segreteria: la bacheca, la chat del circolo, quelle degli annunci e, delle
     * private, solo quelle con un messaggio segnalato (e di quelle vede solo i segnalati). Le più recenti prima.
     */
    private fun chatRooms(): List<SrvChatRoom> {
        val s = store.state
        val names = s.players.associate { it.id to it.name }
        return s.chats.filter { !it.room.startsWith("d-") || it.reported }.groupBy { it.room }.map { (room, msgs) ->
            val title = when {
                room == "board" || room == "club" -> room
                room.startsWith("d-") -> "⚑ " + room.removePrefix("d-").split("~").joinToString(" · ") { names[it] ?: "?" }
                else -> s.seeks.firstOrNull { "s-" + it.id == room }?.let { k -> "${k.owner.name} · ${k.date}" } ?: room
            }
            val lastMsg = msgs.maxBy { it.at }
            SrvChatRoom(room, title, msgs.size, lastMsg.at, "${lastMsg.name}: " + lastMsg.text.take(120))
        }.sortedByDescending { it.last }
    }

    /** Le scelte del giocatore: per ora, se vuole le notifiche dei nuovi annunci. */
    private fun setPrefs(pl: Player, r: Req): Resp {
        val i = read(SrvPrefsIn.serializer(), r)
        store.update { s -> s.copy(players = s.players.map {
            if (it.id != pl.id) it else it.copy(seekAlerts = i.seekAlerts ?: it.seekAlerts, dmOpen = i.dmOpen ?: it.dmOpen, clubChat = i.clubChat ?: it.clubChat)
        }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /**
     * Entrare con numero e PIN. Dopo [PIN_TRIES] PIN sbagliati di fila si aspetta un quarto d'ora; dopo [PIN_MAX]
     * il PIN non vale più e lo azzera la segreteria. Il messaggio non dice se è sbagliato il numero o il PIN.
     */
    private fun login(r: Req): Resp {
        guard(r)
        val i = read(SrvPinIn.serializer(), r)
        val phone = Secrets.phoneKey(i.phone)
        val now = store.now()
        val pl = store.state.players.firstOrNull { it.phone == phone && phone.length == 9 && it.pin != null }
        if (pl == null) { limiter.fail(r.ip); throw ApiError(403, "BAD_LOGIN") }
        if (pl.pinLockUntil > now) throw ApiError(429, "TOO_MANY_TRIES")
        if (!Secrets.pinOk(i.pin.trim(), pl.pin!!)) {
            limiter.fail(r.ip)
            val gone = store.update { s ->
                val p = s.players.first { it.id == pl.id }
                val fails = p.pinFails + 1
                val next = when {
                    fails >= PIN_MAX -> p.copy(pin = null, pinFails = 0, pinLockUntil = 0)
                    fails % PIN_TRIES == 0 -> p.copy(pinFails = fails, pinLockUntil = now + 15 * 60_000L)
                    else -> p.copy(pinFails = fails)
                }
                s.copy(players = s.players.map { if (it.id == pl.id) next else it }) to (next.pin == null)
            }
            throw ApiError(403, if (gone) "PIN_RESET" else "BAD_LOGIN")
        }
        val token = Secrets.token()
        store.update { s ->
            s.copy(players = s.players.map {
                // Come con l'invito: fino a tre telefoni, il quarto manda fuori il più vecchio.
                if (it.id == pl.id) it.copy(tokens = (it.tokens + Secrets.hash(token)).takeLast(3), pinFails = 0, pinLockUntil = 0, lastSeen = now) else it
            }) to Unit
        }
        return ok(SrvToken.serializer(), SrvToken(token, pl.name, pl.id))
    }

    private fun claim(r: Req): Resp {
        guard(r)
        val h = Secrets.hash(Secrets.normalize(read(SrvCode.serializer(), r).code))
        val token = Secrets.token()
        val now = store.now()
        val inv = store.update { s ->
            val inv = s.invites.firstOrNull { it.code == h && it.expires > now } ?: return@update s to null
            val old = s.players.firstOrNull { it.id == inv.player }
            // Fino a tre telefoni per giocatore: il quarto manda fuori il più vecchio.
            val pl = (old ?: Player(inv.player, inv.name, since = now)).let { it.copy(name = inv.name, tokens = (it.tokens + Secrets.hash(token)).takeLast(3), lastSeen = now) }
            s.copy(players = s.players.filter { it.id != pl.id } + pl, invites = s.invites - inv) to inv
        }
        if (inv == null) { limiter.fail(r.ip); throw ApiError(403, "BAD_CODE") }
        return ok(SrvToken.serializer(), SrvToken(token, inv.name, inv.player))
    }

    private fun zone(): ZoneId = ZoneId.of(store.state.sync.timeZone)

    private fun mine(pl: Player, b: OnlineBooking, now: Long) = SrvMyBooking(
        b.id, b.court, b.start, b.minutes, b.cents, b.lights, b.heating,
        canCancel = CourtOnline.checkCancel(store.state.sync, store.state.bookings, pl.id, b.id, now) == null,
    )

    private fun me(pl: Player): Resp {
        val s = store.state
        val now = store.now()
        val today = Instant.ofEpochMilli(now).atZone(zone()).toLocalDate()
        val days = (0..s.sync.rules.daysAhead.coerceIn(0, 60)).map { today.plusDays(it.toLong()).toString() }
        val waits = s.waits.filter { it.player == pl.id && it.start > now }.sortedBy { it.start }.map { SrvWait(it.id, it.court, it.start, it.minutes, it.freedCourt) }
        return ok(SrvMe.serializer(), SrvMe(
            pl.name, s.sync.club, s.sync.timeZone, s.sync.rules, s.sync.payInfo, days, CourtOnline.future(s.bookings, pl.id, now).map { mine(pl, it, now) }, waits,
            pl.pin != null, pl.phone.takeLast(3), pl.seekAlerts,
            s.chats.filter { it.room == "board" }.maxOfOrNull { it.at } ?: 0L,
            pl.dmOpen, pl.clubChat,
            pl.blocked.mapNotNull { id -> s.players.firstOrNull { it.id == id }?.let { SrvPerson(it.id, it.name, dmRoom(pl.id, it.id)) } },
            pl.id,
        ))
    }

    private fun day(pl: Player, date: String?): Resp {
        val s = store.state
        if (s.syncedAt == 0L) throw ApiError(503, "NOT_SYNCED")
        val d = try { LocalDate.parse(date ?: "") } catch (_: Exception) { throw ApiError(400, "BAD_DATE") }
        val day = d.atStartOfDay(zone()).toInstant().toEpochMilli()
        val courts = CourtOnline.bookableCourts(s.sync).map { s.sync.settings.info(it).copy(photos = emptyList()) }
        return ok(SrvDay.serializer(), SrvDay(d.toString(), s.sync.timeZone, s.sync.settings.slotMinutes, s.sync.rules.open, courts, CourtOnline.grid(s.sync, s.bookings, pl.id, day, store.now(), s.waits)))
    }

    /** Quanto costerebbe e se si può fare, prima di confermare. */
    private fun quote(pl: Player, q: Map<String, String>): Resp {
        val s = store.state
        if (s.syncedAt == 0L) throw ApiError(503, "NOT_SYNCED")
        val court = q["court"] ?: throw ApiError(400, "BAD_REQUEST")
        val start = q["start"]?.toLongOrNull() ?: throw ApiError(400, "BAD_REQUEST")
        val minutes = q["minutes"]?.toIntOrNull() ?: throw ApiError(400, "BAD_REQUEST")
        val now = store.now()
        val b = CourtOnline.make(s.sync, "", pl.id, pl.name, court, start, minutes, q["heating"] == "true", now)
        return ok(SrvQuote.serializer(), SrvQuote(b.cents, b.lights, b.heating, CourtOnline.check(s.sync, s.bookings, pl.id, court, start, minutes, now)?.name))
    }

    private fun book(pl: Player, r: Req): Resp {
        val b = read(SrvBookIn.serializer(), r)
        if (store.state.syncedAt == 0L) throw ApiError(503, "NOT_SYNCED")
        val now = store.now()
        // Controllo e salvataggio insieme: due giocatori sulla stessa casella, uno solo la prende.
        val res = store.update { s ->
            val problem = CourtOnline.check(s.sync, s.bookings, pl.id, b.court, b.start, b.minutes, now)
            if (problem != null) s to Result.failure(ApiError(409, problem.name))
            else {
                val nb = CourtOnline.make(s.sync, Secrets.id("w"), pl.id, pl.name, b.court, b.start, b.minutes, b.heating, now)
                // Prenotato: le sue attese per quell'ora non servono più.
                s.copy(bookings = s.bookings + nb, waits = s.waits.filter { !(it.player == pl.id && it.start == b.start && (it.court == null || it.court == b.court)) }) to Result.success(nb)
            }
        }
        val nb = res.getOrElse { throw it }
        return ok(SrvMyBooking.serializer(), mine(pl, nb, now), 201)
    }

    private fun cancel(pl: Player, id: String): Resp {
        val now = store.now()
        val problem = store.update { s ->
            val p = CourtOnline.checkCancel(s.sync, s.bookings, pl.id, id, now)
            (if (p == null) s.copy(bookings = s.bookings.filter { it.id != id }) else s) to p
        }
        if (problem != null) throw ApiError(if (problem.name == "NOT_FOUND") 404 else 409, problem.name)
        checkWaits(now)
        return ok(SrvOk.serializer(), SrvOk())
    }

    // --- Cerco compagno ---

    private fun today(): LocalDate = Instant.ofEpochMilli(store.now()).atZone(zone()).toLocalDate()

    private fun seekOut(pl: Player, k: Seek, s: State): SrvSeek {
        val b = k.booking?.let { id -> s.bookings.firstOrNull { it.id == id } }
        return SrvSeek(
            k.id, k.owner.id == pl.id, k.joined.any { it.id == pl.id }, k.owner.name, k.date, k.fromMin, k.toMin, k.doubles, k.level, k.note,
            k.everyone.map { it.name }, k.need.coerceAtLeast(0), b?.court, b?.start, k.noCourt,
            s.chats.filter { it.room == "s-" + k.id }.maxOfOrNull { it.at } ?: 0L,
        )
    }

    /** Gli annunci da oggi in poi: quelli aperti degli altri e tutti i propri (anche al completo). */
    private fun seeks(pl: Player): Resp {
        val s = store.state
        val from = today().toString()
        val list = s.seeks.filter { it.date >= from && (!it.full || it.everyone.any { p -> p.id == pl.id }) }.sortedWith(compareBy({ it.date }, { it.fromMin }))
        return ok(kotlinx.serialization.builtins.ListSerializer(SrvSeek.serializer()), list.map { seekOut(pl, it, s) })
    }

    private fun addSeek(pl: Player, r: Req): Resp {
        val k = read(SrvSeekIn.serializer(), r)
        val s0 = store.state
        if (s0.syncedAt == 0L) throw ApiError(503, "NOT_SYNCED")
        val d = try { LocalDate.parse(k.date) } catch (_: Exception) { throw ApiError(400, "BAD_DATE") }
        val t = today()
        val st = s0.sync.settings
        when {
            !s0.sync.rules.open -> throw ApiError(409, "CLOSED")
            d.isBefore(t) -> throw ApiError(409, "PAST")
            d.isAfter(t.plusDays(s0.sync.rules.daysAhead.toLong())) -> throw ApiError(409, "TOO_FAR")
            k.fromMin < st.openHour * 60 || k.toMin > st.closeHour * 60 || k.toMin - k.fromMin < Seeks.minutes(st) -> throw ApiError(409, "NOT_SLOT")
        }
        val now = store.now()
        val seek = Seek(Secrets.id("s"), SeekPlayer(pl.id, pl.name), d.toString(), k.fromMin, k.toMin, k.doubles, k.level.trim().take(30), k.note.trim().take(140), createdAt = now)
        store.update { s ->
            if (s.seeks.count { it.owner.id == pl.id && !it.full && it.date >= t.toString() } >= 3) s to Result.failure<Unit>(ApiError(409, "TOO_MANY_SEEKS"))
            else s.copy(seeks = s.seeks + seek) to Result.success(Unit)
        }.getOrElse { throw it }
        // Lo vedono tutti gli altri: una notifica a chi le ha accese (sulla pagina), così l'annuncio non passa inosservato.
        for (other in store.state.players.filter { it.id != pl.id && it.seekAlerts }) push(other.id, ttl = 12 * 3600) { PushTexts.seekNew(it.lang, seek) }
        return ok(SrvSeek.serializer(), seekOut(pl, seek, store.state), 201)
    }

    private fun joinSeek(pl: Player, id: String): Resp {
        val now = store.now()
        val (seek, booked) = store.update { s ->
            val k = s.seeks.firstOrNull { it.id == id } ?: return@update s to Result.failure<Pair<Seek, OnlineBooking?>>(ApiError(404, "NOT_FOUND"))
            when {
                k.owner.id == pl.id || k.joined.any { it.id == pl.id } -> s to Result.success(k to null)
                k.full -> s to Result.failure(ApiError(409, "FULL"))
                else -> {
                    var nk = k.copy(joined = k.joined + SeekPlayer(pl.id, pl.name))
                    var nb: OnlineBooking? = null
                    // Al completo: il primo campo libero nella fascia, prenotato da solo.
                    if (nk.full) {
                        val dayStart = LocalDate.parse(nk.date).atStartOfDay(zone()).toInstant().toEpochMilli()
                        val found = Seeks.findCourt(s.sync, s.bookings, nk, dayStart, now)
                        if (found != null) {
                            val (who, court, start) = found
                            nb = CourtOnline.make(s.sync, Secrets.id("w"), who.id, nk.everyone.joinToString(" + ") { it.name }, court, start, Seeks.minutes(s.sync.settings), false, now)
                            nk = nk.copy(booking = nb.id)
                        } else nk = nk.copy(noCourt = true)
                    }
                    s.copy(seeks = s.seeks.map { if (it.id == id) nk else it }, bookings = s.bookings + listOfNotNull(nb)) to Result.success(nk to nb)
                }
            }
        }.getOrElse { throw it }
        val zone = store.state.sync.timeZone
        when {
            booked != null -> seek.everyone.forEach { p -> push(p.id, ttl = 24 * 3600) { PushTexts.seekFound(it.lang, seek, booked.court, booked.start, zone) } }
            seek.noCourt && seek.full -> seek.everyone.forEach { p -> push(p.id, ttl = 24 * 3600) { PushTexts.seekNoCourt(it.lang, seek) } }
            seek.joined.any { it.id == pl.id } -> push(seek.owner.id, ttl = 24 * 3600) { PushTexts.seekJoined(it.lang, seek, pl.name) }
        }
        return ok(SrvSeek.serializer(), seekOut(pl, seek, store.state))
    }

    /** Chi aveva detto "ci sto" si toglie (finché il campo non è prenotato). */
    private fun leaveSeek(pl: Player, id: String): Resp {
        store.update { s -> s.copy(seeks = s.seeks.map { k -> if (k.id == id && k.booking == null) k.copy(joined = k.joined.filter { it.id != pl.id }, noCourt = false) else k }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /** Chi ha messo l'annuncio lo toglie (la prenotazione fatta da sola, se c'è, resta: si disdice a parte). */
    private fun removeSeek(pl: Player, id: String): Resp {
        store.update { s -> s.copy(seeks = s.seeks.filter { !(it.id == id && it.owner.id == pl.id) }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    // --- Liste d'attesa ---

    private fun addWait(pl: Player, r: Req): Resp {
        val w = read(SrvWaitIn.serializer(), r)
        if (store.state.syncedAt == 0L) throw ApiError(503, "NOT_SYNCED")
        val now = store.now()
        val res = store.update { s ->
            val problem = CourtOnline.checkWait(s.sync, s.bookings, pl.id, w.court, w.start, w.minutes, now)
            val open = s.waits.filter { it.player == pl.id && it.freedAt == null && !(it.court == w.court && it.start == w.start) }
            when {
                problem != null -> s to Result.failure(ApiError(409, if (problem.first == WaitProblem.FREE_NOW) "FREE_NOW" else problem.second!!.name))
                // Con il massimo di prenotazioni, liberarsi un campo non servirebbe: non si potrebbe prenotarlo.
                CourtOnline.future(s.bookings, pl.id, now).size >= s.sync.rules.maxFuture.coerceAtLeast(1) -> s to Result.failure(ApiError(409, "TOO_MANY"))
                open.size >= 3 -> s to Result.failure(ApiError(409, "TOO_MANY_WAITS"))
                else -> {
                    val nw = Wait(Secrets.id("a"), pl.id, w.court, w.start, w.minutes, now)
                    s.copy(waits = s.waits.filter { !(it.player == pl.id && it.court == w.court && it.start == w.start) } + nw) to Result.success(nw)
                }
            }
        }
        val nw = res.getOrElse { throw it }
        return ok(SrvWait.serializer(), SrvWait(nw.id, nw.court, nw.start, nw.minutes), 201)
    }

    private fun removeWait(pl: Player, id: String): Resp {
        store.update { s -> s.copy(waits = s.waits.filter { !(it.id == id && it.player == pl.id) }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }

    /**
     * Le caselle che si sono liberate: a chi aspetta arriva l'avviso (una volta), e la sua attesa resta "liberata"
     * finché non prenota o la casella passa. Le attese di caselle già cominciate si tolgono.
     */
    fun checkWaits(now: Long = store.now()) {
        val freed = store.update { s ->
            val alive = s.waits.filter { it.start > now }
            val news = mutableListOf<Pair<Wait, String>>()
            val next = alive.map { w ->
                if (w.freedAt != null) {
                    // Liberata ma ripresa da un altro: si torna ad aspettare.
                    if (CourtOnline.freedCourt(s.sync, s.bookings, w, now) == null) w.copy(freedAt = null, freedCourt = null) else w
                } else {
                    val court = CourtOnline.freedCourt(s.sync, s.bookings, w, now)
                    if (court == null) w else w.copy(freedAt = now, freedCourt = court).also { news += it to court }
                }
            }
            s.copy(waits = next) to news.toList()
        }
        for ((w, court) in freed) push(w.player, ttl = ((w.start - now) / 1000).toInt().coerceAtLeast(60)) { PushTexts.freed(it.lang, w, court, store.state.sync.timeZone) }
    }

    private fun logout(pl: Player, token: String): Resp {
        val h = Secrets.hash(token)
        store.update { s -> s.copy(players = s.players.map { if (it.id == pl.id) it.copy(tokens = it.tokens - h) else it }) to Unit }
        return ok(SrvOk.serializer(), SrvOk())
    }
}

/** Troppi tentativi sbagliati dallo stesso indirizzo: 20 in 15 minuti, poi si aspetta. */
class Limiter(private val max: Int = 20, private val windowMs: Long = 15 * 60_000L, private val clock: () -> Long = System::currentTimeMillis) {
    private val fails = HashMap<String, MutableList<Long>>()

    @Synchronized fun fail(ip: String) { fails.getOrPut(ip) { mutableListOf() } += clock() }

    @Synchronized fun blocked(ip: String): Boolean {
        val now = clock()
        val list = fails[ip] ?: return false
        list.removeAll { now - it > windowMs }
        if (list.isEmpty()) fails.remove(ip)
        return list.size >= max
    }
}

