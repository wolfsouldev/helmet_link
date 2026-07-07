/// Nombres de los MethodChannel / EventChannel compartidos con Kotlin.
///
/// IMPORTANTE: estos strings deben coincidir EXACTAMENTE con los usados
/// en el lado nativo (ver android/.../MainActivity.kt).
abstract final class ChannelNames {
  static const bluetoothMethods = 'helmet_link/bluetooth/methods';
  static const bluetoothEvents = 'helmet_link/bluetooth/events';

  static const wifiMethods = 'helmet_link/wifi/methods';
  static const wifiEvents = 'helmet_link/wifi/events';

  static const audioMethods = 'helmet_link/audio/methods';
  static const audioEvents = 'helmet_link/audio/events';

  static const communicationMethods = 'helmet_link/communication/methods';
  static const communicationEvents = 'helmet_link/communication/events';
}

/// Parámetros de red y audio. Ajustar tras los "spikes" de latencia real.
abstract final class AppConstants {
  static const int udpPort = 45454;
  static const int opusSampleRateHz = 48000;
  static const int opusFrameDurationMs = 20;
  static const int audioBufferSizeMs = 40;

  static const Duration bluetoothScanTimeout = Duration(seconds: 15);
  static const Duration wifiDiscoveryTimeout = Duration(seconds: 15);
  static const Duration reconnectBackoff = Duration(seconds: 3);
}
