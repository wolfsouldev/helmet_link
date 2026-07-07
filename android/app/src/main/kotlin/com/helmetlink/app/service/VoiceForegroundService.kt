package com.helmetlink.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.helmetlink.app.R

private const val CHANNEL_ID = "helmet_link_voice_channel"
private const val NOTIFICATION_ID = 1

/**
 * Foreground Service que mantiene viva la transmisión de audio con la
 * pantalla apagada, la app minimizada o el teléfono bloqueado (requisito
 * del documento de arquitectura, sección "Servicios Android").
 *
 * Este servicio es el punto donde se conectan AudioEngine y UdpTransport
 * (frame capturado -> enviado por UDP; frame recibido -> reproducido),
 * ya que ambos módulos deben permanecer independientes entre sí.
 *
 * TODO: inyectar aquí las instancias reales de AudioChannel.engine y
 * CommunicationChannel.transport (p. ej. vía un pequeño Service Locator
 * o Hilt) para cablear el flujo bidireccional de audio.
 */
class VoiceForegroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Helmet Link")
            .setContentText("Transmisión de voz activa")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Helmet Link - Voz",
            NotificationManager.IMPORTANCE_LOW,
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
