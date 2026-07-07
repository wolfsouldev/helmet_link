import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../audio/domain/audio_state.dart';
import '../../audio/presentation/audio_controller.dart';
import '../../bluetooth/domain/bluetooth_state.dart';
import '../../bluetooth/presentation/bluetooth_controller.dart';
import '../../wifi_direct/domain/wifi_state.dart';
import '../../wifi_direct/presentation/wifi_controller.dart';
import '../../../shared/widgets/status_indicator.dart';

/// Pantalla principal: estado del dispositivo, del casco (comunicador)
/// y del compañero (otro teléfono), más el botón de hablar.
class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final bluetoothState = ref.watch(bluetoothConnectionStateProvider);
    final wifiState = ref.watch(wifiConnectionStateProvider);
    final audioState = ref.watch(audioStateProvider);
    final audioController = ref.read(audioControllerProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Helmet Link'),
        actions: [
          IconButton(
            icon: const Icon(Icons.settings),
            onPressed: () => context.pushNamed('settings'),
          ),
        ],
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            StatusIndicator(
              label: 'Comunicador',
              value: bluetoothState.when(
                data: (s) => _bluetoothLabel(s),
                loading: () => 'Comprobando...',
                error: (_, __) => 'Error',
              ),
              icon: Icons.headset,
              color: bluetoothState.maybeWhen(
                data: (s) => s == BluetoothConnectionState.connected
                    ? Colors.green
                    : Colors.orange,
                orElse: () => Colors.grey,
              ),
            ),
            const SizedBox(height: 8),
            StatusIndicator(
              label: 'Compañero (WiFi Direct)',
              value: wifiState.when(
                data: (s) => _wifiLabel(s),
                loading: () => 'Comprobando...',
                error: (_, __) => 'Error',
              ),
              icon: Icons.phone_android,
              color: wifiState.maybeWhen(
                data: (s) => s == WifiConnectionState.connected
                    ? Colors.green
                    : Colors.orange,
                orElse: () => Colors.grey,
              ),
            ),
            const SizedBox(height: 24),
            OutlinedButton.icon(
              onPressed: () => context.pushNamed('devices'),
              icon: const Icon(Icons.search),
              label: const Text('Buscar / conectar dispositivos'),
            ),
            const Spacer(),
            audioState.maybeWhen(
              data: (s) => Text(
                s == AudioEngineState.streaming
                    ? 'Transmitiendo…'
                    : 'En espera',
                style: Theme.of(context).textTheme.bodyMedium,
              ),
              orElse: () => const SizedBox.shrink(),
            ),
            const SizedBox(height: 8),
            GestureDetector(
              onTapDown: (_) => audioController.onPushToTalkStart(),
              onTapUp: (_) => audioController.onPushToTalkEnd(),
              onTapCancel: () => audioController.onPushToTalkEnd(),
              child: CircleAvatar(
                radius: 48,
                backgroundColor:
                    Theme.of(context).colorScheme.primaryContainer,
                child: const Icon(Icons.mic, size: 40),
              ),
            ),
            const SizedBox(height: 32),
          ],
        ),
      ),
    );
  }

  String _bluetoothLabel(BluetoothConnectionState state) {
    switch (state) {
      case BluetoothConnectionState.off:
        return 'Bluetooth apagado';
      case BluetoothConnectionState.on:
        return 'Bluetooth activo';
      case BluetoothConnectionState.searching:
        return 'Buscando...';
      case BluetoothConnectionState.connected:
        return 'Conectado';
      case BluetoothConnectionState.disconnected:
        return 'Desconectado';
      case BluetoothConnectionState.error:
        return 'Error';
    }
  }

  String _wifiLabel(WifiConnectionState state) {
    switch (state) {
      case WifiConnectionState.off:
        return 'WiFi apagado';
      case WifiConnectionState.searching:
        return 'Buscando...';
      case WifiConnectionState.found:
        return 'Encontrado';
      case WifiConnectionState.connecting:
        return 'Conectando...';
      case WifiConnectionState.connected:
        return 'Conectado';
      case WifiConnectionState.error:
        return 'Error';
    }
  }
}
