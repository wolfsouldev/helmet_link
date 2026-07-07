package com.helmetlink.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val SAMPLE_RATE_HZ = 48000

/**
 * Motor de audio: captura desde el comunicador Bluetooth (vía SCO),
 * codifica (Opus) y reproduce el audio recibido del otro teléfono.
 *
 * TODO (Fase 9, spike de audio): esta clase actualmente hace
 * PCM crudo end-to-end vía [onEncodedFrame]. Sustituir por una
 * codificación/decodificación Opus real usando un binding JNI
 * (p. ej. libopus a través de un wrapper NDK) antes de enviar por UDP,
 * como indica el módulo "Codec" del documento de arquitectura.
 *
 * TODO (spike de Bluetooth SCO): validar en dispositivos reales que
 * `AudioManager.startBluetoothSco()` enruta correctamente el micrófono
 * del comunicador. El comportamiento difiere entre fabricantes.
 */
class AudioEngine(
    private val context: Context,
    private val onStateChanged: (String) -> Unit,
    private val onEncodedFrame: (ByteArray) -> Unit,
) {
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var captureJob: Job? = null

    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var focusRequest: AudioFocusRequest? = null

    private val minBufferSize = AudioRecord.getMinBufferSize(
        SAMPLE_RATE_HZ,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
    )

    fun startVoice() {
        requestAudioFocus()
        enableBluetoothSco()
        startCapture()
        onStateChanged("streaming")
    }

    fun stopVoice() {
        captureJob?.cancel()
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        disableBluetoothSco()
        abandonAudioFocus()
        onStateChanged("idle")
    }

    /** Reproduce un frame ya decodificado (PCM 16-bit) recibido por UDP. */
    fun playDecodedFrame(pcm: ByteArray) {
        if (audioTrack == null) initPlayback()
        audioTrack?.write(pcm, 0, pcm.size)
    }

    fun setOutputVolume(value: Float) {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
        audioManager.setStreamVolume(
            AudioManager.STREAM_VOICE_CALL,
            (value * maxVolume).toInt(),
            0,
        )
    }

    private fun startCapture() {
        @Suppress("MissingPermission") // Verificado en Flutter antes de invocar startVoice()
        val record = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBufferSize.coerceAtLeast(1),
        )
        audioRecord = record
        record.startRecording()

        captureJob = scope.launch {
            val buffer = ByteArray(minBufferSize.coerceAtLeast(1))
            while (true) {
                val read = record.read(buffer, 0, buffer.size)
                if (read > 0) {
                    // TODO: sustituir por codificación Opus real (ver nota de clase).
                    onEncodedFrame(buffer.copyOf(read))
                }
            }
        }
    }

    private fun initPlayback() {
        val minTrackBuffer = AudioTrack.getMinBufferSize(
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build(),
            )
            .setBufferSizeInBytes(minTrackBuffer.coerceAtLeast(1))
            .build()
        audioTrack?.play()
    }

    private fun requestAudioFocus() {
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .build()
        focusRequest = request
        audioManager.requestAudioFocus(request)
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    private fun enableBluetoothSco() {
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        audioManager.startBluetoothSco()
        audioManager.isBluetoothScoOn = true
    }

    private fun disableBluetoothSco() {
        audioManager.isBluetoothScoOn = false
        audioManager.stopBluetoothSco()
        audioManager.mode = AudioManager.MODE_NORMAL
    }
}
