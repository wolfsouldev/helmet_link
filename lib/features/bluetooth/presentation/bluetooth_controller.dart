import 'dart:async';

import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../data/bluetooth_repository.dart';
import '../domain/bluetooth_state.dart';

final bluetoothRepositoryProvider = Provider<BluetoothRepository>((ref) {
  return BluetoothRepository();
});

final bluetoothConnectionStateProvider =
    StreamProvider.autoDispose<BluetoothConnectionState>((ref) {
  final repo = ref.watch(bluetoothRepositoryProvider);
  return repo.watchConnectionState();
});

final discoveredBluetoothDevicesProvider =
    StreamProvider.autoDispose<BluetoothDeviceInfo>((ref) {
  final repo = ref.watch(bluetoothRepositoryProvider);
  return repo.watchDiscoveredDevices();
});

/// Acciones del usuario sobre el módulo Bluetooth (buscar, conectar...).
class BluetoothController {
  BluetoothController(this._repository);

  final BluetoothRepository _repository;

  Future<void> startDiscovery() => _repository.startDiscovery();

  Future<void> stopDiscovery() => _repository.stopDiscovery();

  Future<void> connect(String address) => _repository.connect(address);

  Future<void> disconnect() => _repository.disconnect();
}

final bluetoothControllerProvider = Provider<BluetoothController>((ref) {
  return BluetoothController(ref.watch(bluetoothRepositoryProvider));
});
