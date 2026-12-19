# Changelog

All notable changes to **Alcancía** are documented in this file.
Format based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.4.0] - 2026-12-19 (`versionCode 15`)

### Added
- **Adaptive Material You by default:** Added an interface visual style selector in Settings to switch between dynamic system colors (Android 12+, default) and Alcancía's native dark blue palette (`#5B708B`).
- **Draggable bottom navigation capsule:** Added horizontal scrubbing gesture with live tab switching, spring-animated floating oval indicator, and tick haptics across the 4 main tabs.
- **Settings-aware haptics helper:** Unified tactile feedback across navigation, month selector, AI action buttons, goals, shopping lists, and AI chat honoring the user's vibration level in Settings (`OFF`, `LOW`, `MEDIUM`, `HIGH`).
- **Reversible AI action proposals:** Added in-memory undo support for confirmed assistant actions (transactions, goal deposits/withdrawals, goals, shopping lists/items) without modifying the Room database schema.
- **Active month context chip:** Added a compact read-only active month & year chip in the AI Assistant header.
- **Voice listening feedback:** Added smooth animated border highlight and start/end haptic cues when using voice dictation in the AI Assistant bar.
- **Repository documentation & CI:** Added bilingual `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `PRIVACY.md`, Fastlane v15 changelogs (`es-MX`/`en-US`), English Fastlane icon, and GitHub Actions Android CI workflow.

### Changed
- **AI Assistant redesign (Minimalist Balance + Expressive You):**
  - Replaced static empty-state circle with an organic emblem (one-shot spring entrance, no continuous heavy loops).
  - Replaced the 4 vertical suggestion pills with a 2×2 compact card grid featuring icons and elastic press scale (`0.96f`).
  - Wrapped both user and assistant messages in asymmetric high-contrast dark bubbles.
  - Replaced `Cancelar` with compact **Deshacer** / **Confirmar** actions (discarding before confirmation and undoing after confirmation when reversible).
  - Simplified the typing indicator to a sober 3-dot pulse without bouncing icon loops.
- **Expressive You UI micro-animations:**
  - Animated progress donut ring sweep with organic spring in Home and Goals.
  - Added elastic press scale and subtle corner morphing to AI bar `+` and microphone buttons.
  - Converted shopping list item groups to spring-reordered rows with animated checkbox and text transitions.
  - Kept long transaction lists and settings screens lightweight for steady 60/120 fps scrolling.
- Updated displayed version label in *Settings → Info* to `1.4.0`.

### Fixed
- **Goals savings calculation:** Removed per-step `coerceAtLeast(0.0)` during reverse-chronological withdrawal accumulation in `goalsWithProgressState` so withdrawals are properly subtracted before clamping the final displayed goal balance.

## [1.3.1] (`versionCode 14`)

### Changed
- Updated `applicationId` to `io.github.brayandavidvd_ship_it.alcancia` for F-Droid readiness (keeping `namespace = "com.example"` unchanged).
- Removed unused Google Services plugin references.
- Made release signing configuration optional so `./gradlew assembleRelease` succeeds when private keystore credentials are absent.

## [1.3.0]

### Added
- 100% offline personal finance tracking backed by Android Room (SQLite).
- Savings goals with progress rings, priority pinning on Home, numeric keypad deposits/withdrawals, and history.
- Smart shopping lists with per-list budgets, purchased state, recent price suggestions, and one-tap expense logging.
- Optional cloud AI assistant using user-provided Gemini API key over open REST (OkHttp) with system voice dictation (`RecognizerIntent`).
- Customization & accessibility: dark/light/system themes, colorblind palette, accent colors, card styles, density, and numeric font selection.
- Local biometric/PIN lock, customizable local reminders, and JSON backup import/export.
