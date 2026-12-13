// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.wear

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.os.BatteryManager
import android.os.ParcelUuid

/**
 * L'orologio come braccialetto TSM: un server GATT col servizio dei braccialetti e la pubblicità Bluetooth che
 * l'app cerca. [onUpdate] riceve quello che il telefono vuole mostrare; [onLink] dice se il telefono è collegato.
 * I permessi Bluetooth li chiede l'attività prima di [start].
 */
@SuppressLint("MissingPermission")
class WatchBand(
    private val context: Context,
    private val onUpdate: (WatchProtocol.Update) -> Unit,
    private val onLink: (Boolean) -> Unit,
    /** Impostazioni da far leggere al telefono (CONFIG, come il braccialetto). */
    private val configText: () -> String = { "" },
    /** Il telefono ha scritto le impostazioni. */
    private val onConfig: (String) -> Unit = {},
) {
    private val manager = context.getSystemService(BluetoothManager::class.java)
    private var server: BluetoothGattServer? = null
    private val subscribers = mutableSetOf<BluetoothDevice>()
    /** Telefoni che ascoltano il battito (la sezione «Fasce cardio» di TSM, come per una fascia). */
    private val heartSubscribers = mutableSetOf<BluetoothDevice>()
    /** Telefoni che ascoltano l'inizio dei colpi (TSM Arena). */
    private val swingSubscribers = mutableSetOf<BluetoothDevice>()
    private var swingChar: BluetoothGattCharacteristic? = null
    private var swingSeq = 0
    /** Telefoni che ascoltano i colpi riconosciuti e le impostazioni. */
    private val strokeSubscribers = mutableSetOf<BluetoothDevice>()
    private val configSubscribers = mutableSetOf<BluetoothDevice>()
    private var strokeChar: BluetoothGattCharacteristic? = null
    private var configChar: BluetoothGattCharacteristic? = null
    /** MTU per telefono: una notifica più lunga si tronca e il telefono la rilegge intera. */
    private val mtus = mutableMapOf<BluetoothDevice, Int>()
    /** Come l'id di accensione del braccialetto: cambia a ogni avvio dell'app. */
    private val boot = java.security.SecureRandom().nextInt()
    private var seq = 0
    private lateinit var event: BluetoothGattCharacteristic
    private var heartChar: BluetoothGattCharacteristic? = null

    private val advertiseCallback = object : AdvertiseCallback() {}

    private val callback = object : BluetoothGattServerCallback() {
        override fun onConnectionStateChange(device: BluetoothDevice, status: Int, newState: Int) {
            if (newState != android.bluetooth.BluetoothProfile.STATE_CONNECTED) {
                subscribers.remove(device)
                heartSubscribers.remove(device)
                swingSubscribers.remove(device)
                strokeSubscribers.remove(device)
                configSubscribers.remove(device)
                mtus.remove(device)
            }
            onLink(subscribers.isNotEmpty() || newState == android.bluetooth.BluetoothProfile.STATE_CONNECTED)
        }

        override fun onCharacteristicReadRequest(device: BluetoothDevice, requestId: Int, offset: Int, c: BluetoothGattCharacteristic) {
            val value = when (c.uuid) {
                WatchProtocol.BATTERY_LEVEL -> byteArrayOf(battery().toByte())
                WatchProtocol.CONFIG -> configText().toByteArray(Charsets.US_ASCII)
                else -> ByteArray(0)
            }
            server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value.drop(offset).toByteArray())
        }

        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice, requestId: Int, c: BluetoothGattCharacteristic, preparedWrite: Boolean, responseNeeded: Boolean, offset: Int, value: ByteArray,
        ) {
            if (c.uuid == WatchProtocol.DISPLAY) WatchProtocol.parse(String(value, Charsets.US_ASCII))?.let(onUpdate)
            if (c.uuid == WatchProtocol.CONFIG) onConfig(String(value, Charsets.US_ASCII))
            if (responseNeeded) server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
        }

        override fun onDescriptorWriteRequest(
            device: BluetoothDevice, requestId: Int, d: BluetoothGattDescriptor, preparedWrite: Boolean, responseNeeded: Boolean, offset: Int, value: ByteArray,
        ) {
            // Il telefono accende le notifiche dei tasti: da qui i tocchi arrivano.
            if (d.uuid == WatchProtocol.CCCD && d.characteristic.uuid == WatchProtocol.EVENT) {
                if (value.contentEquals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)) subscribers += device else subscribers -= device
                onLink(subscribers.isNotEmpty())
            }
            if (d.uuid == WatchProtocol.CCCD && d.characteristic.uuid == WatchProtocol.SWING) {
                if (value.contentEquals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)) swingSubscribers += device else swingSubscribers -= device
            }
            if (d.uuid == WatchProtocol.CCCD && d.characteristic.uuid == WatchProtocol.STROKE) {
                if (value.contentEquals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)) strokeSubscribers += device else strokeSubscribers -= device
            }
            if (d.uuid == WatchProtocol.CCCD && d.characteristic.uuid == WatchProtocol.CONFIG) {
                if (value.contentEquals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)) configSubscribers += device else configSubscribers -= device
            }
            if (d.uuid == WatchProtocol.CCCD && d.characteristic.uuid == WatchProtocol.HEART_MEASUREMENT) {
                if (value.contentEquals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)) heartSubscribers += device else heartSubscribers -= device
            }
            if (responseNeeded) server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
        }

        override fun onDescriptorReadRequest(device: BluetoothDevice, requestId: Int, offset: Int, d: BluetoothGattDescriptor) {
            val on = (device in subscribers && d.characteristic.uuid == WatchProtocol.EVENT) ||
                (device in heartSubscribers && d.characteristic.uuid == WatchProtocol.HEART_MEASUREMENT) ||
                (device in swingSubscribers && d.characteristic.uuid == WatchProtocol.SWING) ||
                (device in strokeSubscribers && d.characteristic.uuid == WatchProtocol.STROKE) ||
                (device in configSubscribers && d.characteristic.uuid == WatchProtocol.CONFIG)
            server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0,
                if (on) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE)
        }

        override fun onMtuChanged(device: BluetoothDevice, mtu: Int) {
            mtus[device] = mtu
        }
    }

    private fun battery(): Int = context.getSystemService(BatteryManager::class.java)?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100

    /**
     * false = Bluetooth spento o senza pubblicità (alcuni orologi non la fanno). [heart] = offrire anche il servizio
     * cardio standard (c'è il sensore e il permesso): il telefono vede l'orologio anche tra le fasce.
     */
    fun start(heart: Boolean, swings: Boolean): Boolean {
        val adapter = manager?.adapter ?: return false
        if (!adapter.isEnabled) return false
        val advertiser = adapter.bluetoothLeAdvertiser ?: return false
        val s = manager.openGattServer(context, callback) ?: return false
        server = s
        event = BluetoothGattCharacteristic(
            WatchProtocol.EVENT, BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_READ, BluetoothGattCharacteristic.PERMISSION_READ,
        ).apply { addDescriptor(BluetoothGattDescriptor(WatchProtocol.CCCD, BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE)) }
        val display = BluetoothGattCharacteristic(
            WatchProtocol.DISPLAY, BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE, BluetoothGattCharacteristic.PERMISSION_WRITE,
        )
        // SWING solo se c'è il giroscopio: il telefono lo attiva da solo se lo trova (come col firmware 2.5).
        val sw = if (swings) BluetoothGattCharacteristic(WatchProtocol.SWING, BluetoothGattCharacteristic.PROPERTY_NOTIFY, 0).apply {
            addDescriptor(BluetoothGattDescriptor(WatchProtocol.CCCD, BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE))
        } else null
        swingChar = sw
        // Colpi e impostazioni come il firmware 2.4 (anche questi solo col giroscopio): il telefono mostra la
        // calibrazione dell'orologio come quella di un braccialetto.
        val st = if (swings) notifyChar(WatchProtocol.STROKE) else null
        val cfg = if (swings) BluetoothGattCharacteristic(
            WatchProtocol.CONFIG,
            BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_NOTIFY,
            BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE,
        ).apply { addDescriptor(BluetoothGattDescriptor(WatchProtocol.CCCD, BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE)) } else null
        strokeChar = st
        configChar = cfg
        s.addService(BluetoothGattService(WatchProtocol.SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply {
            addCharacteristic(event)
            addCharacteristic(display)
            sw?.let { addCharacteristic(it) }
            cfg?.let { addCharacteristic(it) }
            st?.let { addCharacteristic(it) }
        })
        val level = BluetoothGattCharacteristic(WatchProtocol.BATTERY_LEVEL, BluetoothGattCharacteristic.PROPERTY_READ, BluetoothGattCharacteristic.PERMISSION_READ)
        s.addService(BluetoothGattService(WatchProtocol.BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply { addCharacteristic(level) })
        if (heart) {
            val hr = BluetoothGattCharacteristic(WatchProtocol.HEART_MEASUREMENT, BluetoothGattCharacteristic.PROPERTY_NOTIFY, 0).apply {
                addDescriptor(BluetoothGattDescriptor(WatchProtocol.CCCD, BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE))
            }
            heartChar = hr
            s.addService(BluetoothGattService(WatchProtocol.HEART_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply { addCharacteristic(hr) })
        }
        // Il nome resta quello dell'orologio (es. "Galaxy Watch"): è quello che l'app mostra tra i braccialetti trovati.
        advertiser.startAdvertising(
            AdvertiseSettings.Builder().setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY).setConnectable(true).setTimeout(0).build(),
            // Servizio TSM (128 bit) e, col sensore, quello cardio (16 bit): ci stanno insieme nei 31 byte.
            AdvertiseData.Builder().addServiceUuid(ParcelUuid(WatchProtocol.SERVICE))
                .apply { if (heart) addServiceUuid(ParcelUuid(WatchProtocol.HEART_SERVICE)) }
                .setIncludeDeviceName(false).build(),
            AdvertiseData.Builder().setIncludeDeviceName(true).build(),
            advertiseCallback,
        )
        return true
    }

    /** Un tocco: punto (o annulla) a chi ha l'orologio. false = nessun telefono in ascolto. */
    fun send(type: Int, extra: Int? = null): Boolean {
        val s = server ?: return false
        if (subscribers.isEmpty()) return false
        seq = (seq + 1) and 0xFF
        val value = WatchProtocol.event(type, seq, extra)
        for (d in subscribers.toList()) {
            if (android.os.Build.VERSION.SDK_INT >= 33) s.notifyCharacteristicChanged(d, event, false, value)
            else @Suppress("DEPRECATION") { event.value = value; s.notifyCharacteristicChanged(d, event, false) }
        }
        return true
    }

    /** Inizio di un colpo ai telefoni che lo ascoltano (TSM Arena). */
    fun sendSwing(sw: SwingDetector.Swing) {
        val s = server ?: return
        val c = swingChar ?: return
        swingSeq = (swingSeq + 1) and 0xFF
        val value = WatchProtocol.swing(swingSeq, sw, boot)
        for (d in swingSubscribers.toList()) {
            if (android.os.Build.VERSION.SDK_INT >= 33) s.notifyCharacteristicChanged(d, c, false, value)
            else @Suppress("DEPRECATION") { c.value = value; s.notifyCharacteristicChanged(d, c, false) }
        }
    }

    private fun notifyChar(uuid: java.util.UUID) = BluetoothGattCharacteristic(uuid, BluetoothGattCharacteristic.PROPERTY_NOTIFY, 0).apply {
        addDescriptor(BluetoothGattDescriptor(WatchProtocol.CCCD, BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE))
    }

    private fun notifyAll(devices: Set<BluetoothDevice>, c: BluetoothGattCharacteristic, value: ByteArray) {
        val s = server ?: return
        for (d in devices.toList()) {
            if (android.os.Build.VERSION.SDK_INT >= 33) s.notifyCharacteristicChanged(d, c, false, value)
            else @Suppress("DEPRECATION") { c.value = value; s.notifyCharacteristicChanged(d, c, false) }
        }
    }

    /** Colpo riconosciuto ai telefoni che lo ascoltano (come il firmware 2.4). */
    fun sendStroke(index: Int, r: StrokeClassifier.Result, sw: StrokeSwing) {
        val c = strokeChar ?: return
        notifyAll(strokeSubscribers, c, WatchProtocol.stroke(index, r, sw, boot))
    }

    /** Impostazioni cambiate (esempi, calibrazione): il telefono le riceve; se non stanno nell'MTU le rilegge. */
    fun publishConfig() {
        val c = configChar ?: return
        val full = configText().toByteArray(Charsets.US_ASCII)
        for (d in configSubscribers.toList()) {
            val max = (mtus[d] ?: 23) - 3
            notifyAll(setOf(d), c, if (full.size > max) full.copyOf(max) else full)
        }
    }

    /** Battito ai telefoni che lo ascoltano (come una fascia toracica). */
    fun sendHeart(bpm: Int, contact: Boolean) {
        val s = server ?: return
        val c = heartChar ?: return
        val value = WatchProtocol.heart(bpm, contact)
        for (d in heartSubscribers.toList()) {
            if (android.os.Build.VERSION.SDK_INT >= 33) s.notifyCharacteristicChanged(d, c, false, value)
            else @Suppress("DEPRECATION") { c.value = value; s.notifyCharacteristicChanged(d, c, false) }
        }
    }

    fun stop() {
        runCatching { manager?.adapter?.bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback) }
        runCatching { server?.close() }
        server = null
        subscribers.clear()
        heartSubscribers.clear()
        swingSubscribers.clear()
        strokeSubscribers.clear()
        configSubscribers.clear()
    }
}
