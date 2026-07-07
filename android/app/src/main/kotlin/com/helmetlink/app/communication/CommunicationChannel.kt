package com.helmetlink.app.communication

import android.content.Context
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

private const val METHOD_CHANNEL = "helmet_link/communication/methods"
private const val EVENT_CHANNEL = "helmet_link/communication/events"
private const val LOCAL_UDP_PORT = 45454

class CommunicationChannel(
    context: Context,
    messenger: BinaryMessenger,
) {
    private val methodChannel = MethodChannel(messenger, METHOD_CHANNEL)
    private val eventChannel = EventChannel(messenger, EVENT_CHANNEL)
    private var eventSink: EventChannel.EventSink? = null

    val transport = UdpTransport(
        localPort = LOCAL_UDP_PORT,
        onFrameReceived = { /* reenviado al AudioEngine.playDecodedFrame por el Service */ },
        onStatsUpdated = { stats ->
            eventSink?.success(
                mapOf(
                    "type" to "stats",
                    "value" to mapOf(
                        "packetsSent" to stats.packetsSent,
                        "packetsReceived" to stats.packetsReceived,
                        "packetsLost" to stats.packetsLost,
                        "latencyMs" to stats.latencyMs,
                    ),
                ),
            )
        },
    )

    init {
        methodChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "startSession" -> {
                    val address = call.argument<String>("remoteAddress")
                    val port = call.argument<Int>("remotePort")
                    if (address == null || port == null) {
                        result.error("INVALID_ARGS", "Faltan remoteAddress/remotePort", null)
                    } else {
                        transport.start(address, port)
                        result.success(null)
                    }
                }
                "stopSession" -> {
                    transport.stop()
                    result.success(null)
                }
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
        transport.stop()
        methodChannel.setMethodCallHandler(null)
        eventChannel.setStreamHandler(null)
    }
}
