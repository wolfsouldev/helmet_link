package com.helmetlink.app.wifi

import android.content.Context
import android.os.Looper
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

private const val METHOD_CHANNEL = "helmet_link/wifi/methods"
private const val EVENT_CHANNEL = "helmet_link/wifi/events"

class WifiChannel(
    context: Context,
    messenger: BinaryMessenger,
) {
    private val methodChannel = MethodChannel(messenger, METHOD_CHANNEL)
    private val eventChannel = EventChannel(messenger, EVENT_CHANNEL)
    private var eventSink: EventChannel.EventSink? = null

    private val helper = WifiDirectManagerHelper(
        context = context,
        onPeerFound = { device ->
            eventSink?.success(
                mapOf(
                    "type" to "peer_found",
                    "value" to mapOf(
                        "deviceName" to device.deviceName,
                        "deviceAddress" to device.deviceAddress,
                    ),
                ),
            )
        },
        onStateChanged = { state ->
            eventSink?.success(mapOf("type" to "state", "value" to state))
        },
        onGroupInfo = { isOwner, address ->
            eventSink?.success(
                mapOf(
                    "type" to "group_info",
                    "value" to mapOf(
                        "isGroupOwner" to isOwner,
                        "groupOwnerAddress" to address,
                    ),
                ),
            )
        },
    )

    init {
        helper.initialize(Looper.getMainLooper())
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
                "connectPeer" -> {
                    val address = call.argument<String>("deviceAddress")
                    if (address == null) {
                        result.error("INVALID_ARGS", "Falta 'deviceAddress'", null)
                    } else {
                        helper.connect(address)
                        result.success(null)
                    }
                }
                "disconnectPeer" -> {
                    helper.disconnect()
                    result.success(null)
                }
                "getStatus" -> result.success("off") // TODO: exponer estado actual real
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
