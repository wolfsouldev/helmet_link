package com.helmetlink.app.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

/**
 * Encapsula BluetoothAdapter/BluetoothManager.
 *
 * Responsabilidades (según el documento de arquitectura): buscar
 * comunicadores, conectar, reconectar, detectar desconexión, estado,
 * nombre, MAC (si Android lo permite) y gestión de Bluetooth SCO.
 *
 * No contiene ninguna lógica de UI ni de Platform Channel: eso vive en
 * [BluetoothChannel].
 *
 * NOTA IMPORTANTE (ver "Recomendación adicional" del documento): antes de
 * dar por válida esta implementación hay que validar con un spike si el
 * comunicador objetivo funciona correctamente vía HFP/SCO en los
 * dispositivos reales. El comportamiento de Bluetooth SCO varía bastante
 * entre fabricantes (Samsung, Xiaomi, Motorola, Pixel...).
 */
class BluetoothManagerHelper(
    private val context: Context,
    private val onDeviceFound: (BluetoothDevice) -> Unit,
    private val onStateChanged: (String) -> Unit,
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager.adapter

    private var connectedDevice: BluetoothDevice? = null
    private var receiverRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? =
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    device?.let(onDeviceFound)
                }
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    onStateChanged(if (isEnabled()) "on" else "off")
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    if (intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                            ?.address == connectedDevice?.address
                    ) {
                        connectedDevice = null
                        onStateChanged("disconnected")
                    }
                }
            }
        }
    }

    fun isEnabled(): Boolean = adapter?.isEnabled == true

    fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        context.registerReceiver(receiver, filter)
        receiverRegistered = true
    }

    fun unregisterReceivers() {
        if (!receiverRegistered) return
        context.unregisterReceiver(receiver)
        receiverRegistered = false
    }

    /** Requiere permiso BLUETOOTH_SCAN (Android 12+) concedido previamente. */
    fun startDiscovery() {
        onStateChanged("searching")
        adapter?.startDiscovery()
    }

    fun stopDiscovery() {
        adapter?.cancelDiscovery()
    }

    /**
     * Conecta con el comunicador. La conexión real de audio (SCO) se
     * gestiona desde el módulo Audio una vez el socket/perfil HFP está
     * establecido; aquí solo se resuelve el `BluetoothDevice` y se marca
     * como dispositivo activo.
     *
     * TODO (spike): decidir si se usa BluetoothHeadset profile proxy o
     * un socket RFCOMM directo, según lo que exponga el comunicador real.
     */
    fun connect(address: String) {
        val device = adapter?.getRemoteDevice(address) ?: run {
            onStateChanged("error")
            return
        }
        connectedDevice = device
        onStateChanged("connected")
    }

    fun disconnect() {
        connectedDevice = null
        onStateChanged("disconnected")
    }

    fun currentStatus(): String = when {
        adapter == null || !isEnabled() -> "off"
        connectedDevice != null -> "connected"
        else -> "on"
    }
}
