# Contributing to AetherIsland

Thank you for helping improve **AetherIsland**!  
> Note: This project was **created 100% with the help of AI**. Human and AI-assisted contributions that improve stability, smoothness, device compatibility, or code clarity are warmly welcome.

---

## Modular Architecture Guide

Keep changes scoped to the appropriate layer:

- `domain/model/` — Immutable state models (`IslandState`, `IslandConfig`, `LiveActivity`).
- `domain/repository/` — `IslandRepository` priority arbitration and state updates.
- `data/datastore/` — `SettingsDataStore` persistence (avoid blocking the main thread).
- `service/` & `receiver/` — `IslandAccessibilityService`, `IslandNotificationListener`, `MediaSessionTracker`, and `SystemEventReceiver` (use `goAsync()` with timeouts for receivers).
- `ui/overlay/` — Keep overlay views modular:
  - `OverlayWindowManager.kt` — Pre-allocated hardware-layered `WindowManager` bounds & `DisplayCutout` detection.
  - `SpringPhysics.kt` — Spring specs for expand, collapse, and squish feedback.
  - `DynamicIslandRoot.kt` — Outer pill shell, gestures, and GPU clipping.
  - `CompactIslandContent.kt` — Status-bar-safe compact & split-pill layouts.
  - `ExpandedMediaCard.kt` — Album art glow, scrubber, and media controls.
  - `ExpandedActivityCards.kt` — Call, notification, navigation, timer, progress, and hardware cards.
- `ui/components/` — Reusable UI components like the 16×16 pixel-art `AetherMascot`.
- `ui/screens/` — Setup, onboarding, calibration, and app filter screens.

---

## Testing & Verification

1. **Zero Placeholders:** Every submitted file must compile cleanly with no `TODO` stubs.
2. **Smoothness & Status Bar Check:**
   - Avoid `WRAP_CONTENT` resizing inside `WindowManager` during active spring frames.
   - Keep `CompactPillContent` constrained inside `compactWidthDp` so it never overlaps the status bar clock or battery percentage.
   - Load bitmaps/app icons on `Dispatchers.IO`, never on the main thread.
3. **Build Verification:**
   - Run `./gradlew assembleDebug` locally, or push to your fork and verify the GitHub Actions workflow passes cleanly.

---

## Pull Request Checklist

- [ ] Code compiles cleanly with zero new warnings or errors.
- [ ] Tested on a real device or emulator (especially compact pill width vs. status bar icons).
- [ ] Privacy preserved (no `INTERNET` permission, no telemetry, no screen-content logging).
- [ ] `README.md` or comments updated if new calibration options or permissions were added.
