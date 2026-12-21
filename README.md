<p align="center">
  <img src="docs/images/banner.svg" alt="Alcancía — Finanzas personales privadas" width="100%" />
</p>

<h1 align="center">Alcancía</h1>

<p align="center">
  <img src="https://img.shields.io/badge/version-1.4.0%20(versionCode%2018)-5B708B?style=flat-square" alt="Versión 1.4.0 (versionCode 18)" />
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+ (API 24+)" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%20You-4285F4?style=flat-square" alt="Jetpack Compose y Material You" />
  <img src="https://img.shields.io/badge/idiomas-es--MX%20%7C%20en--US-F59E0B?style=flat-square" alt="Idiomas es-MX y en-US" />
  <img src="https://img.shields.io/badge/license-Apache--2.0-blue?style=flat-square" alt="Licencia Apache 2.0" />
</p>

[[https://raw.githubusercontent.com/RookieEnough/Orion-Store/main/assets/orion-badge.png]](https://rookieenough.github.io/Orion-Data/app/?id=alcancia-android17)

<p align="center">
  <a href="#español">Español</a> ·
  <a href="#english">English</a> ·
  <a href="#capturas-de-pantalla--screenshots">Capturas / Screenshots</a> ·
  <a href="#instalación-y-compilación">Compilar / Build</a> ·
  <a href="#licencia--license">Licencia / License</a>
</p>

> **ES:** Aplicación libre de finanzas personales, metas de ahorro y listas de compras para Android. Privacidad local primero, 100 % sin anuncios ni rastreadores, con asistente de IA multi-API estrictamente opcional.
>
> **EN:** Free and open-source personal finance, savings goals, and shopping lists app for Android. Local-first privacy, 100% ad-free and tracker-free, with a strictly optional multi-API AI assistant.

---

## Capturas de pantalla / Screenshots

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/1.png" alt="Inicio — Alcancía" width="250" /><br />
      <sub><b>Inicio / Home</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/2.png" alt="Nuevo movimiento — Alcancía" width="250" /><br />
      <sub><b>Metas / objective</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/3.png" alt="Metas de ahorro — Alcancía" width="250" /><br />
      <sub><b>Compras / Shopping</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/4.png" alt="Listas de compras — Alcancía" width="250" /><br />
      <sub><b>Ajustes / Settings</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/5.png" alt="Ajustes — Alcancía" width="250" /><br />
      <sub><b>Teclado numérico / numeric keypad </b></sub>
    </td>
    <td align="center" width="33%">&nbsp;</td>
  </tr>
</table>

---

## Español

Alcancía te ayuda a registrar tus ingresos, gastos, metas de ahorro y listas de compras directamente en tu teléfono con **Jetpack Compose**, **Material 3** y **Material You**. Todo se almacena de forma local en SQLite (Room), sin cuentas obligatorias, sin Firebase y sin publicidad.

- **Versión mostrada:** `1.4.0` *(nota técnica: `app/build.gradle.kts` declara actualmente `versionCode = 18` y `versionName = "18.0"`)*
- **ID de aplicación:** `io.github.brayandavidvd_ship_it.alcancia`
- **Compatibilidad:** Android 7.0+ (`minSdk 24`, `targetSdk 36`, `compileSdk 36`)
- **Idiomas:** Español (`es-MX`, predeterminado) e Inglés (`en-US`)
- **Licencia:** [Apache License 2.0](LICENSE)

### Características principales

- **Control financiero 100 % offline:** Ingresos, gastos y ahorros guardados localmente en **Room (SQLite)**, con historial agrupado por día, selector de mes, movimientos recurrentes y gráfica de 6 meses.
- **Metas de ahorro:** Crea metas, fija tu meta prioritaria en *Inicio*, realiza aportes o retiros con teclado numérico integrado y revisa el historial completo (con cálculo cronológico de retiros corregido).
- **Listas de compras inteligentes:** Múltiples listas con presupuesto, controles rápidos de cantidad (`-` / `+`), sugerencia de precios recientes, panel inferior redondeado de opciones y registro del total como gasto en un toque.
- **Asistente IA en la nube opcional (multi-API):** Desactivado por defecto. Soporta **Gemini**, **OpenAI compatible** (endpoint HTTPS propio) y **OpenRouter**, guardando cada clave API cifrada por separado mediante **Android Keystore (AES-256/GCM)**. Incluye aviso explícito de privacidad sobre servidores externos, streaming en vivo, chip de mes activo, grilla 2×2 de sugerencias, propuestas con **Confirmar / Deshacer** y dictado por voz (`RecognizerIntent`).
- **Español e inglés instantáneo:** Cambio inmediato en *Ajustes → Personalización* que actualiza pantallas, fechas, meses, etiquetas `Hoy/Ayer`, formato numérico, gráficas y el idioma del dictado por voz.
- **Advertencia** La función de cambio de idioma al ingles *es-US* puede que no funcione correctamente en algunos dispositivos.
- **ESTAMOS CORRIGIENDO ESTE ERROR**
- **Material You y diseño fluido:** Tema oscuro, claro o sistema, colores dinámicos en Android 12+ (o paleta azul oscuro nativa `#5B708B`), modo daltónico accesible, barra inferior deslizable, tarjetas simétricas de `24.dp`, teclados y pestañas con animación elástica *one-shot* sin destello blanco y háptica configurable.
- **Seguridad local reforzada:** Antes de activar el bloqueo de app valida que exista biometría o bloqueo del sistema; ofrece desbloqueo por huella digital y PIN de 4 dígitos, con restablecimiento del PIN mediante `BiometricPrompt` tras 3 intentos fallidos cuando la biometría interna no está activa.
- **Recordatorios y respaldos:** Notificaciones locales configurables (hora, frecuencia y mensaje editable) y exportación/importación completa en JSON.
- **Software libre y transparente:** Sin anuncios, sin rastreadores y sin SDKs de analítica en segundo plano.

### Stack técnico

| Capa | Tecnología |
| --- | --- |
| Lenguaje | Kotlin `2.2.10` |
| Interfaz | Jetpack Compose (BOM `2024.09.00`) + Material 3 / Material You |
| Arquitectura | MVVM con `StateFlow` y Kotlin Coroutines `1.10.2` |
| Persistencia local | Room Database `2.7.0` (SQLite) |
| Seguridad de claves | Android Keystore (`AES-256/GCM`) |
| Red (IA opcional) | OkHttp `4.10.0` + Retrofit `2.12.0` + Moshi `1.15.2` |
| Pruebas locales | JUnit `4.13.2` + Robolectric `4.16.1` |

### Instalación y compilación

#### Requisitos

- **JDK 17** o superior
- **Android SDK** con `compileSdk 36`

#### Pasos rápidos

```bash
git clone https://github.com/brayandavidvd-ship-it/Alcanc%C3%ADa-android17.git
cd Alcancía-android17

# Compilar APK de depuración
./gradlew assembleDebug

# Compilar APK de lanzamiento (release)
./gradlew assembleRelease

# Ejecutar pruebas unitarias locales
./gradlew :app:testDebugUnitTest
```

> **Nota para F-Droid y compilación sin llaves:** La firma `release` solo se aplica si existen el keystore (`my-upload-key.jks` o `KEYSTORE_PATH`) y las variables `STORE_PASSWORD` / `KEY_PASSWORD`. Si no están definidas, `./gradlew assembleRelease` genera un APK sin firmar sin fallar. El repositorio no incluye `google-services.json` ni dependencias de Firebase (`dependenciesInfo.includeInApk = false`).

### Documentación y estructura

- [Historial de cambios (CHANGELOG.md)](CHANGELOG.md)
- [Guía de contribución (CONTRIBUTING.md)](CONTRIBUTING.md)
- [Política de privacidad (PRIVACY.md)](PRIVACY.md)
- [Flujo CI (.github/workflows/android-ci.yml)](.github/workflows/android-ci.yml)
- [Metadatos Fastlane (`es-MX` / `en-US`)](fastlane/metadata/android)

---

## English

Alcancía helps you track income, expenses, savings goals, and shopping lists right on your phone with **Jetpack Compose**, **Material 3**, and **Material You**. All data stays locally in SQLite (Room)—no mandatory accounts, no Firebase, and zero ads.

- **Displayed version:** `1.4.0` *(technical note: `app/build.gradle.kts` currently declares `versionCode = 18` and `versionName = "18.0"`)*
- **Application ID:** `io.github.brayandavidvd_ship_it.alcancia`
- **Compatibility:** Android 7.0+ (`minSdk 24`, `targetSdk 36`, `compileSdk 36`)
- **Languages:** Spanish (`es-MX`, default) & English (`en-US`)
- **License:** [Apache License 2.0](LICENSE)

### Key features

- **100% offline finance tracking:** Income, expenses, and savings stored locally in **Room (SQLite)** with day-grouped history, month switcher, recurring entries, and a 6-month overview chart.
- **Savings goals:** Create goals, pin your top goal to *Home*, deposit or withdraw using a built-in numeric keypad, and inspect full goal history (with fixed chronological withdrawal math).
- **Smart shopping lists:** Multiple lists with per-list budgets, quick quantity steppers (`-` / `+`), recent price reuse, a rounded options bottom sheet, and one-tap expense logging.
- **Optional multi-API cloud AI assistant:** Off by default. Supports **Gemini**, **OpenAI-compatible** (custom HTTPS endpoint), and **OpenRouter**, encrypting each API key separately via **Android Keystore (AES-256/GCM)**. Includes an explicit external-server privacy notice, live streaming, active month chip, 2×2 quick suggestion cards, **Confirm / Undo** proposals, and system voice dictation (`RecognizerIntent`).
- **Instant English & Spanish switch:** Change language anytime under *Settings → Personalization* to immediately update every screen, dates, months, `Today/Yesterday` labels, number formatting, charts, and voice dictation language.
- **Material You & fluid design:** Dark, light, or system theme, Android 12+ dynamic colors (or native dark blue `#5B708B`), colorblind-friendly mode, draggable bottom navigation capsule, matching `24.dp` cards, one-shot spring keypads and tabs with no harsh white flashes, and settings-aware haptics.
- **Stronger local security:** Verifies that system biometrics or screen lock is configured before enabling app lock. Supports fingerprint unlock and a 4-digit PIN, with PIN reset via `BiometricPrompt` after 3 failed attempts when in-app biometrics is off.
- **Reminders & backups:** Customizable local notifications (time, schedule, editable message) and full local JSON backup export/import.
- **Free & open-source:** Zero ads, zero trackers, and no background analytics SDKs.

### Tech stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin `2.2.10` |
| UI | Jetpack Compose (BOM `2024.09.00`) + Material 3 / Material You |
| Architecture | MVVM with `StateFlow` and Kotlin Coroutines `1.10.2` |
| Local persistence | Room Database `2.7.0` (SQLite) |
| Key security | Android Keystore (`AES-256/GCM`) |
| Networking (optional AI) | OkHttp `4.10.0` + Retrofit `2.12.0` + Moshi `1.15.2` |
| Local testing | JUnit `4.13.2` + Robolectric `4.16.1` |

### Build & test

#### Prerequisites

- **JDK 17** or newer
- **Android SDK** with `compileSdk 36`

#### Quick commands

```bash
git clone https://github.com/brayandavidvd-ship-it/Alcanc%C3%ADa-android17.git
cd Alcancía-android17

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run local unit tests
./gradlew :app:testDebugUnitTest
```

> **F-Droid & keyless build notes:** Release signing is applied only when `my-upload-key.jks` (or `KEYSTORE_PATH`) and `STORE_PASSWORD` / `KEY_PASSWORD` are provided. Otherwise `./gradlew assembleRelease` succeeds with an unsigned APK. The repository contains no `google-services.json` and no Firebase SDKs (`dependenciesInfo.includeInApk = false`).

### Documentation & layout

- [Changelog (CHANGELOG.md)](CHANGELOG.md)
- [Contributing guide (CONTRIBUTING.md)](CONTRIBUTING.md)
- [Privacy policy (PRIVACY.md)](PRIVACY.md)
- [CI workflow (.github/workflows/android-ci.yml)](.github/workflows/android-ci.yml)
- [Fastlane metadata (`es-MX` / `en-US`)](fastlane/metadata/android)

---

## Licencia / License

Copyright 2026 **PixelX_O** · Creado por **PixelX_O** y **Google Studio**.

Este proyecto se distribuye bajo la licencia **Apache License, Version 2.0**. Consulta el archivo [LICENSE](LICENSE) para más detalles.

This project is licensed under the **Apache License, Version 2.0**. See the [LICENSE](LICENSE) file for details.
