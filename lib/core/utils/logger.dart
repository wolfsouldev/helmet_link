import 'dart:developer' as developer;

import 'package:logging/logging.dart';

/// Logging estructurado y centralizado (requisito no funcional del plan).
///
/// Uso:
/// ```dart
/// final _log = AppLogger.forName('BluetoothRepository');
/// _log.info('Conectado a $deviceName');
/// ```
abstract final class AppLogger {
  static void init() {
    Logger.root.level = Level.ALL;
    Logger.root.onRecord.listen((record) {
      developer.log(
        record.message,
        time: record.time,
        level: record.level.value,
        name: record.loggerName,
        error: record.error,
        stackTrace: record.stackTrace,
      );
    });
  }

  static Logger forName(String name) => Logger(name);
}
