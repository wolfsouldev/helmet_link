package com.helmetlink.app.audio

import android.content.Context
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

private const val METHOD_CHANNEL = "helmet_link/audio/methods"
private const val EVENT_CHANNEL = "helmet_link/audio/events"

/**
 * Puente Flutter <-> [AudioEngine].
 *
 * Los frames codificados capturados aquí deben reenviarse al módulo
 * Communication para su envío por UDP (ver `CommunicationChannel` /
 * `UdpTransport`); ese cableado se hace en el Foreground Service, que es
 * quien conoce ambos módulos a la vez (ver `VoiceForegroundService`).
 */
class AudioChannel(
    context: Context,
    messenger: BinaryMessenger,
) {
    private val methodChannel = MethodChannel(messenger, METHOD_CHANNEL)
    private val eventChannel = EventChannel(messenger, EVENT_CHANNEL)
    private var eventSink: EventChannel.EventSink? = null

    val engine = AudioEngine(
        context = context,
        onStateChanged = { state ->
            eventSink?.success(mapOf("type" to "state", "value" to state))
        },
        onEncodedFrame = { /* reenviado por VoiceForegroundService al UdpTransport */ },
    )

    init {
        methodChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "startVoice" -> {
                    engine.startVoice()
                    result.success(null)
                }
                "stopVoice" -> {
                    engine.stopVoice()
                    result.success(null)
                }
                "setOutputVolume" -> {
                    val value = (call.argument<Double>("value") ?: 0.0).toFloat()
                    engine.setOutputVolume(value)
                    result.success(null)
                }
                "setMicSensitivity" -> {
                    // TODO: aplicar ganancia/gate sobre el AudioRecord (spike de audio).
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
        methodChannel.setMethodCallHandler(null)
        eventChannel.setStreamHandler(null)
    }
}
