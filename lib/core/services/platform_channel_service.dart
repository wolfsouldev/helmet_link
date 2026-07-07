import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:logging/logging.dart';

import '../utils/logger.dart';

/// Envoltorio genérico sobre [MethodChannel] + [EventChannel].
///
/// Todos los repositorios de features (bluetooth, wifi_direct, audio,
/// communication) usan esta clase en lugar de hablar con
/// `MethodChannel`/`EventChannel` directamente. Así, si el mecanismo de
/// comunicación cambia (p. ej. a Pigeon), solo se toca este archivo.
class PlatformChannelService {
  PlatformChannelService({
    required String methodChannelName,
    String? eventChannelName,
  })  : _methodChannel = MethodChannel(methodChannelName),
        _eventChannel =
            eventChannelName != null ? EventChannel(eventChannelName) : null,
        _log = AppLogger.forName('PlatformChannel($methodChannelName)');

  final MethodChannel _methodChannel;
  final EventChannel? _eventChannel;
  final Logger _log;

  bool get _supportsNativeChannels =>
      !kIsWeb && defaultTargetPlatform == TargetPlatform.android;

  /// Invoca un comando en el lado nativo (Kotlin).
  ///
  /// No debe usarse para lógica de negocio: solo para enviar comandos,
  /// tal y como especifica el documento de arquitectura
  /// ("Flutter solamente enviará comandos").
  Future<T?> invoke<T>(String method, [Map<String, dynamic>? args]) async {
    if (!_supportsNativeChannels) {
      _log.warning(
        'Canal nativo no disponible en esta plataforma. '
        'Se omite "$method".',
      );
      return null;
    }

    try {
      return await _methodChannel.invokeMethod<T>(method, args);
    } on MissingPluginException catch (e, st) {
      _log.warning('Plugin nativo no disponible para "$method".', e, st);
      return null;
    } on PlatformException catch (e, st) {
      _log.severe('Error invocando "$method": ${e.message}', e, st);
      rethrow;
    }
  }

  /// Stream de eventos que llegan desde el lado nativo (estados, errores,
  /// estadísticas, etc).
  Stream<dynamic> get events {
    final channel = _eventChannel;
    if (channel == null) {
      throw StateError('Este servicio no tiene EventChannel configurado.');
    }
    if (!_supportsNativeChannels) {
      _log.warning(
        'EventChannel no disponible en esta plataforma. '
        'Se devuelve un stream vacio.',
      );
      return const Stream<dynamic>.empty();
    }
    return channel.receiveBroadcastStream().handleError((Object error, StackTrace st) {
      if (error is MissingPluginException) {
        _log.warning('Plugin nativo no disponible para EventChannel.', error, st);
        return;
      }
      throw error;
    });
  }
}
