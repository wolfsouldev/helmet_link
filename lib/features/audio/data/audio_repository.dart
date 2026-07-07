import '../../../core/constants/app_constants.dart';
import '../../../core/services/platform_channel_service.dart';
import '../domain/audio_state.dart';

/// Repositorio del módulo Audio.
///
/// Responsabilidades: capturar/reproducir audio, volumen, Audio Focus,
/// selección de dispositivo Bluetooth, buffers y reducción de latencia.
///
/// La captura, codificación Opus y reproducción ocurren enteramente en
/// Kotlin (dentro del Foreground Service); Flutter solo envía comandos
/// de control ("startVoice" / "stopVoice"), tal como indica el documento.
class AudioRepository {
  AudioRepository()
      : _channel = PlatformChannelService(
          methodChannelName: ChannelNames.audioMethods,
          eventChannelName: ChannelNames.audioEvents,
        );

  final PlatformChannelService _channel;

  Stream<AudioEngineState> watchState() {
    return _channel.events
        .where((event) => event is Map && event['type'] == 'state')
        .map((event) => _parseState(event['value'] as String));
  }

  /// Inicia captura + streaming (mantener pulsado / push-to-talk).
  Future<void> startVoice() => _channel.invoke<void>('startVoice');

  Future<void> stopVoice() => _channel.invoke<void>('stopVoice');

  Future<void> setMicrophoneSensitivity(double value) =>
      _channel.invoke<void>('setMicSensitivity', {'value': value});

  Future<void> setOutputVolume(double value) =>
      _channel.invoke<void>('setOutputVolume', {'value': value});

  AudioEngineState _parseState(String raw) {
    return AudioEngineState.values.firstWhere(
      (s) => s.name == raw,
      orElse: () => AudioEngineState.error,
    );
  }
}
