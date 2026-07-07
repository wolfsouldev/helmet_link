# Helmet Link — Scaffold del proyecto

Este repositorio implementa la **arquitectura completa** descrita en el
documento de planificación: módulos separados, Platform Channels,
Foreground Service, Clean Architecture con Riverpod en Flutter y Kotlin
puro en el lado nativo.

## Qué SÍ contiene

- Estructura de carpetas completa (`lib/features/...`, `android/.../kotlin/...`).
- Las 4 pantallas (Home, Lista de dispositivos, Ajustes, Splash implícito en `main.dart`).
- Los 6 módulos Flutter (`home`, `bluetooth`, `wifi_direct`, `audio`, `communication`, `settings`)
  con `domain/`, `data/` (repositorio) y `presentation/` (Riverpod).
- Los 5 módulos Kotlin (`bluetooth`, `wifi`, `audio`, `communication`, `service`)
  con lógica real sobre `BluetoothAdapter`, `WifiP2pManager`, `AudioRecord`/`AudioTrack`
  y sockets UDP (`DatagramSocket`).
- Cableado completo de Platform Channels (nombres de canal, comandos,
  eventos) entre Flutter y Kotlin.
- `AndroidManifest.xml` con todos los permisos necesarios.
- `Foreground Service` con notificación persistente.

## Qué NO contiene todavía (a propósito)

Tal y como recomienda el propio documento en "Recomendación adicional",
**no tiene sentido cerrar estas piezas antes de los spikes en hardware
real**:

1. **Codec Opus real.** `AudioEngine.kt` transmite PCM crudo y marca
   con `TODO` dónde debe entrar la codificación/decodificación Opus
   (normalmente vía JNI sobre `libopus`).
2. **Bluetooth SCO validado.** El arranque de SCO está implementado
   (`AudioManager.startBluetoothSco()`), pero su fiabilidad varía por
   fabricante y debe probarse con el comunicador real.
3. **Cableado del Foreground Service.** `VoiceForegroundService` tiene
   el `TODO` explícito para conectar `AudioEngine` ↔ `UdpTransport`
   (frame capturado → enviado; frame recibido → reproducido). Se dejó
   así porque ese cableado depende de decisiones que solo se pueden
   tomar tras medir latencia real (jitter buffer, tamaño de frame, etc.).
4. **Persistencia de ajustes.** `SettingsRepository` guarda en memoria;
   está aislado para cambiar a `shared_preferences` sin tocar el resto.
5. **Firma de release, iconos, splash screen nativo.**

## Cómo abrir el proyecto

```bash
flutter pub get
flutter run
```

Necesitas Android Studio / Flutter SDK instalados y un dispositivo físico
(WiFi Direct y Bluetooth SCO no funcionan bien en el emulador).

## Siguiente paso recomendado

Antes de seguir con las Fases 6-12 del plan, ejecutar los 4 spikes que
propone el documento:

1. Captura/reproducción real vía HFP/SCO con el comunicador objetivo.
2. Latencia real de UDP sobre WiFi Direct.
3. Comportamiento en segundo plano prolongado.
4. Diferencias entre fabricantes (Samsung, Xiaomi, Motorola, Pixel).

Los resultados de esos spikes deberían decidir: tamaño de frame Opus,
tamaño de buffer de audio, estrategia de jitter buffer y si hace falta
un `WakeLock` explícito en el Foreground Service.
