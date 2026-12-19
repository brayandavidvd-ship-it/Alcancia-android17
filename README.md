# Alcancía v1.4.0

> **ES:** Aplicación de control financiero personal, metas de ahorro y listas de compras para Android. Software libre, 100% sin anuncios ni rastreadores.
>
> **EN:** Personal finance tracker, savings goals, and shopping lists for Android. Free and open-source software, 100% ad-free and tracker-free.

[Español](#español) · [English](#english) · [Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md) · [Privacy](PRIVACY.md) · [License](LICENSE)

---

## Español

Alcancía es una aplicación moderna y minimalista para Android construida con **Jetpack Compose**, **Material 3** y **Material You**. Permite llevar el control de tus ingresos, gastos, metas de ahorro y listas de compras directamente en tu dispositivo, con soporte opcional para un asistente financiero en la nube usando tu propia clave de Gemini.

- **Versión actual:** `1.4.0` (`versionCode 15`)
- **ID de aplicación:** `io.github.brayandavidvd_ship_it.alcancia`
- **Compatibilidad:** Android 7.0+ (`minSdk 24`, `targetSdk 36`)
- **Licencia:** Apache License 2.0

### Novedades y rediseño en v1.4.0

- **Material You adaptativo por defecto:** Nueva opción en *Ajustes → Interfaz* para usar los colores dinámicos del sistema en Android 12+ (activada de forma predeterminada) o volver al estilo nativo azul oscuro (`#5B708B`) de Alcancía. Los bordes degradados del recuadro de IA conservan su acento visual distintivo.
- **Cápsula de navegación inferior deslizable:** Ahora puedes tocar cada icono o deslizar el dedo horizontalmente sobre la barra inferior para cambiar de pestaña en vivo, con indicador ovalado animado por resorte (*Expressive You*) y respuesta háptica sutil al cruzar cada sección.
- **Animaciones Expressive You medidas y fluidas:**
  - Anillo de progreso en *Inicio* y *Metas* con barrido suave tipo resorte.
  - Botones de la barra de IA (`+` y micrófono) con escala elástica al presionar y cambio sutil de redondeo.
  - Listas de compras con reordenamiento animado por resorte y transición suave en casilla y texto al marcar/desmarcar artículos.
  - Listas largas de movimientos y ajustes mantenidos ligeros para priorizar 60/120 fps estables.
- **Asistente IA rediseñado (Balance Minimalista + Expressive You):**
  - Encabezado compacto con chip de contexto del **mes y año activo**, selector de modelo y micro-háptica al cambiar entre `3.5 Flash-Lite` y `3.5 Flash`.
  - Estado vacío con emblema orgánico (entrada suave por resorte, sin animaciones infinitas pesadas) y **grilla 2×2** de tarjetas rápidas con escala elástica (`0.96f`).
  - Burbujas asimétricas de alto contraste para usuario y asistente.
  - Tarjetas de acción compactas con botones **Deshacer** y **Confirmar**: antes de confirmar descartan la propuesta pendiente y, una vez confirmada, permiten **deshacer el cambio real** en sesión (sin alterar el esquema de Room).
  - Indicador de carga sobrio de tres puntos y barra inferior con resalte suave de borde y háptica de inicio/fin al activar el dictado por voz.
- **Háptica unificada respetando Ajustes:** Todas las vibraciones nuevas (navegación, selector de mes, barra de IA, metas, compras y asistente) obedecen la intensidad elegida en *Ajustes*.
- **Corrección en el cálculo de Metas:** Se corrigió la acumulación cronológica de retiros en metas de ahorro para evitar que un retiro se pierda al calcular el monto ahorrado.

### Características principales

- **Control financiero 100% offline:** Ingresos, gastos y ahorros almacenados localmente en SQLite mediante Android Room, sin cuentas obligatorias ni servidores propios.
- **Software libre sin anuncios ni rastreadores:** Cero SDKs de publicidad, cero analítica oculta y sin telemetría en segundo plano.
- **Metas de ahorro con anillo de progreso:** Crea metas, fija tu meta prioritaria en *Inicio*, aporta o retira con teclado numérico y revisa el historial por meta.
- **Listas de compras inteligentes:** Múltiples listas, presupuesto por lista, marcado de productos comprados, sugerencia de precios recientes y registro del total como gasto en un toque.
- **Asistente en la nube opcional (Gemini) con voz:** Activación bajo demanda con tu propia clave API vía REST abierto (OkHttp) y dictado por voz mediante `RecognizerIntent` del sistema (sin permisos peligrosos de micrófono).
- **Personalización y accesibilidad:** Modo oscuro, modo claro o sistema, Material You o azul oscuro nativo, modo daltónico, densidad y tipografía numérica configurable.
- **Seguridad local:** Bloqueo biométrico por huella digital y código PIN numérico configurable.
- **Recordatorios locales personalizables:** Avisos diarios, días hábiles o fines de semana con mensaje editable.
- **Respaldos locales en JSON:** Exportación e importación de copias de seguridad completas directamente en tu dispositivo.

### Tecnologías y arquitectura

- **Lenguaje:** Kotlin
- **Interfaz:** Jetpack Compose + Material Design 3 + Material You
- **Arquitectura:** MVVM con `StateFlow` y Kotlin Coroutines
- **Persistencia local:** Room Database (SQLite)
- **Red (asistente opcional):** OkHttp + JSON REST abierto
- **Metadatos de tienda:** Fastlane (`es-MX` y `en-US`) compatible con F-Droid

### Compilación y pruebas

#### Requisitos previos

- **JDK 17** o superior
- **Android SDK** con `compileSdk 36`

#### Comandos de compilación

```bash
# Compilar APK de depuración
./gradlew assembleDebug

# Compilar APK de lanzamiento (release)
./gradlew assembleRelease

# Ejecutar pruebas unitarias locales
./gradlew :app:testDebugUnitTest
```

#### Notas para F-Droid y compilación sin llaves

- La firma `release` solo se aplica si existen el archivo `my-upload-key.jks` (o `KEYSTORE_PATH`) y las variables de entorno `STORE_PASSWORD` y `KEY_PASSWORD`. Si no están presentes, `./gradlew assembleRelease` genera un APK sin firmar sin fallar.
- El proyecto no incluye `google-services.json`, SDKs de Firebase ni dependencias de publicidad o rastreo.
- Si deseas compilar con una clave de Gemini preconfigurada en entorno local, revisa `.env.example`.

### Documentación del repositorio

- [Historial de cambios (CHANGELOG.md)](CHANGELOG.md)
- [Guía de contribución (CONTRIBUTING.md)](CONTRIBUTING.md)
- [Política de privacidad (PRIVACY.md)](PRIVACY.md)
- [Licencia Apache 2.0 (LICENSE)](LICENSE)

### Estructura principal

- `app/` — Código fuente Android (Kotlin + Jetpack Compose + Room + pruebas unitarias)
- `fastlane/metadata/android/` — Descripciones, capturas, iconos y notas de versión (`es-MX` y `en-US`)
- `.github/workflows/` — Flujo de integración continua (CI) para pruebas y compilación

### Créditos

Creado por **PixelX_O** y **Google Studio**.

---

## English

Alcancía is a modern, minimalist Android app built with **Jetpack Compose**, **Material 3**, and **Material You**. It lets you track income, expenses, savings goals, and shopping lists locally on your device, with optional support for a cloud assistant using your own Gemini API key.

- **Current version:** `1.4.0` (`versionCode 15`)
- **Application ID:** `io.github.brayandavidvd_ship_it.alcancia`
- **Compatibility:** Android 7.0+ (`minSdk 24`, `targetSdk 36`)
- **License:** Apache License 2.0

### What's new & redesigned in v1.4.0

- **Adaptive Material You by default:** New setting under *Settings → Interface* to use Android 12+ dynamic system colors (enabled by default) or switch back to Alcancía's native dark blue theme (`#5B708B`). The AI input bar retains its signature gradient border accent.
- **Draggable bottom navigation capsule:** Tap any icon or drag horizontally across the capsule to switch tabs live, featuring a spring-animated floating indicator (*Expressive You*) and subtle tick haptics when crossing sections.
- **Measured Expressive You animations:**
  - Smooth spring-animated progress donut rings in *Home* and *Goals*.
  - Elastic press scale and subtle corner morphing on the AI bar `+` and microphone buttons.
  - Spring reordering and animated checkbox/text transitions when toggling shopping list items.
  - Lightweight movement lists and settings screens to sustain smooth 60/120 fps performance.
- **Redesigned AI Assistant (Minimalist Balance + Expressive You):**
  - Compact header with an **active month & year context chip**, model selector, and micro-haptics when switching between `3.5 Flash-Lite` and `3.5 Flash`.
  - Empty state with a subtle organic emblem (one-shot spring entrance, no heavy infinite loops) and a **2×2 suggestion card grid** with elastic press scale (`0.96f`).
  - Asymmetric high-contrast chat bubbles for both user and assistant messages.
  - Compact action proposal rows with **Undo** and **Confirm**: discards pending proposals before confirmation and lets you **undo real changes** after confirmation via in-memory snapshots (no Room schema changes).
  - Sober 3-dot loading indicator and bottom input bar with soft border highlight and start/end haptic feedback during voice dictation.
- **Settings-aware unified haptics:** All new tactile feedback (navigation, month selector, AI bar, goals, shopping lists, and assistant) respects the vibration intensity selected in *Settings*.
- **Goals balance calculation fix:** Fixed chronological accumulation of savings withdrawals so withdrawals are no longer lost during balance calculation.

### Key features

- **100% offline finance tracking:** Income, expenses, and savings stored locally in SQLite via Android Room, with no mandatory accounts or backend servers.
- **Free & open-source with zero ads or trackers:** No ad SDKs, hidden analytics, or background telemetry.
- **Savings goals with progress rings:** Create goals, pin a priority goal to *Home*, deposit or withdraw with a custom keypad, and inspect goal history.
- **Smart shopping lists:** Multiple lists, per-list budgets, purchased check-off, recent price reuse, and one-tap expense logging.
- **Optional cloud assistant (Gemini) with voice input:** Opt-in using your own API key via open REST (OkHttp) and system `RecognizerIntent` dictation (no sensitive microphone runtime permission).
- **Customization & accessibility:** Dark, light, or system theme, Material You or native dark blue, colorblind-friendly mode, density, and numeric font options.
- **Local security:** Biometric fingerprint unlock and configurable numeric PIN.
- **Customizable local reminders:** Daily, weekday, or weekend notifications with editable message text.
- **Local JSON backups:** Export and import full data backups directly on your device.

### Tech stack & architecture

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material Design 3 + Material You
- **Architecture:** MVVM with `StateFlow` and Kotlin Coroutines
- **Local persistence:** Room Database (SQLite)
- **Networking (optional assistant):** OkHttp + open JSON REST
- **Store metadata:** Fastlane (`es-MX` and `en-US`), F-Droid ready

### Build & test

#### Prerequisites

- **JDK 17** or newer
- **Android SDK** with `compileSdk 36`

#### Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run local unit tests
./gradlew :app:testDebugUnitTest
```

#### F-Droid & keyless release build notes

- Release signing is applied only when `my-upload-key.jks` (or `KEYSTORE_PATH`) and the `STORE_PASSWORD` / `KEY_PASSWORD` environment variables exist. Otherwise `./gradlew assembleRelease` succeeds with an unsigned release APK.
- The repository contains no `google-services.json`, Firebase SDKs, or ad/tracking libraries.
- See `.env.example` if you want to provide an optional local Gemini key at build time.

### Repository documentation

- [Changelog (CHANGELOG.md)](CHANGELOG.md)
- [Contributing guide (CONTRIBUTING.md)](CONTRIBUTING.md)
- [Privacy policy (PRIVACY.md)](PRIVACY.md)
- [Apache License 2.0 (LICENSE)](LICENSE)

### Project layout

- `app/` — Android source code (Kotlin + Jetpack Compose + Room + unit tests)
- `fastlane/metadata/android/` — Store descriptions, screenshots, icons, and changelogs (`es-MX` and `en-US`)
- `.github/workflows/` — GitHub Actions CI workflow for unit tests and build verification

### Credits

Created by **PixelX_O** and **Google Studio**.
