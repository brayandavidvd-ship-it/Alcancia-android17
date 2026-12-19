# Guía de Contribución / Contributing Guide

¡Gracias por tu interés en contribuir a **Alcancía**! Este proyecto es software libre bajo licencia Apache 2.0 y busca mantenerse simple, privado, rápido y compatible con F-Droid.

Thanks for your interest in contributing to **Alcancía**! This project is free and open-source software under the Apache 2.0 License, focused on staying simple, private, fast, and F-Droid friendly.

---

## Español

### Principios del proyecto
- **Sin anuncios ni rastreadores:** No se aceptan SDKs de publicidad, telemetría ni analítica de terceros.
- **Privacidad y funcionamiento local primero:** Los datos financieros deben permanecer en SQLite (Room) en el dispositivo.
- **Compatibilidad F-Droid:** Evitar dependencias propietarias cerradas (como Google Play Services o Firebase) para funciones centrales.
- **Accesibilidad y rendimiento:** Respetar áreas táctiles mínimas (`48.dp`), soporte de tema oscuro / Material You y fluidez en listas largas.

### Cómo contribuir
1. Haz un fork del repositorio y crea una rama descriptiva (`feat/...` o `fix/...`).
2. Mantén los cambios acotados y alineados con la arquitectura MVVM actual (Kotlin + Jetpack Compose + Room).
3. Antes de abrir un Pull Request, verifica la compilación y pruebas locales:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew assembleDebug
   ./gradlew assembleRelease
   ```
4. No subas llaves privadas, archivos `.env`, `debug.keystore` ni `local.properties`.
5. Describe claramente qué cambiaste, por qué y cómo lo probaste.

### Reportar errores o proponer mejoras
Abre un *Issue* incluyendo:
- Versión de Alcancía y versión de Android.
- Pasos para reproducir el problema (o descripción de la mejora).
- Captura de pantalla opcional (sin datos financieros reales).

---

## English

### Project principles
- **Zero ads or trackers:** Ad SDKs, telemetry, and third-party analytics are not accepted.
- **Offline-first privacy:** Financial data must stay local on the device via SQLite (Room).
- **F-Droid compatibility:** Avoid closed proprietary dependencies (such as Google Play Services or Firebase) for core features.
- **Accessibility & performance:** Maintain `48.dp` minimum touch targets, dark mode / Material You support, and smooth scrolling on long lists.

### How to contribute
1. Fork the repository and create a focused branch (`feat/...` or `fix/...`).
2. Keep changes minimal and aligned with the existing MVVM architecture (Kotlin + Jetpack Compose + Room).
3. Before opening a Pull Request, verify unit tests and builds locally:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew assembleDebug
   ./gradlew assembleRelease
   ```
4. Never commit private keystores, `.env`, `debug.keystore`, or `local.properties`.
5. Clearly describe what changed, why, and how it was verified.

### Reporting issues & feature requests
Open an *Issue* including:
- Alcancía version and Android version.
- Steps to reproduce (or proposal details).
- Optional screenshot (avoiding real personal financial data).
