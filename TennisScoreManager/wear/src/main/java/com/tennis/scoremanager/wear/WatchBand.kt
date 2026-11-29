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
 * l'app cerca. [onScreen] riceve quello che il telefono vuole mostrare; [onLink] dice se il telefono è collegato.
 * I permessi Bluetooth li chiede l'attività prima di [start].
 */
@SuppressLint("MissingPermission")
class WatchBand(
    private val context: Context,
    private val onScreen: (WatchProtocol.Screen) -> Unit,
    private val onLink: (Boolean) -> Unit,
) {
    private val manager = context.getSystemService(BluetoothManager::class.java)
    private var server: BluetoothGattServer? = null
    private val subscribers = mutableSetOf<BluetoothDevice>()
    private var seq = 0
    private lateinit var event: BluetoothGattCharacteristic

    private val advertiseCallback = object : AdvertiseCallback() {}

    private val callback = object : BluetoothGattServerCallback() {
        override fun onConnectionStateChange(device: BluetoothDevice, status: Int, newState: Int) {
            if (newState != android.bluetooth.BluetoothProfile.STATE_CONNECTED) subscribers.remove(device)
            onLink(subscribers.isNotEmpty() || newState == android.bluetooth.BluetoothProfile.STATE_CONNECTED)
        }

        override fun onCharacteristicReadRequest(device: BluetoothDevice, requestId: Int, offset: Int, c: BluetoothGattCharacteristic) {
            val value = when (c.uuid) {
                WatchProtocol.BATTERY_LEVEL -> byteArrayOf(battery().toByte())
                else -> ByteArray(0)
            }
            server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value.drop(offset).toByteArray())
        }

        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice, requestId: Int, c: BluetoothGattCharacteristic, preparedWrite: Boolean, responseNeeded: Boolean, offset: Int, value: ByteArray,
        ) {
            if (c.uuid == WatchProtocol.DISPLAY) WatchProtocol.parse(String(value, Charsets.US_ASCII))?.let(onScreen)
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
            if (responseNeeded) server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
        }

        override fun onDescriptorReadRequest(device: BluetoothDevice, requestId: Int, offset: Int, d: BluetoothGattDescriptor) {
            val on = device in subscribers && d.characteristic.uuid == WatchProtocol.EVENT
            server?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0,
                if (on) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE)
        }
    }

    private fun battery(): Int = context.getSystemService(BatteryManager::class.java)?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100

    /** false = Bluetooth spento o senza pubblicità (alcuni orologi non la fanno). */
    fun start(): Boolean {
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
        s.addService(BluetoothGattService(WatchProtocol.SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply {
            addCharacteristic(event)
            addCharacteristic(display)
        })
        val level = BluetoothGattCharacteristic(WatchProtocol.BATTERY_LEVEL, BluetoothGattCharacteristic.PROPERTY_READ, BluetoothGattCharacteristic.PERMISSION_READ)
        s.addService(BluetoothGattService(WatchProtocol.BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply { addCharacteristic(level) })
        // Il nome resta quello dell'orologio (es. "Galaxy Watch"): è quello che l'app mostra tra i braccialetti trovati.
        advertiser.startAdvertising(
            AdvertiseSettings.Builder().setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY).setConnectable(true).setTimeout(0).build(),
            AdvertiseData.Builder().addServiceUuid(ParcelUuid(WatchProtocol.SERVICE)).setIncludeDeviceName(false).build(),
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

    fun stop() {
        runCatching { manager?.adapter?.bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback) }
        runCatching { server?.close() }
        server = null
        subscribers.clear()
    }
}
