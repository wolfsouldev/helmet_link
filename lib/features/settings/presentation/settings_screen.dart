import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../audio/presentation/audio_controller.dart';
import '../data/settings_repository.dart';
import '../domain/settings_model.dart';

final settingsRepositoryProvider = Provider<SettingsRepository>((ref) {
  return SettingsRepository();
});

final settingsProvider =
    StateNotifierProvider<SettingsNotifier, AppSettings>((ref) {
  return SettingsNotifier(ref.watch(settingsRepositoryProvider));
});

class SettingsNotifier extends StateNotifier<AppSettings> {
  SettingsNotifier(this._repository) : super(const AppSettings()) {
    _repository.load().then((value) => state = value);
  }

  final SettingsRepository _repository;

  void updateOutputVolume(double value) {
    state = state.copyWith(outputVolume: value);
    _repository.save(state);
  }

  void updateMicSensitivity(double value) {
    state = state.copyWith(microphoneSensitivity: value);
    _repository.save(state);
  }

  void updateTalkMode(TalkMode mode) {
    state = state.copyWith(talkMode: mode);
    _repository.save(state);
  }
}

class SettingsScreen extends ConsumerWidget {
  const SettingsScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final settings = ref.watch(settingsProvider);
    final notifier = ref.read(settingsProvider.notifier);
    final audioRepo = ref.read(audioRepositoryProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Ajustes')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text('Audio', style: Theme.of(context).textTheme.titleMedium),
          ListTile(
            title: const Text('Volumen de salida'),
            subtitle: Slider(
              value: settings.outputVolume,
              onChanged: (v) {
                notifier.updateOutputVolume(v);
                audioRepo.setOutputVolume(v);
              },
            ),
          ),
          ListTile(
            title: const Text('Sensibilidad del micrófono'),
            subtitle: Slider(
              value: settings.microphoneSensitivity,
              onChanged: (v) {
                notifier.updateMicSensitivity(v);
                audioRepo.setMicrophoneSensitivity(v);
              },
            ),
          ),
          const Divider(height: 32),
          Text('Modo de conversación',
              style: Theme.of(context).textTheme.titleMedium),
          RadioGroup<TalkMode>(
            groupValue: settings.talkMode,
            onChanged: (value) {
              if (value != null) {
                notifier.updateTalkMode(value);
              }
            },
            child: const Column(
              children: [
                RadioListTile<TalkMode>(
                  title: Text('Push To Talk'),
                  value: TalkMode.pushToTalk,
                ),
                RadioListTile<TalkMode>(
                  title: Text('VOX (activado por voz)'),
                  value: TalkMode.vox,
                ),
              ],
            ),
          ),
          const Divider(height: 32),
          const ListTile(
            title: Text('Información'),
            subtitle: Text('Helmet Link · v0.1.0'),
          ),
        ],
      ),
    );
  }
}
