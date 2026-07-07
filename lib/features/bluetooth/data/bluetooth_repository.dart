import '../../../core/constants/app_constants.dart';
import '../../../core/services/platform_channel_service.dart';
import '../domain/bluetooth_state.dart';

/// Repositorio del módulo Bluetooth.
///
/// Responsabilidades (según el documento de arquitectura):
/// buscar comunicadores, conectar, reconectar, detectar desconexión,
/// estado del comunicador, nombre, MAC y Bluetooth SCO.
///
/// No contiene ninguna lógica de UI.
class BluetoothRepository {
  BluetoothRepository()
      : _channel = PlatformChannelService(
          methodChannelName: ChannelNames.bluetoothMethods,
          eventChannelName: ChannelNames.bluetoothEvents,
        );

  final PlatformChannelService _channel;

  /// Estados de conexión emitidos por el lado nativo.
  Stream<BluetoothConnectionState> watchConnectionState() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'state')
        .map((event) => _parseState(event['value'] as String));
  }

  /// Dispositivos encontrados durante [startDiscovery].
  Stream<BluetoothDeviceInfo> watchDiscoveredDevices() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'device_found')
        .map((event) => BluetoothDeviceInfo.fromMap(event['value'] as Map));
  }

  Future<void> startDiscovery() => _channel.invoke<void>('startDiscovery');

  Future<void> stopDiscovery() => _channel.invoke<void>('stopDiscovery');

  Future<void> connect(String address) =>
      _channel.invoke<void>('connect', {'address': address});

  Future<void> disconnect() => _channel.invoke<void>('disconnect');

  Future<BluetoothConnectionState> getStatus() async {
    final result = await _channel.invoke<String>('getStatus');
    return _parseState(result ?? 'off');
  }

  BluetoothConnectionState _parseState(String raw) {
    return BluetoothConnectionState.values.firstWhere(
      (s) => s.name == raw,
      orElse: () => BluetoothConnectionState.error,
    );
  }
}
