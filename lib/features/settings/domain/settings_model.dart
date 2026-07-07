enum TalkMode { pushToTalk, vox }

/// Ajustes de usuario. Se mantiene deliberadamente simple (sin Freezed)
/// para no forzar codegen en este esqueleto; se puede migrar a
/// `@freezed` cuando el modelo crezca.
class AppSettings {
  const AppSettings({
    this.outputVolume = 0.8,
    this.microphoneSensitivity = 0.6,
    this.talkMode = TalkMode.pushToTalk,
    this.languageCode = 'es',
  });

  final double outputVolume;
  final double microphoneSensitivity;
  final TalkMode talkMode;
  final String languageCode;

  AppSettings copyWith({
    double? outputVolume,
    double? microphoneSensitivity,
    TalkMode? talkMode,
    String? languageCode,
  }) {
    return AppSettings(
      outputVolume: outputVolume ?? this.outputVolume,
      microphoneSensitivity:
          microphoneSensitivity ?? this.microphoneSensitivity,
      talkMode: talkMode ?? this.talkMode,
      languageCode: languageCode ?? this.languageCode,
    );
  }
}
