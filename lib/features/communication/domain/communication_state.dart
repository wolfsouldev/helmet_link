/// Estadísticas de la conexión UDP en tiempo real, usadas para mostrar
/// "calidad de conexión" en la UI y para decidir reconexión automática.
class ConnectionStats {
  const ConnectionStats({
    required this.packetsSent,
    required this.packetsReceived,
    required this.packetsLost,
    required this.latencyMs,
  });

  factory ConnectionStats.fromMap(Map<dynamic, dynamic> map) {
    return ConnectionStats(
      packetsSent: map['packetsSent'] as int? ?? 0,
      packetsReceived: map['packetsReceived'] as int? ?? 0,
      packetsLost: map['packetsLost'] as int? ?? 0,
      latencyMs: (map['latencyMs'] as num?)?.toDouble() ?? 0,
    );
  }

  final int packetsSent;
  final int packetsReceived;
  final int packetsLost;
  final double latencyMs;

  double get lossRate =>
      packetsSent == 0 ? 0 : packetsLost / packetsSent.toDouble();
}
