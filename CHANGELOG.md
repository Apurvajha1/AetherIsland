# Changelog

## [1.2.1] — 2026-12-17

### Fixed
- **Tap Render-Loop Flicker:** Replaced mode-keyed `pointerInput(state.mode, primary.id)` with stable `pointerInput(Unit)` + `rememberUpdatedState` and a `260ms` tap debounce lock in `DynamicIslandRoot.kt`. In `OverlayWindowManager.kt`, added a `320ms` `ACTION_OUTSIDE` guard, wrapped `updateViewLayout` in `post { ... }` so it never interrupts a Compose frame, and increased post-collapse shrink delay to `580ms`.
- **Auto-Priority Engine:** Actively playing music holds priority `82` (over timers `76`, alerts `68`, downloads `55`; never calls `100`). **Paused music now dynamically drops to `45`** so notifications and timers appear naturally above paused media. Also expanded call detection to catch VoIP/WhatsApp calls with Answer/Decline/Hang-up actions even without `CATEGORY_CALL`.
- **Music Reliability & Persistent Favorites:** `MediaSessionTracker.kt` now refreshes stale `MediaController` sessions before dispatching commands, prefers actively playing sessions, falls back safely to `AudioManager` media keys, and persists hearted songs in `SharedPreferences`.
- **Memory Leaks:** Cancelled superseded palette extraction jobs, cleared `WindowManager` touch/insets listeners on detach, removed unused `bigPicture` bitmap allocations from notifications, cancelled duplicate popup coroutine jobs in `IslandRepository.kt`, and switched `MainActivity.kt` `SettingsDataStore` calls to `applicationContext`.

### Improved
- **Expressive Music Card:** Breathing `RenderEffect` blur halo behind rotating 12-lobe starburst album art, smooth `animateColorAsState` palette transitions, bouncy Favorite Heart chip, Material 3 Expressive morphing Play/Pause pill (circle <-> rounded square), and unclipped `32.dp` scrubber.
- **More Animations Everywhere:** Added `animateContentSize` spring transitions and bouncy icon scaling on dashboard toggle cards plus gently drifting organic background shapes in `OnboardingScreen.kt`.
