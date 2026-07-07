package com.helmetlink.app.bluetooth

import android.content.Context
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

private const val METHOD_CHANNEL = "helmet_link/bluetooth/methods"
private const val EVENT_CHANNEL = "helmet_link/bluetooth/events"

/**
 * Traduce comandos de Flutter (connectBluetooth, startDiscovery, ...) a
 * llamadas sobre [BluetoothManagerHelper], y reenvía sus eventos como
 * mensajes hacia el EventChannel.
 *
 * Esta clase es la ÚNICA que conoce los nombres de método/canal; el resto
 * del código Kotlin de Bluetooth no debería depender de Flutter en absoluto.
 */
class BluetoothChannel(
    context: Context,
    messenger: BinaryMessenger,
) {
    private val methodChannel = MethodChannel(messenger, METHOD_CHANNEL)
    private val eventChannel = EventChannel(messenger, EVENT_CHANNEL)
    private var eventSink: EventChannel.EventSink? = null

    private val helper = BluetoothManagerHelper(
        context = context,
        onDeviceFound = { device ->
            eventSink?.success(
                mapOf(
                    "type" to "device_found",
                    "value" to mapOf(
                        "name" to (device.name ?: "Desconocido"),
                        "address" to device.address,
                    ),
                ),
            )
        },
        onStateChanged = { state ->
            eventSink?.success(mapOf("type" to "state", "value" to state))
        },
    )

    init {
        helper.registerReceivers()

        methodChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "startDiscovery" -> {
                    helper.startDiscovery()
                    result.success(null)
                }
                "stopDiscovery" -> {
                    helper.stopDiscovery()
                    result.success(null)
                }
                "connect" -> {
                    val address = call.argument<String>("address")
                    if (address == null) {
                        result.error("INVALID_ARGS", "Falta 'address'", null)
                    } else {
                        helper.connect(address)
                        result.success(null)
                    }
                }
                "disconnect" -> {
                    helper.disconnect()
                    result.success(null)
                }
                "getStatus" -> result.success(helper.currentStatus())
                else -> result.notImplemented()
            }
        }

        eventChannel.setStreamHandler(object : EventChannel.StreamHandler {
            override fun onListen(arguments: Any?, sink: EventChannel.EventSink) {
                eventSink = sink
            }

            override fun onCancel(arguments: Any?) {
                eventSink = null
            }
        })
    }

    fun dispose() {
        helper.unregisterReceivers()
        methodChannel.setMethodCallHandler(null)
        eventChannel.setStreamHandler(null)
    }
}
