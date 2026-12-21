<p align="center">
  <img src="docs/images/banner.svg" alt="Alcancía — Finanzas personales privadas" width="100%" />
</p>

<p align="center">
  <a href="https://rookieenough.github.io/Orion-Data/app/?id=alcancia-android17">
    <img src="https://raw.githubusercontent.com/RookieEnough/Orion-Store/main/assets/orion-badge.png" alt="Get it on Orion Store" height="60" />
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-1.4.0%20(versionCode%2018)-5B708B?style=flat-square" alt="Versión 1.4.0 (versionCode 18)" />
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+ (API 24+)" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%20You-4285F4?style=flat-square" alt="Jetpack Compose y Material You" />
  <img src="https://img.shields.io/badge/idiomas-es--MX%20%7C%20en--US-F59E0B?style=flat-square" alt="Idiomas es-MX y en-US" />
  <img src="https://img.shields.io/badge/license-Apache--2.0-blue?style=flat-square" alt="Licencia Apache 2.0" />
</p>

<p align="center">
  <a href="#español">Español</a> ·
  <a href="#english">English</a> ·
  <a href="#capturas-de-pantalla--screenshots">Capturas / Screenshots</a> ·
  <a href="#licencia--license">Licencia / License</a>
</p>

> **ES:** Finanzas personales, metas de ahorro y listas de compras para Android. Privacidad local primero, 100 % sin anuncios ni rastreadores y con asistente de IA multi-API opcional.
>
> **EN:** Personal finance, savings goals, and shopping lists for Android. Local-first privacy, 100% ad-free and tracker-free, with an optional multi-API AI assistant.

---

## Capturas de pantalla / Screenshots

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/1.png" alt="Inicio — Alcancía" width="240" /><br />
      <sub><b>Inicio / Home</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/2.png" alt="Metas — Alcancía" width="240" /><br />
      <sub><b>Metas / Goals</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/3.png" alt="Compras — Alcancía" width="240" /><br />
      <sub><b>Compras / Shopping</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/4.png" alt="Ajustes — Alcancía" width="240" /><br />
      <sub><b>Ajustes / Settings</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="fastlane/metadata/android/es-MX/images/phoneScreenshots/5.png" alt="Teclado numérico — Alcancía" width="240" /><br />
      <sub><b>Teclado numérico / Numeric keypad</b></sub>
    </td>
    <td align="center" width="33%">&nbsp;</td>
  </tr>
</table>

---

## Español

Alcancía te permite llevar el control de tus ingresos, gastos, metas de ahorro y listas de compras directamente en tu teléfono con **Jetpack Compose**, **Material 3** y **Material You**. Todo se guarda de forma local en SQLite (Room), sin cuentas obligatorias, sin Firebase y sin anuncios.

| Dato | Detalle |
| --- | --- |
| **Versión mostrada** | `1.4.0` *(`app/build.gradle.kts` declara `versionCode = 18` / `versionName = "18.0"`)* |
| **ID de paquete** | `io.github.brayandavidvd_ship_it.alcancia` |
| **Compatibilidad** | Android 7.0+ (`minSdk 24`, `targetSdk 36`, `compileSdk 36`) |
| **Idiomas** | Español (`es-MX`, predeterminado) e Inglés (`en-US`) |
| **Descarga** | [Orion Store](https://rookieenough.github.io/Orion-Data/app/?id=alcancia-android17) |
| **Licencia** | [Apache License 2.0](LICENSE) |

### Funciones principales

- **Control financiero 100 % offline:** Ingresos, gastos y ahorros en **Room (SQLite)** con historial por día, selector de mes, movimientos recurrentes y gráfica de 6 meses.
- **Metas de ahorro:** Fija tu meta prioritaria en *Inicio*, registra aportes o retiros desde el teclado numérico integrado y consulta el historial cronológico.
- **Listas de compras inteligentes:** Múltiples listas con presupuesto, controles rápidos (`-` / `+`), sugerencia de precios recientes, panel de opciones y registro del total como gasto en un toque.
- **Asistente IA opcional (multi-API):** Desactivado por defecto. Compatible con **Gemini**, **OpenAI compatible** (endpoint HTTPS propio) y **OpenRouter**. Cada API key se guarda cifrada con **Android Keystore (AES-256/GCM)**; incluye aviso de privacidad sobre servidores externos, streaming en vivo, chip de mes activo, sugerencias 2×2, propuestas con **Confirmar / Deshacer** y dictado por voz (`RecognizerIntent`).
- **Diseño Material You fluido:** Tema claro, oscuro o sistema, colores dinámicos en Android 12+ (o paleta azul oscuro `#5B708B`), modo daltónico, barra inferior deslizable, tarjetas de `24.dp`, animaciones *one-shot* sin destellos y háptica configurable.
- **Seguridad local:** Valida biometría o bloqueo del sistema antes de activar el bloqueo de app; incluye huella digital, PIN de 4 dígitos y restablecimiento de PIN mediante `BiometricPrompt` tras 3 intentos fallidos.
- **Recordatorios y respaldos:** Notificaciones locales editables y exportación/importación completa en JSON.
- **Privacidad total:** Sin anuncios, sin rastreadores y sin SDKs de analítica.

> **Aviso conocido (`en-US`):** El cambio instantáneo de idioma a inglés en *Ajustes → Personalización* puede no funcionar correctamente en algunos dispositivos. Ya estamos trabajando en corregirlo.

### Tecnologías

| Capa | Tecnología |
| --- | --- |
| Lenguaje | Kotlin `2.2.10` |
| Interfaz | Jetpack Compose (BOM `2024.09.00`) + Material 3 / Material You |
| Arquitectura | MVVM con `StateFlow` y Kotlin Coroutines `1.10.2` |
| Base de datos | Room `2.7.0` (SQLite) |
| Seguridad | Android Keystore (`AES-256/GCM`) |
| Red (IA opcional) | OkHttp `4.10.0` · Retrofit `2.12.0` · Moshi `1.15.2` |
| Pruebas | JUnit `4.13.2` · Robolectric `4.16.1` |

### Compilación local

Requiere **JDK 17+** y **Android SDK (`compileSdk 36`)**.

```bash
git clone [https://github.com/brayandavidvd-ship-it/Alcanc%C3%ADa-android17.git](https://github.com/brayandavidvd-ship-it/Alcanc%C3%ADa-android17.git)
cd Alcancía-android17

# APK de depuración
./gradlew assembleDebug

# APK de lanzamiento (release)
./gradlew assembleRelease

# Pruebas unitarias
./gradlew :app:testDebugUnitTest
