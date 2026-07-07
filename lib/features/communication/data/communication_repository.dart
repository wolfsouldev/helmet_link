import '../../../core/constants/app_constants.dart';
import '../../../core/services/platform_channel_service.dart';
import '../domain/communication_state.dart';

/// Repositorio del módulo Communication.
///
/// Responsabilidades: enviar/recibir paquetes UDP, control de pérdida,
/// estadísticas y calidad de conexión. El envío/recepción real de bytes
/// ocurre en Kotlin (ver android/.../communication/UdpTransport.kt);
/// aquí solo se exponen comandos y streams de estadísticas.
class CommunicationRepository {
  CommunicationRepository()
      : _channel = PlatformChannelService(
          methodChannelName: ChannelNames.communicationMethods,
          eventChannelName: ChannelNames.communicationEvents,
        );

  final PlatformChannelService _channel;

  Stream<ConnectionStats> watchStats() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'stats')
        .map((event) => ConnectionStats.fromMap(event['value'] as Map));
  }

  Future<void> startSession({
    required String remoteAddress,
    required int remotePort,
  }) =>
      _channel.invoke<void>('startSession', {
        'remoteAddress': remoteAddress,
        'remotePort': remotePort,
      });

  Future<void> stopSession() => _channel.invoke<void>('stopSession');
}
