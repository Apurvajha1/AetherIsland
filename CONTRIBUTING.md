# Contributing to AetherIsland

Thanks for helping improve **AetherIsland**! Bug fixes, smoothness improvements, device-compatibility tuning, and clean documentation PRs are all welcome.

---

## Modular Architecture

Keep changes focused inside the right layer:

- `domain/model/` — Immutable state models (`IslandState`, `IslandConfig`, `AppThemeId`, `LiveActivity`).
- `domain/repository/` — `IslandRepository` priority arbitration and state updates.
- `data/datastore/` — `SettingsDataStore` persistence (never block the main thread).
- `service/` & `receiver/` — `IslandAccessibilityService`, `IslandNotificationListener`, `MediaSessionTracker`, and `SystemEventReceiver`.
- `ui/components/` — Reusable visual elements such as `ModernHeroShapes`.
- `ui/overlay/` — Modular Dynamic Island overlay:
  - `OverlayWindowManager.kt` — Hardware-layered window bounds, `DisplayCutout` measurement, and notification-shade clearance.
  - `SpringPhysics.kt` — Expand, collapse, and squish spring curves.
  - `WaveformVisualizer.kt` — 5-bar animated audio waveform.
  - `DynamicIslandRoot.kt` — Liquid Glass container, gestures, and detached satellite bubble.
  - `CompactIslandContent.kt` — Status-bar-safe compact pill views.
  - `ExpandedMediaCard.kt` — Album art glow, scrubber, Favorite toggle, and transport controls.
  - `ExpandedActivityCards.kt` — Calls, notifications with inline reply, navigation, timers, progress, and hardware cards.
- `ui/screens/` — Onboarding, setup, calibration, and app filter screens.
- `ui/theme/` — Material You and colorful Material 3 theme definitions.

---

## Development Guidelines

1. **No Placeholders:** Every file must compile cleanly with zero `TODO` stubs.
2. **Smoothness & Shade Safety:**
   - Avoid `WRAP_CONTENT` resizing in `WindowManager` during active animations.
   - Keep the collapsed pill clear of the top swipe strip and side status-bar icons.
   - Load icons and bitmaps on `Dispatchers.IO`, never on the main thread.
3. **Privacy First:** Do not add `INTERNET` permission, analytics, or screen-content reading.
4. **Release Hygiene:** Push feature PRs to `main`. Releases are cut only via `v*` tags—update `CHANGELOG.md` and `ROADMAP.md` when preparing a release.

---

## Pull Request Checklist

- [ ] Code compiles cleanly with `./gradlew assembleDebug`.
- [ ] Tested on a real device or emulator (including notification shade pull-down and expanded message fit).
- [ ] Documentation (`README.md`, `CHANGELOG.md`, or `ROADMAP.md`) updated if features or behavior changed.
- [ ] Privacy guarantees remain intact (zero network access).
