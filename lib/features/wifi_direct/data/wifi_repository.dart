import '../../../core/constants/app_constants.dart';
import '../../../core/services/platform_channel_service.dart';
import '../domain/wifi_state.dart';

/// Repositorio del módulo WiFi Direct.
///
/// Responsabilidades: buscar dispositivos, crear/unirse a grupo,
/// descubrir servicios, gestionar IP y reconexión automática.
class WifiRepository {
  WifiRepository()
      : _channel = PlatformChannelService(
          methodChannelName: ChannelNames.wifiMethods,
          eventChannelName: ChannelNames.wifiEvents,
        );

  final PlatformChannelService _channel;

  Stream<WifiConnectionState> watchConnectionState() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'state')
        .map((event) => _parseState(event['value'] as String));
  }

  Stream<WifiPeerInfo> watchDiscoveredPeers() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'peer_found')
        .map((event) => WifiPeerInfo.fromMap(event['value'] as Map));
  }

  Stream<WifiGroupInfo> watchGroupInfo() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'group_info')
        .map((event) => WifiGroupInfo.fromMap(event['value'] as Map));
  }

  Future<void> startDiscovery() => _channel.invoke<void>('startDiscovery');

  Future<void> stopDiscovery() => _channel.invoke<void>('stopDiscovery');

  Future<void> connectPeer(String deviceAddress) =>
      _channel.invoke<void>('connectPeer', {'deviceAddress': deviceAddress});

  Future<void> disconnectPeer() => _channel.invoke<void>('disconnectPeer');

  Future<WifiConnectionState> getStatus() async {
    final result = await _channel.invoke<String>('getStatus');
    return _parseState(result ?? 'off');
  }

  WifiConnectionState _parseState(String raw) {
    return WifiConnectionState.values.firstWhere(
      (s) => s.name == raw,
      orElse: () => WifiConnectionState.error,
    );
  }
}
