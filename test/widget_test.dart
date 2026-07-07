import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:helmet_link/features/settings/presentation/settings_screen.dart';

void main() {
  testWidgets('settings screen renders expected sections', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(
      const ProviderScope(
        child: MaterialApp(
          home: SettingsScreen(),
        ),
      ),
    );

    await tester.pump();

    expect(find.text('Ajustes'), findsOneWidget);
    expect(find.text('Volumen de salida'), findsOneWidget);
    expect(find.text('Push To Talk'), findsOneWidget);
    expect(find.text('VOX (activado por voz)'), findsOneWidget);
  });
}
