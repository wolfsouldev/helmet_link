package com.helmetlink.app

import com.helmetlink.app.audio.AudioChannel
import com.helmetlink.app.bluetooth.BluetoothChannel
import com.helmetlink.app.communication.CommunicationChannel
import com.helmetlink.app.wifi.WifiChannel
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine

/**
 * Punto de entrada nativo.
 *
 * Responsabilidad única: registrar los Platform Channels y delegar toda
 * la lógica real en las clases de cada módulo (bluetooth/, wifi/, audio/,
 * communication/). No debe crecer con lógica de negocio.
 */
class MainActivity : FlutterActivity() {

    private lateinit var bluetoothChannel: BluetoothChannel
    private lateinit var wifiChannel: WifiChannel
    private lateinit var audioChannel: AudioChannel
    private lateinit var communicationChannel: CommunicationChannel

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        bluetoothChannel = BluetoothChannel(this, flutterEngine.dartExecutor.binaryMessenger)
        wifiChannel = WifiChannel(this, flutterEngine.dartExecutor.binaryMessenger)
        audioChannel = AudioChannel(this, flutterEngine.dartExecutor.binaryMessenger)
        communicationChannel = CommunicationChannel(this, flutterEngine.dartExecutor.binaryMessenger)
    }

    override fun onDestroy() {
        bluetoothChannel.dispose()
        wifiChannel.dispose()
        audioChannel.dispose()
        communicationChannel.dispose()
        super.onDestroy()
    }
}
