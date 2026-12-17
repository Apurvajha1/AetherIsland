# Changelog

All notable releases of **AetherIsland** are documented here.

## [2.0.0] — 2026-12-17

### Added
- **Pure OLED Black Apple Dynamic Island (`#000000`):** Switched the collapsed pill, detached circular satellite bubble, and expanded cards to true OLED pitch black with a hairline `#202227` graphite rim so it blends cleanly into the camera cutout.
- **Apple Music Live Activity Redesign:** Rounded-square album art (`58.dp`, `14.dp` radius) with subtle Android 12+ `RenderEffect` breathing glow, bold white marquee title + muted gray artist / accent lyric ticker, live tinted waveform visualizer, custom **expanding capsule scrubber** (`5.dp` idle → `9.dp` dragging) with `MM:SS` / `-MM:SS` tabular timestamps, and balanced bottom transport row (**Heart**, **Prev**, bouncy **Play/Pause**, **Next**, **Open App**).
- **Interactive Onboarding:** Live morphing pitch-black mini Dynamic Island preview across Music, Call, Timer, and Navigation, stretching capsule page dots, sliding step transitions, and drifting organic ribbons.
- **Updated Documentation & Roadmap:** Expanded `README.md` with the full `v2.1.0` → `v3.0.0` planned feature breakdown, priority table, architecture overview, and pure Kotlin/Compose rationale.

### Fixed
- **Zero-Flicker Windowing & Tap Lock:** Added an `AtomicBoolean` re-entrancy lock on `updateViewLayout`, `360ms` `ACTION_OUTSIDE` guard, `650ms` post-collapse shrink delay, and critically damped Apple-style spring curves (`SpringPhysics.kt`) combined with `pointerInput(Unit)` + `280ms` tap debounce.
- **Dynamic Auto-Priority & Call Detection:** Playing music (`82`) beats timers/alerts/downloads (never calls `100`); paused music drops to `45`. VoIP/WhatsApp calls with Answer/Decline/Hang-up actions promote to `100` even without `CATEGORY_CALL`.
- **Music Reliability & Memory Leaks:** Auto-refreshes stale `MediaController` sessions, persists favorites in `SharedPreferences`, cancels superseded palette jobs, clears `WindowManager` listeners on detach, and drops unused `bigPicture` allocations.
- **Build Fix:** Switched `WaveformVisualizer` call in `OnboardingScreen.kt` to named arguments (`width`, `height`).

## [1.2.1] — 2026-12-17
- Added `pointerInput(Unit)` tap lock, dynamic playing/paused music priority, memory leak cleanup, and dashboard spring animations.

## [1.2.0] — 2026-12-17
- Added live theme sync for overlay, haptics toggle, `RenderEffect` blur halo toggle, landscape auto-hide, and removed duplicate `ROADMAP.md`.

## [1.0.0] — 2026-12-17
- Initial clean Dynamic Island release with modular overlay components and tag-only GitHub Releases.
