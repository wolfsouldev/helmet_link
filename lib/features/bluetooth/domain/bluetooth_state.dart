/// Estados posibles del comunicador Bluetooth, tal como los define
/// el documento de arquitectura.
enum BluetoothConnectionState {
  off,
  on,
  searching,
  connected,
  disconnected,
  error,
}

/// Dispositivo Bluetooth detectado (comunicador).
class BluetoothDeviceInfo {
  const BluetoothDeviceInfo({
    required this.name,
    required this.address,
    this.rssi,
  });

  factory BluetoothDeviceInfo.fromMap(Map<dynamic, dynamic> map) {
    return BluetoothDeviceInfo(
      name: map['name'] as String? ?? 'Desconocido',
      address: map['address'] as String,
      rssi: map['rssi'] as int?,
    );
  }

  final String name;
  final String address; // MAC, si Android lo permite
  final int? rssi;
}
