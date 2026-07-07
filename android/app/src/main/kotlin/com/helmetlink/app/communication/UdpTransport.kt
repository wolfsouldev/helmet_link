package com.helmetlink.app.communication

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicInteger

data class ConnectionStats(
    val packetsSent: Int,
    val packetsReceived: Int,
    val packetsLost: Int,
    val latencyMs: Double,
)

/**
 * Transporte UDP puro. Responsabilidades: enviar paquetes, recibirlos,
 * llevar un contador de pérdida y calcular estadísticas básicas.
 *
 * Este módulo debe ser independiente del códec (ver módulo Codec en el
 * documento): recibe y entrega [ByteArray] tal cual, sin saber si dentro
 * hay PCM u Opus.
 *
 * Control de pérdida: cada paquete lleva un número de secuencia de 4
 * bytes al inicio; el receptor detecta huecos para estimar pérdida.
 * TODO (Fase 10, spike de latencia): sustituir esta heurística simple
 * por algo más robusto (jitter buffer) tras medir la red real.
 */
class UdpTransport(
    private val localPort: Int,
    private val onFrameReceived: (ByteArray) -> Unit,
    private val onStatsUpdated: (ConnectionStats) -> Unit,
) {
    private var socket: DatagramSocket? = null
    private var remoteAddress: InetAddress? = null
    private var remotePort: Int = 0

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var receiveJob: Job? = null

    private val sentSeq = AtomicInteger(0)
    private var lastReceivedSeq = -1
    private var packetsReceived = 0
    private var packetsLost = 0

    fun start(remoteHost: String, remotePort: Int) {
        this.remoteAddress = InetAddress.getByName(remoteHost)
        this.remotePort = remotePort
        socket = DatagramSocket(localPort)

        receiveJob = scope.launch {
            val buffer = ByteArray(2048)
            val socketRef = socket ?: return@launch
            while (true) {
                val packet = DatagramPacket(buffer, buffer.size)
                socketRef.receive(packet)
                handleReceived(packet.data.copyOf(packet.length))
            }
        }
    }

    fun stop() {
        receiveJob?.cancel()
        socket?.close()
        socket = null
    }

    /** Envía un frame de audio ya codificado (Opus) con número de secuencia. */
    fun send(frame: ByteArray) {
        val address = remoteAddress ?: return
        val seq = sentSeq.getAndIncrement()
        val payload = ByteArray(4 + frame.size)
        payload[0] = (seq shr 24).toByte()
        payload[1] = (seq shr 16).toByte()
        payload[2] = (seq shr 8).toByte()
        payload[3] = seq.toByte()
        frame.copyInto(payload, destinationOffset = 4)

        val packet = DatagramPacket(payload, payload.size, address, remotePort)
        socket?.send(packet)
        publishStats()
    }

    private fun handleReceived(data: ByteArray) {
        if (data.size < 4) return
        val seq = ((data[0].toInt() and 0xFF) shl 24) or
            ((data[1].toInt() and 0xFF) shl 16) or
            ((data[2].toInt() and 0xFF) shl 8) or
            (data[3].toInt() and 0xFF)

        if (lastReceivedSeq != -1 && seq > lastReceivedSeq + 1) {
            packetsLost += (seq - lastReceivedSeq - 1)
        }
        lastReceivedSeq = seq
        packetsReceived++

        onFrameReceived(data.copyOfRange(4, data.size))
        publishStats()
    }

    private fun publishStats() {
        onStatsUpdated(
            ConnectionStats(
                packetsSent = sentSeq.get(),
                packetsReceived = packetsReceived,
                packetsLost = packetsLost,
                latencyMs = 0.0, // TODO: medir con timestamps una vez validado en campo
            ),
        )
    }
}
