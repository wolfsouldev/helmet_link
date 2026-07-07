enum WifiConnectionState {
  off,
  searching,
  found,
  connecting,
  connected,
  error,
}

/// Peer WiFi Direct (otro teléfono) descubierto por WifiP2pManager.
class WifiPeerInfo {
  const WifiPeerInfo({
    required this.deviceName,
    required this.deviceAddress,
  });

  factory WifiPeerInfo.fromMap(Map<dynamic, dynamic> map) {
    return WifiPeerInfo(
      deviceName: map['deviceName'] as String? ?? 'Desconocido',
      deviceAddress: map['deviceAddress'] as String,
    );
  }

  final String deviceName;
  final String deviceAddress;
}

/// Información del grupo WiFi Direct una vez conectado (IP del "group owner").
class WifiGroupInfo {
  const WifiGroupInfo({
    required this.isGroupOwner,
    required this.groupOwnerAddress,
  });

  factory WifiGroupInfo.fromMap(Map<dynamic, dynamic> map) {
    return WifiGroupInfo(
      isGroupOwner: map['isGroupOwner'] as bool? ?? false,
      groupOwnerAddress: map['groupOwnerAddress'] as String? ?? '',
    );
  }

  final bool isGroupOwner;
  final String groupOwnerAddress;
}
