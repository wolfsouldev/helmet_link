import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../wifi_direct/presentation/wifi_controller.dart';
import 'bluetooth_controller.dart';

/// Pantalla "Lista de dispositivos": comunicadores Bluetooth
/// + teléfonos encontrados por WiFi Direct.
class DeviceListScreen extends ConsumerStatefulWidget {
  const DeviceListScreen({super.key});

  @override
  ConsumerState<DeviceListScreen> createState() => _DeviceListScreenState();
}

class _DeviceListScreenState extends ConsumerState<DeviceListScreen> {
  @override
  void initState() {
    super.initState();
    Future.microtask(() {
      ref.read(bluetoothControllerProvider).startDiscovery();
      ref.read(wifiControllerProvider).startDiscovery();
    });
  }

  @override
  void dispose() {
    ref.read(bluetoothControllerProvider).stopDiscovery();
    ref.read(wifiControllerProvider).stopDiscovery();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final bluetoothDevice = ref.watch(discoveredBluetoothDevicesProvider);
    final wifiPeer = ref.watch(discoveredWifiPeersProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Dispositivos')),
      body: ListView(
        children: [
          const _SectionHeader('Comunicadores Bluetooth'),
          bluetoothDevice.when(
            data: (device) => ListTile(
              leading: const Icon(Icons.headset),
              title: Text(device.name),
              subtitle: Text(device.address),
              onTap: () => ref
                  .read(bluetoothControllerProvider)
                  .connect(device.address),
            ),
            error: (e, st) => Text('Error: $e'),
            loading: () => const LinearProgressIndicator(),
          ),
          const Divider(),
          const _SectionHeader('Teléfonos encontrados'),
          wifiPeer.when(
            data: (peer) => ListTile(
              leading: const Icon(Icons.phone_android),
              title: Text(peer.deviceName),
              subtitle: Text(peer.deviceAddress),
              onTap: () =>
                  ref.read(wifiControllerProvider).connectPeer(peer.deviceAddress),
            ),
            error: (e, st) => Text('Error: $e'),
            loading: () => const LinearProgressIndicator(),
          ),
        ],
      ),
    );
  }
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader(this.title);
  final String title;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
      child: Text(title, style: Theme.of(context).textTheme.titleMedium),
    );
  }
}
