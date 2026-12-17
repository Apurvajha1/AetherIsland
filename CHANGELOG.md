# Changelog

## [1.2.0] — 2026-12-17

### Added
- **Live Material You Dynamic Island:** Wrapped the overlay inside `AetherIslandTheme` so changing themes (**Material You**, **Aurora**, **Sunset**, **Mint**, **Lavender**) recolors the pill live. Moved away from translucent glass to crisp, high-contrast tonal Material You surfaces.
- **Starburst Music Card:** 12-lobe scalloped album art (`StarburstCookieShape`, `innerRadiusFraction = 0.78f`), optional Android 12+ `RenderEffect` blur halo, song title + compact lyric/artist ticker, Heart favorite button, Play/Pause pill, and `Prev` / scrubber / `Next` bottom row.
- **One-Tap Preview Music & Test Popup:** Added **Preview Music** directly on the home screen to inspect and test the starburst music card and collapse animation immediately.
- **Smart Priority Engine:** `Calls (100)` > `Hardware (92)` > `Navigation (88)` > `Music (82)` > `Timers (76)` > `Notifications (68)` > `Downloads (55)` plus a live Priority Order chip legend in `MainActivity.kt`.
- **Polish Controls:** Added `Haptic Ticks`, `RenderEffect Blur Halo`, and `Auto-Hide in Landscape` toggles.
- **Full-Bleed Organic Onboarding:** Flowing curved shapes framing every onboarding step behind the text.

### Fixed
- Fixed Dynamic Island collapse flicker by switching the overlay view to `View.LAYER_TYPE_NONE`, animating pill padding & border width with `animateDpAsState`, and extending the post-collapse resize delay.
- Fixed music scrubber thumb clipping inside `ExpandedMediaCard.kt`.
- Fixed expanded message notifications clipping at the top edge and replaced `GlassIconButton` with solid tonal `TonalIconButton`.
- Removed duplicate `ROADMAP.md` so documentation stays in one clean `README.md` + `CHANGELOG.md`.
- Bumped `versionName` to `1.2.0` (`versionCode = 3`).
