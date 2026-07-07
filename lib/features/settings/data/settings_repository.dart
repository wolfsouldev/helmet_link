import '../domain/settings_model.dart';

/// Repositorio de ajustes.
///
/// TODO: sustituir el almacenamiento en memoria por `shared_preferences`
/// (o similar) cuando se implemente la Fase de persistencia. Se aísla
/// aquí para que el resto de la app no dependa del mecanismo elegido.
class SettingsRepository {
  AppSettings _current = const AppSettings();

  Future<AppSettings> load() async => _current;

  Future<void> save(AppSettings settings) async {
    _current = settings;
  }
}
