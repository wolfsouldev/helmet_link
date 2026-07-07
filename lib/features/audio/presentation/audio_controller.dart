import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../data/audio_repository.dart';
import '../domain/audio_state.dart';

final audioRepositoryProvider = Provider<AudioRepository>((ref) {
  return AudioRepository();
});

final audioStateProvider = StreamProvider.autoDispose<AudioEngineState>((ref) {
  return ref.watch(audioRepositoryProvider).watchState();
});

/// Lógica del botón "Hablar" (Push To Talk).
class AudioController {
  AudioController(this._repository);

  final AudioRepository _repository;

  Future<void> onPushToTalkStart() => _repository.startVoice();

  Future<void> onPushToTalkEnd() => _repository.stopVoice();
}

final audioControllerProvider = Provider<AudioController>((ref) {
  return AudioController(ref.watch(audioRepositoryProvider));
});
