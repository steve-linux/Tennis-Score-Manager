// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.arena

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import com.tennis.scoremanager.video.PoseAnalyzer
import com.tennis.scoremanager.video.PoseModel
import com.tennis.scoremanager.data.ServePose
import java.io.Closeable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * TSM Arena, spostamenti col corpo: la fotocamera del telefono (appoggiato sotto la TV, rivolto verso chi gioca)
 * guarda il giocatore e il modello del corpo ([PoseAnalyzer], Lightning) ne trova busto e anche. Da lì dove sta il
 * giocatore nell'inquadratura, da un bordo all'altro: i bordi dell'immagine sono le righe laterali del campo, a
 * qualsiasi distanza dal telefono. Va avanti da solo finché non si chiude.
 */
class ArenaTracker(
    private val context: Context,
    /** La fotocamera dietro (la più larga che c'è) invece di quella davanti: inquadra di più, ma lo schermo guarda la TV. */
    private val back: Boolean = false,
    private val onPos: (Pos) -> Unit,
) : Closeable {

    /**
     * [seen]: il busto si vede; [x]: dove sta nell'inquadratura, da -0,5 (bordo alla sua sinistra) a +0,5 (alla sua
     * destra), 0 al centro; [fps]: immagini guardate al secondo (sotto le 8 l'avatar segue in ritardo).
     */
    data class Pos(val seen: Boolean, val x: Double, val fps: Double)

    /** Destra e sinistra invertite (se la fotocamera del telefono dà l'immagine a specchio). */
    @Volatile var flip = false

    /**
     * Anteprima per la schermata (null = non serve): ogni immagine guardata, piccola, e i 17 punti del corpo nelle sue
     * coordinate (x, y, sicurezza). La bitmap è nuova ogni volta: chi la riceve la tiene finché vuole.
     */
    @Volatile var onPreview: ((Bitmap, Array<FloatArray>) -> Unit)? = null

    private val thread = HandlerThread("arena-camera").apply { start() }
    private val handler = Handler(thread.looper)
    private val work = Executors.newSingleThreadExecutor { r ->
        // Si gioca adesso: il modello deve girare sui processori veloci, non in sottofondo.
        Thread({ android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_DISPLAY); r.run() }, "arena-pose")
    }
    private val busy = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)
    private var device: CameraDevice? = null
    private var session: CameraCaptureSession? = null
    private var reader: ImageReader? = null
    private var analyzer: PoseAnalyzer? = null
    private var sensorRotation = 0
    private var front = true
    /** Come è girato il telefono adesso (0, 90, 180, 270), dal sensore: la schermata resta sempre in verticale. */
    @Volatile private var deviceDeg = 0
    private val orientation = object : android.view.OrientationEventListener(context) {
        override fun onOrientationChanged(deg: Int) {
            if (deg != ORIENTATION_UNKNOWN) deviceDeg = ((deg + 45) / 90 * 90) % 360
        }
    }

    /** Di quanto girare l'immagine del sensore per averla dritta, col telefono come sta adesso (come per le foto). */
    private fun rotation(): Int = if (front) (sensorRotation - deviceDeg + 360) % 360 else (sensorRotation + deviceDeg) % 360

    /** Immagine a specchio nell'anteprima (fotocamera davanti, come uno specchio). */
    val mirrored: Boolean get() = front
    private var smooth: Double? = null
    private var lastAt = 0L
    private var speed = 0.0
    private val times = ArrayDeque<Long>()

    /**
     * Apre la fotocamera davanti, o quella dietro più larga (se [back]); se non c'è, la prima. False se non si può
     * (niente fotocamera, modello mancante).
     */
    @SuppressLint("MissingPermission")
    fun start(): Boolean = runCatching {
        // Lightning (dal vivo: Thunder, quello dell'analisi del servizio, è troppo lento).
        analyzer = PoseAnalyzer(context, PoseModel.Lightning.file(context))
        val cm = context.getSystemService(CameraManager::class.java)
        val facing = if (back) CameraCharacteristics.LENS_FACING_BACK else CameraCharacteristics.LENS_FACING_FRONT
        // Tra quelle girate dalla parte giusta, la più larga (il grandangolo, se il telefono lo fa vedere).
        val id = cm.cameraIdList.filter { cm.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == facing }
            .maxByOrNull { fieldOfView(cm.getCameraCharacteristics(it)) }
            ?: cm.cameraIdList.firstOrNull() ?: return false
        val ch = cm.getCameraCharacteristics(id)
        front = ch.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
        sensorRotation = ch.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
        // Le fotocamere "logiche" scendono sotto l'1x passando al grandangolo: si va al più largo possibile.
        val minZoom = if (android.os.Build.VERSION.SDK_INT >= 30) ch.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)?.lower else null
        orientation.enable()
        val sizes = ch.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)!!.getOutputSizes(ImageFormat.YUV_420_888)
        // Piccola: il modello guarda comunque un quadrato di 256 punti.
        val size = sizes.filter { it.width <= 640 && it.height <= 640 }.maxByOrNull { it.width * it.height }
            ?: sizes.minBy { it.width * it.height }
        val r = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 2)
        r.setOnImageAvailableListener({ onImage(it) }, handler)
        reader = r
        open(cm, id, r, minZoom, 0)
        true
    }.onFailure { android.util.Log.w("ArenaTracker", "fotocamera non partita", it) }.getOrDefault(false)

    /**
     * Apre la fotocamera; se è ancora occupata (cambiando fotocamera la vecchia si chiude un attimo dopo) riprova
     * fino a 5 volte, mezzo secondo dopo l'altra.
     */
    @SuppressLint("MissingPermission")
    private fun open(cm: CameraManager, id: String, r: ImageReader, minZoom: Float?, attempt: Int) {
        if (closed.get()) return
        fun retry(e: Throwable?) {
            if (e != null) android.util.Log.w("ArenaTracker", "fotocamera $id occupata (tentativo ${attempt + 1})", e)
            if (attempt < 5 && !closed.get()) handler.postDelayed({ open(cm, id, r, minZoom, attempt + 1) }, 500)
        }
        try { cm.openCamera(id, object : CameraDevice.StateCallback() {
            override fun onOpened(d: CameraDevice) {
                if (closed.get()) return d.close()
                device = d
                @Suppress("DEPRECATION")
                d.createCaptureSession(listOf(r.surface), object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(s: CameraCaptureSession) {
                        if (closed.get()) return s.close()
                        session = s
                        val req = d.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                            addTarget(r.surface)
                            if (minZoom != null && minZoom < 1f && android.os.Build.VERSION.SDK_INT >= 30) {
                                set(android.hardware.camera2.CaptureRequest.CONTROL_ZOOM_RATIO, minZoom)
                            }
                        }.build()
                        runCatching { s.setRepeatingRequest(req, null, handler) }
                    }

                    override fun onConfigureFailed(s: CameraCaptureSession) = s.close()
                }, handler)
            }

            override fun onDisconnected(d: CameraDevice) = d.close()
            override fun onError(d: CameraDevice, error: Int) {
                d.close()
                retry(null)
            }
        }, handler) } catch (e: Exception) {
            retry(e)
        }
    }

    /** Solo la luminosità (piano Y): al modello basta, e la conversione costa poco. Un'immagine alla volta. */
    private fun onImage(r: ImageReader) {
        val img = r.acquireLatestImage() ?: return
        if (closed.get() || !busy.compareAndSet(false, true)) {
            img.close()
            return
        }
        val w = img.width
        val h = img.height
        val plane = img.planes[0]
        val buf = plane.buffer
        val stride = plane.rowStride
        val px = IntArray(w * h)
        for (y in 0 until h) {
            val row = y * stride
            for (x in 0 until w) {
                val v = buf.get(row + x).toInt() and 0xFF
                px[y * w + x] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
            }
        }
        img.close()
        work.execute {
            try {
                process(Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888))
            } finally {
                busy.set(false)
            }
        }
    }

    private fun process(raw: Bitmap) {
        val a = analyzer ?: return
        // L'immagine del sensore va girata come il telefono, in verticale o in orizzontale.
        val rot = rotation()
        val bmp = if (rot == 0) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, Matrix().apply { postRotate(rot.toFloat()) }, true)
        val kp = a.detect(bmp, PoseAnalyzer.full(bmp.width, bmp.height))
        val now = SystemClock.elapsedRealtime()
        times.addLast(now)
        while (times.size > 1 && now - times.first() > 2000) times.removeFirst()
        val fps = if (times.size > 1) (times.size - 1) * 1000.0 / (times.last() - times.first()).coerceAtLeast(1) else 0.0
        val pos = position(kp)?.let { it / bmp.width }
        onPreview?.let { cb ->
            val k = PREVIEW_W.toFloat() / bmp.width
            val small = Bitmap.createScaledBitmap(bmp, PREVIEW_W, (bmp.height * k).toInt().coerceAtLeast(1), true)
            cb(small, Array(kp.size) { i -> floatArrayOf(kp[i][0] * k, kp[i][1] * k, kp[i][2]) })
        }
        if (bmp !== raw) bmp.recycle()
        raw.recycle()
        if (pos == null) {
            lastAt = 0L
            onPos(Pos(false, smooth ?: 0.0, fps))
            return
        }
        // La fotocamera guarda chi gioca: la sua destra è la sinistra dell'immagine.
        val x = (0.5 - pos) * if (flip) -1 else 1
        val prev = smooth
        // Un po' smorzato: il modello trema di qualche pixel da un'immagine all'altra.
        val s = prev?.let { it + 0.5 * (x - it) } ?: x
        smooth = s
        // Le immagini arrivano ogni ~0,1-0,2 s: si guarda un po' avanti, nella direzione in cui ci si sta muovendo,
        // così l'avatar non resta indietro.
        if (prev != null && lastAt > 0) {
            val dt = (now - lastAt).coerceIn(30, 500) / 1000.0
            speed += 0.5 * ((s - prev) / dt - speed)
        } else speed = 0.0
        lastAt = now
        onPos(Pos(true, s + (speed * LOOK_AHEAD_S).coerceIn(-0.05, 0.05), fps))
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        orientation.disable()
        handler.post {
            runCatching { session?.close() }
            runCatching { device?.close() }
            runCatching { reader?.close() }
            thread.quitSafely()
        }
        work.execute { runCatching { analyzer?.close() } }
        work.shutdown()
    }

    companion object {
        /** Ampiezza dell'inquadratura (sul lato lungo del sensore), in radianti: per scegliere la fotocamera più larga. */
        fun fieldOfView(ch: CameraCharacteristics): Double {
            val f = ch.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.minOrNull() ?: return 0.0
            val s = ch.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE) ?: return 0.0
            return 2 * kotlin.math.atan(maxOf(s.width, s.height) / (2.0 * f))
        }

        /** Quanto avanti si guarda nel movimento, in secondi (il ritardo di un'immagine e del modello). */
        const val LOOK_AHEAD_S = 0.08

        /** Larghezza dell'anteprima, in pixel. */
        const val PREVIEW_W = 240

        /** Le ossa da disegnare nell'anteprima: coppie di punti di MoveNet. */
        val BONES = listOf(
            5 to 6, 5 to 7, 7 to 9, 6 to 8, 8 to 10, 5 to 11, 6 to 12, 11 to 12, 11 to 13, 13 to 15, 12 to 14, 14 to 16, 0 to 5, 0 to 6,
        )

        /**
         * Dove sta il giocatore nell'immagine, in pixel dal bordo sinistro: il centro di spalle e anche. Null se il busto
         * non si vede abbastanza (servono almeno una spalla e un'anca).
         */
        fun position(kp: Array<FloatArray>): Double? {
            fun ok(i: Int) = kp[i][2] >= ServePose.MIN_SCORE
            val sh = listOf(ServePose.L_SHOULDER, ServePose.R_SHOULDER).filter(::ok)
            val hp = listOf(ServePose.L_HIP, ServePose.R_HIP).filter(::ok)
            if (sh.isEmpty() || hp.isEmpty()) return null
            return (sh + hp).map { kp[it][0].toDouble() }.average()
        }
    }
}
