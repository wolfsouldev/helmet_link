import 'package:flutter/material.dart';

/// Tema centralizado de la app (Material 3).
///
/// Ninguna pantalla debe definir colores o estilos "a mano":
/// todo pasa por aquí para mantener consistencia visual.
abstract final class AppTheme {
  static const _seed = Color(0xFF1B6B93); // azul "casco táctico"

  static ThemeData get light => ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: _seed,
          brightness: Brightness.light,
        ),
      );

  static ThemeData get dark => ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: _seed,
          brightness: Brightness.dark,
        ),
      );
}
