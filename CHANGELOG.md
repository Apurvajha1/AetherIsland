# Changelog

## [1.0.0] — 2026-12-17

Initial clean official release.

### Highlights
- **Pure OLED Black Apple Dynamic Island (`#000000`):** Pitch-black pill with a hairline `#202227` graphite rim and detached circular satellite bubble for dual live activities.
- **Apple Music Live Activity:** Rounded-square album art with ambient Android 12+ `RenderEffect` glow, live tinted waveform, expanding capsule scrubber (`5.dp` → `9.dp` on drag) with `MM:SS` / `-MM:SS` timestamps, persistent Heart favorites, and bouncy transport controls.
- **Smart Priority Engine:** `Calls (100)` > `Hardware (92)` > `Navigation (88)` > `Playing Music (82)` > `Timers (76)` > `Notifications (68)` > `Downloads (55)` > `Paused Music (45)`.
- **Interactive Onboarding:** Live morphing mini Dynamic Island preview across Music, Call, Timer, and Navigation with drifting organic ribbons.
- **Stability & Alignment Fixes:** Centered expanded cards horizontally (`targetX = 0`), fixed compact pill top-edge text clipping (`paddingV = 0.dp`, `compactHeightDp = 36f`, `offsetY >= 10`), tightened collapse fade-out timing (`38ms`), locked `updateViewLayout` against re-entrancy, and cleared unused allocations/listeners.
