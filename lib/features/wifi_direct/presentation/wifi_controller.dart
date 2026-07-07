import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../data/wifi_repository.dart';
import '../domain/wifi_state.dart';

final wifiRepositoryProvider = Provider<WifiRepository>((ref) {
  return WifiRepository();
});

final wifiConnectionStateProvider =
    StreamProvider.autoDispose<WifiConnectionState>((ref) {
  return ref.watch(wifiRepositoryProvider).watchConnectionState();
});

final discoveredWifiPeersProvider =
    StreamProvider.autoDispose<WifiPeerInfo>((ref) {
  return ref.watch(wifiRepositoryProvider).watchDiscoveredPeers();
});

final wifiGroupInfoProvider = StreamProvider.autoDispose<WifiGroupInfo>((ref) {
  return ref.watch(wifiRepositoryProvider).watchGroupInfo();
});

class WifiController {
  WifiController(this._repository);

  final WifiRepository _repository;

  Future<void> startDiscovery() => _repository.startDiscovery();

  Future<void> stopDiscovery() => _repository.stopDiscovery();

  Future<void> connectPeer(String address) =>
      _repository.connectPeer(address);

  Future<void> disconnectPeer() => _repository.disconnectPeer();
}

final wifiControllerProvider = Provider<WifiController>((ref) {
  return WifiController(ref.watch(wifiRepositoryProvider));
});
