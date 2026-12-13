// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.tv

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import android.util.Log
import com.tennis.scoremanager.R
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.core.content.edit

/**
 * Piccolo server web sul telefono dell'arbitro, attivo solo con il tabellone TV acceso.
 *   /        la pagina del tabellone (assets/scoreboard.html)
 *   /events  aggiornamenti in diretta (Server-Sent Events): un JSON a ogni punto e ogni 5 secondi
 *   /state   l'ultimo JSON (serve anche alla ricerca automatica del telefono-tabellone)
 *   /arena         il gioco TSM Arena (assets/arena.html), coi braccialetti come racchette
 *   /arena/events  colpi e impostazioni del gioco (Server-Sent Events), separati da quelli del tabellone
 * Solo lettura: dal tabellone non si può cambiare niente, e risponde solo alla rete locale (non ai dati mobili).
 * Si annuncia sulla rete come "_tsm._tcp" e tiene agganciata la rete Wi-Fi anche se non ha internet
 * (hotspot dell'altro telefono).
 */
class TvServer(context: Context) {

    /**
     * TSM Arena: frase dell'arbitro chiesta dalla pagina del gioco (GET /arena/say?t=...). La dice il telefono con la
     * voce delle partite, non la TV (nella WebView della TV la sintesi vocale non c'è).
     */
    @Volatile var onArenaSay: ((String) -> Unit)? = null

    /** Cartella delle foto dei giocatori (la stessa di Storage). */
    private val photoDir = File(context.filesDir, "players")
    /** Ritratti di uomo e di donna per chi non ha la foto, dalle risorse dell'app. */
    private val avatars: Map<String, ByteArray> = mapOf("man" to R.drawable.avatar_man, "woman" to R.drawable.avatar_woman).mapValues { (_, id) ->
        runCatching { context.resources.openRawResource(id).use { it.readBytes() } }.getOrDefault(ByteArray(0))
    }

    companion object {
        const val PORT = 8080
        const val SERVICE_TYPE = "_tsm._tcp"
        /** Intestazione di /state con l'identità del telefono (vedi [ScoreboardFinder]). */
        const val ID_HEADER = "X-TSM-Id"
        private const val MAX_STREAMS = 12
        /** Scrittura ferma da tanto = tabellone sparito senza chiudere: si chiude il collegamento. */
        private const val WRITE_TIMEOUT_MS = 20_000L
        /** Linux: chiude la connessione se i dati inviati restano senza conferma per troppo tempo. */
        private const val TCP_USER_TIMEOUT = 18
        private const val STOP = "\u0000stop"
        private val PHOTO_NAME = Regex("[0-9a-f]{40}\\.jpg")
        private const val TAG = "TvServer"
        private val REPLAY_PATH = Regex("^/replay/([0-9a-z]+)/(\\d+)\\.mp4$")
        private val DRILL_PATH = Regex("^/drill/([0-9a-z]+)/(\\d+)\\.png$")
        /** File del gioco TSM Arena (grafica 3D e modello del giocatore), da assets/arena/. */
        private val ARENA_FILE = Regex("^/arena/([a-z0-9_-]+\\.(js|glb))$")
        private val RANGE = Regex("bytes=(\\d*)-(\\d*)")

        /**
         * Chi può collegarsi: solo la rete locale (Wi-Fi, hotspot, USB). Il server ascolta su tutte le interfacce
         * (il telefono può essere lui l'hotspot), quindi si scartano i dati mobili, IPv6 pubblico compreso.
         * Niente 100.64/10: lo usano gli operatori mobili (CGNAT), non gli hotspot Android né iPhone.
         */
        fun isLocalPeer(a: InetAddress): Boolean {
            val b = a.address
            // IPv4 scritto in IPv6 (::ffff:192.168.43.5)
            if (a is Inet6Address && b.size == 16 && (0 until 10).all { b[it] == 0.toByte() } && b[10] == (-1).toByte() && b[11] == (-1).toByte()) {
                return isLocalPeer(InetAddress.getByAddress(b.copyOfRange(12, 16)))
            }
            return a.isLoopbackAddress || a.isLinkLocalAddress || a.isSiteLocalAddress ||
                (a is Inet6Address && (b[0].toInt() and 0xFE) == 0xFC)  // IPv6 locale (ULA, fc00::/7)
        }

        /**
         * Indirizzi IPv4 locali del telefono, prima Wi-Fi e hotspot. Esclusi i dati mobili e le VPN:
         * da lì il tabellone non si raggiunge.
         */
        fun localAddresses(): List<String> = runCatching {
            NetworkInterface.getNetworkInterfaces().toList()
                .filter { it.isUp && !it.isLoopback && !skipInterface(it.name) }
                .sortedBy { interfaceRank(it.name) }
                .flatMap { nif ->
                    nif.inetAddresses.toList().filterIsInstance<Inet4Address>()
                        .filter { it.isSiteLocalAddress }
                        .mapNotNull { it.hostAddress }
                }
                .distinct()
        }.getOrDefault(emptyList())

        private fun skipInterface(name: String): Boolean =
            listOf("rmnet", "r_rmnet", "ccmni", "v4-", "dummy", "tun", "ppp", "ipsec", "clat").any { name.startsWith(it) }

        /** wlan0 = collegato a una rete; swlan/ap/wlan1 = hotspot di questo telefono; poi USB ed Ethernet. */
        private fun interfaceRank(name: String): Int = when {
            name == "wlan0" -> 0
            name.startsWith("swlan") || name.startsWith("ap") || name.startsWith("softap") || name.startsWith("wlan") -> 1
            name.startsWith("rndis") || name.startsWith("usb") || name.startsWith("eth") -> 2
            else -> 3
        }
    }

    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pool = Executors.newCachedThreadPool()

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running
    private val _port = MutableStateFlow<Int?>(null)
    val port: StateFlow<Int?> = _port
    private val _clients = MutableStateFlow(0)
    /** Tabelloni collegati in questo momento. */
    val clients: StateFlow<Int> = _clients
    private val _arenaClients = MutableStateFlow(0)
    /** Schermi collegati al gioco TSM Arena in questo momento. */
    val arenaClients: StateFlow<Int> = _arenaClients
    private val _addresses = MutableStateFlow<List<String>>(emptyList())
    val addresses: StateFlow<List<String>> = _addresses

    /** Un tabellone collegato a /events. */
    private class Stream(val socket: Socket) {
        val queue = LinkedBlockingQueue<String>()
        /** Da quando è ferma la scrittura in corso (0 = non sta scrivendo). */
        @Volatile var writingSince = 0L

        fun close() {
            queue.offer(STOP)
            runCatching { socket.close() }  // sblocca anche una scrittura ferma
        }
    }

    @Volatile private var latest: String = "{}"
    @Volatile private var server: ServerSocket? = null
    /** Modifiche ed elenco dei collegati sotto synchronized(streams), così il numero mostrato resta giusto. */
    private val streams = CopyOnWriteArrayList<Stream>()
    /** Schermi del gioco TSM Arena (/arena/events), sotto synchronized(arenaStreams). */
    private val arenaStreams = CopyOnWriteArrayList<Stream>()
    /** Impostazioni del gioco: le riceve per prime ogni schermo che si collega. */
    @Volatile private var arenaLatest: String = "{}"
    private val arenaPage: ByteArray by lazy { app.assets.open("arena.html").use { it.readBytes() } }
    /** File di assets/arena/ già letti (grafica 3D ~0,7 MB): si leggono una volta sola. */
    private val arenaFiles = java.util.concurrent.ConcurrentHashMap<String, ByteArray>()
    private var addressJob: Job? = null
    private var watchdogJob: Job? = null
    private var nsdListener: NsdManager.RegistrationListener? = null
    private var wifiCallback: ConnectivityManager.NetworkCallback? = null
    private val page: ByteArray by lazy { app.assets.open("scoreboard.html").use { it.readBytes() } }
    /** Identità di questo telefono: dopo un'interruzione il telefono-tabellone lo ritrova anche se l'indirizzo è cambiato. */
    private val serverId: String by lazy {
        val prefs = app.getSharedPreferences("tv_server", Context.MODE_PRIVATE)
        prefs.getString("id", null) ?: java.util.UUID.randomUUID().toString().take(8).also { prefs.edit { putString("id", it)} }
    }

    /** Indirizzo da mostrare e da mettere nel QR, es. http://192.168.43.1:8080/ (null = nessuna rete locale). */
    fun url(address: String? = _addresses.value.firstOrNull()): String? {
        val p = _port.value ?: return null
        return address?.let { "http://$it:$p/" }
    }

    @Synchronized
    fun start() {
        if (server != null) return
        val socket = (PORT until PORT + 10).firstNotNullOfOrNull { p ->
            runCatching { ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(p)) } }.getOrNull()
        } ?: run {
            Log.w(TAG, "Nessuna porta libera tra $PORT e ${PORT + 9}")
            return
        }
        server = socket
        _port.value = socket.localPort
        _running.value = true
        pool.execute { acceptLoop(socket) }
        registerNsd(socket.localPort)
        keepWifi()
        addressJob = scope.launch {
            while (isActive) {
                _addresses.value = localAddresses()
                delay(3_000)
            }
        }
        watchdogJob = scope.launch {
            while (isActive) {
                delay(5_000)
                val now = SystemClock.elapsedRealtime()
                (streams + arenaStreams).filter { it.writingSince != 0L && now - it.writingSince > WRITE_TIMEOUT_MS }.forEach {
                    Log.d(TAG, "tabellone fermo da ${WRITE_TIMEOUT_MS / 1000}\": chiuso")
                    it.close()
                }
            }
        }
        Log.i(TAG, "Tabellone su porta ${socket.localPort}")
    }

    @Synchronized
    fun stop() {
        val socket = server ?: return
        server = null
        runCatching { socket.close() }
        synchronized(streams) {
            streams.forEach { it.close() }
            streams.clear()
            _clients.value = 0
        }
        synchronized(arenaStreams) {
            arenaStreams.forEach { it.close() }
            arenaStreams.clear()
            _arenaClients.value = 0
        }
        _running.value = false
        _port.value = null
        addressJob?.cancel()
        addressJob = null
        watchdogJob?.cancel()
        watchdogJob = null
        unregisterNsd()
        releaseWifi()
    }

    /** Nuovo stato del tabellone: va subito a tutti i tabelloni collegati. */
    fun publish(json: String) {
        latest = json
        for (st in streams) {
            if (st.queue.size > 16) st.queue.clear()  // tabellone bloccato: meglio perdere i vecchi che riempire la memoria
            st.queue.offer(json)
        }
    }

    /**
     * TSM Arena: impostazioni del gioco ([keep] = le ricevono anche gli schermi che si collegano dopo) o un colpo,
     * che va solo a chi è collegato adesso. Niente coda lunga: un colpo vecchio non serve più a nessuno.
     */
    /**
     * Posizione del giocatore (molte al secondo): in coda ne resta solo l'ultima, così una TV lenta non perde per
     * strada i colpi (la coda piena si svuota).
     */
    /** Ultima immagine della fotocamera degli spostamenti di TSM Arena, piccola (JPEG); null = fotocamera spenta. */
    @Volatile var arenaCamJpeg: ByteArray? = null

    fun publishArenaPos(json: String) {
        // Si toglie dalla coda il messaggio dello stesso tipo ("pos" o "cam") non ancora mandato.
        val type = json.substringBefore(',')
        for (st in arenaStreams) {
            st.queue.removeIf { it.startsWith(type) }
            st.queue.offer(json)
        }
    }

    fun publishArena(json: String, keep: Boolean = false) {
        if (keep) arenaLatest = json
        for (st in arenaStreams) {
            if (st.queue.size > 8) st.queue.clear()
            st.queue.offer(json)
        }
    }

    // ---------------------------------------------------------------- HTTP

    private fun acceptLoop(socket: ServerSocket) {
        while (!socket.isClosed) {
            val client = try {
                socket.accept()
            } catch (e: IOException) {
                if (socket.isClosed) break
                // errore passeggero (es. troppi file aperti): si riprova, se no il tabellone sparirebbe per sempre
                Log.w(TAG, "accept: $e")
                runCatching { Thread.sleep(500) }
                continue
            }
            if (!isLocalPeer(client.inetAddress)) {
                Log.d(TAG, "rifiutato ${client.inetAddress}")
                runCatching { client.close() }
                continue
            }
            pool.execute { runCatching { handle(client) }.onFailure { Log.d(TAG, "richiesta interrotta: $it") } }
        }
    }

    private fun handle(sock: Socket) {
        sock.use { s ->
            s.soTimeout = 10_000
            s.tcpNoDelay = true
            val input = s.getInputStream()
            val requestLine = readLine(input) ?: return
            var range: String? = null
            while (true) {
                val header = readLine(input) ?: return
                if (header.isEmpty()) break
                // Il video della moviola si legge a pezzi (Range): il browser salta all'indice in fondo all'MP4.
                if (header.startsWith("Range:", ignoreCase = true)) range = header.substringAfter(':').trim()
            }
            val parts = requestLine.split(' ')
            if (parts.size < 2) return
            val method = parts[0]
            val path = parts[1].substringBefore('?')
            val out = BufferedOutputStream(s.getOutputStream())
            val head = method == "HEAD"
            if (method != "GET" && !head) {
                respond(out, "405 Method Not Allowed", "text/plain", "GET only".toByteArray(), head)
                return
            }
            when (path) {
                "/", "/index.html" -> respond(out, "200 OK", "text/html; charset=utf-8", page, head)
                "/state", "/state.json" -> respond(out, "200 OK", "application/json; charset=utf-8", latest.toByteArray(), head, "$ID_HEADER: $serverId\r\n")
                "/events" -> if (head) respond(out, "200 OK", "text/event-stream", ByteArray(0), true) else stream(s, out)
                "/favicon.ico" -> respond(out, "204 No Content", "text/plain", ByteArray(0), head)
                "/arena", "/arena/" -> respond(out, "200 OK", "text/html; charset=utf-8", arenaPage, head)
                "/arena/say" -> {
                    val text = parts[1].substringAfter('?', "").split('&').firstOrNull { it.startsWith("t=") }?.removePrefix("t=")
                        ?.let { runCatching { java.net.URLDecoder.decode(it, "UTF-8") }.getOrNull() }?.trim()?.take(200)
                    if (!head && !text.isNullOrEmpty()) onArenaSay?.invoke(text)
                    respond(out, "204 No Content", "text/plain", ByteArray(0), head)
                }
                "/arena/events" -> if (head) respond(out, "200 OK", "text/event-stream", ByteArray(0), true) else stream(s, out, arena = true)
                // Anteprima della fotocamera degli spostamenti (ultima immagine), per il riquadro sulla TV.
                "/arena/cam.jpg" -> arenaCamJpeg?.let { respond(out, "200 OK", "image/jpeg", it, head) }
                    ?: respond(out, "404 Not Found", "text/plain", ByteArray(0), head)
                else -> if (ARENA_FILE.matches(path)) {
                    val m = ARENA_FILE.matchEntire(path)!!
                    val bytes = arenaFiles.getOrPut(m.groupValues[1]) {
                        runCatching { app.assets.open("arena/" + m.groupValues[1]).use { it.readBytes() } }.getOrDefault(ByteArray(0))
                    }
                    if (bytes.isEmpty()) respond(out, "404 Not Found", "text/plain", "Not found".toByteArray(), head)
                    else respond(
                        out, "200 OK", if (m.groupValues[2] == "js") "text/javascript; charset=utf-8" else "model/gltf-binary", bytes, head,
                    )
                } else if (path.startsWith("/replay/")) {
                    serveReplay(out, path, range, head)
                } else if (path.startsWith("/drill/")) {
                    // I disegni dell'esercizio mandato al tabellone, già pronti in memoria.
                    val img = DRILL_PATH.matchEntire(path)?.takeIf { it.groupValues[1] == drillId }?.groupValues?.get(2)?.toIntOrNull()
                        ?.let { drillImages.getOrNull(it) }
                    if (img != null) respond(out, "200 OK", "image/png", img, head)
                    else respond(out, "404 Not Found", "text/plain", "Not found".toByteArray(), head)
                } else if (path.startsWith("/avatar/")) {
                    val img = avatars[path.removePrefix("/avatar/").removeSuffix(".webp")]?.takeIf { it.isNotEmpty() }
                    if (img != null) respond(out, "200 OK", "image/webp", img, head)
                    else respond(out, "404 Not Found", "text/plain", "Not found".toByteArray(), head)
                } else {
                    // Foto dei giocatori: solo nomi di file come li scrive Storage (sha1 del nome + .jpg).
                    val photo = path.removePrefix("/photo/").takeIf { path.startsWith("/photo/") && PHOTO_NAME.matches(it) }
                        ?.let { File(photoDir, it) }?.takeIf { it.isFile }
                    if (photo != null) respond(out, "200 OK", "image/jpeg", photo.readBytes(), head)
                    else respond(out, "404 Not Found", "text/plain", "Not found".toByteArray(), head)
                }
            }
        }
    }

    /** Esercizio mandato al tabellone: [drillId] e i suoi disegni in PNG (vuoto = nessuno). */
    @Volatile var drillId: String = ""
    @Volatile var drillImages: List<ByteArray> = emptyList()

    /** Moviola mandata al tabellone: [replayId] e i suoi pezzi (vuoto = nessuna). */
    @Volatile var replayId: String = ""
    @Volatile var replayFiles: List<File> = emptyList()

    /** /replay/<id>/<n>.mp4, anche a pezzi ("Range: bytes=a-b"), solo per la moviola in corso. */
    private fun serveReplay(out: OutputStream, path: String, range: String?, head: Boolean) {
        val m = REPLAY_PATH.matchEntire(path)
        val f = m?.takeIf { it.groupValues[1] == replayId }?.groupValues?.get(2)?.toIntOrNull()
            ?.let { replayFiles.getOrNull(it) }?.takeIf { it.isFile }
        if (f == null) {
            respond(out, "404 Not Found", "text/plain", "Not found".toByteArray(), head)
            return
        }
        val size = f.length()
        val r = range?.let { RANGE.find(it) }
        var from = 0L
        var to = size - 1
        if (r != null) {
            val (a, b) = r.destructured
            if (a.isNotEmpty()) from = a.toLong()
            if (b.isNotEmpty()) to = minOf(b.toLong(), size - 1)
            // "bytes=-500": gli ultimi 500 byte.
            if (a.isEmpty() && b.isNotEmpty()) {
                from = maxOf(0L, size - b.toLong())
                to = size - 1
            }
        }
        if (from > to || from >= size) {
            respond(out, "416 Range Not Satisfiable", "text/plain", ByteArray(0), head, "Content-Range: bytes */$size\r\n")
            return
        }
        val body = java.io.RandomAccessFile(f, "r").use { raf ->
            raf.seek(from)
            ByteArray((to - from + 1).toInt()).also { raf.readFully(it) }
        }
        if (r != null) {
            respond(out, "206 Partial Content", "video/mp4", body, head, "Accept-Ranges: bytes\r\nContent-Range: bytes $from-$to/$size\r\n")
        } else {
            respond(out, "200 OK", "video/mp4", body, head, "Accept-Ranges: bytes\r\n")
        }
    }

    /** Riga della richiesta HTTP (max 4 KB), senza \r\n; null = connessione chiusa. */
    private fun readLine(input: InputStream): String? {
        val sb = StringBuilder()
        while (sb.length < 4096) {
            val c = input.read()
            if (c < 0) return if (sb.isEmpty()) null else sb.toString()
            if (c == '\n'.code) return sb.toString().trimEnd('\r')
            sb.append(c.toChar())
        }
        return sb.toString()
    }

    private fun respond(out: OutputStream, status: String, type: String, body: ByteArray, head: Boolean, extra: String = "") {
        val headers = "HTTP/1.1 $status\r\n" +
            "Content-Type: $type\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Cache-Control: no-store\r\n" +
            "Access-Control-Allow-Origin: *\r\n" +
            extra +
            "Connection: close\r\n\r\n"
        out.write(headers.toByteArray(Charsets.ISO_8859_1))
        if (!head) out.write(body)
        out.flush()
    }

    /**
     * Flusso SSE: lo stato attuale subito, poi ogni aggiornamento; un commento ogni 15" se tutto tace.
     * Un tabellone sparito senza chiudere (Wi-Fi caduto) non tiene il posto per sempre: buffer piccolo e
     * TCP_USER_TIMEOUT fanno fallire presto la scrittura, il controllo chiude chi resta fermo, e a posti esauriti
     * si libera il collegamento più vecchio invece di rifiutare il nuovo.
     */
    private fun stream(s: Socket, out: OutputStream, arena: Boolean = false) {
        val st = Stream(s)
        val list = if (arena) arenaStreams else streams
        val count = if (arena) _arenaClients else _clients
        synchronized(list) {
            while (list.size >= MAX_STREAMS) list.removeAt(0).close()
            list += st
            count.value = list.size
        }
        try {
            s.soTimeout = 0
            s.sendBufferSize = 16 * 1024
            runCatching {
                ParcelFileDescriptor.fromSocket(s).use { Os.setsockoptInt(it.fileDescriptor, OsConstants.IPPROTO_TCP, TCP_USER_TIMEOUT, 30_000) }
            }
            send(
                st, out,
                "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: text/event-stream; charset=utf-8\r\n" +
                    "Cache-Control: no-store\r\n" +
                    "Access-Control-Allow-Origin: *\r\n" +
                    "Connection: keep-alive\r\n\r\n" +
                    "retry: 2000\n\n" +
                    "data: ${if (arena) arenaLatest else latest}\n\n",
            )
            while (server != null) {
                val msg = st.queue.poll(15, TimeUnit.SECONDS)
                if (msg == STOP) break
                // Il ping è un evento con nome (non un commento): le pagine lo vedono e, se non arriva più (telefono
                // riavviato senza chiudere la connessione), si ricollegano da sole; onmessage lo ignora.
                send(st, out, if (msg == null) "event: ping\ndata: 1\n\n" else "data: $msg\n\n")
            }
        } catch (e: IOException) {
            // tabellone chiuso o fuori portata: se ne va da solo
        } finally {
            synchronized(list) {
                list -= st
                count.value = list.size
            }
        }
    }

    private fun send(st: Stream, out: OutputStream, text: String) {
        st.writingSince = SystemClock.elapsedRealtime()
        try {
            out.write(text.toByteArray(Charsets.UTF_8))
            out.flush()
        } finally {
            st.writingSince = 0L
        }
    }

    // ---------------------------------------------------------------- rete

    private fun registerNsd(port: Int) {
        val nsd = app.getSystemService(NsdManager::class.java) ?: return
        val info = NsdServiceInfo().apply {
            serviceName = "Tennis Score Manager"  // chi cerca guarda il tipo, non il nome
            serviceType = SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                Log.i(TAG, "Annunciato come ${info.serviceName}")
            }

            override fun onRegistrationFailed(info: NsdServiceInfo, error: Int) {
                Log.w(TAG, "Annuncio fallito: $error")
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {}
            override fun onUnregistrationFailed(info: NsdServiceInfo, error: Int) {}
        }
        runCatching { nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
            .onSuccess { nsdListener = listener }
            .onFailure { Log.w(TAG, "NSD", it) }
    }

    private fun unregisterNsd() {
        val l = nsdListener ?: return
        nsdListener = null
        runCatching { app.getSystemService(NsdManager::class.java)?.unregisterService(l) }
    }

    /**
     * Collegato all'hotspot di un altro telefono (senza internet) Android potrebbe lasciare la rete Wi-Fi:
     * una richiesta "Wi-Fi anche senza internet" la tiene agganciata finché il tabellone è acceso.
     */
    private fun keepWifi() {
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _addresses.value = localAddresses()
            }

            override fun onLost(network: Network) {
                _addresses.value = localAddresses()
            }
        }
        runCatching { cm.requestNetwork(request, cb) }
            .onSuccess { wifiCallback = cb }
            .onFailure { Log.w(TAG, "requestNetwork", it) }
    }

    private fun releaseWifi() {
        val cb = wifiCallback ?: return
        wifiCallback = null
        runCatching { app.getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(cb) }
    }
}
