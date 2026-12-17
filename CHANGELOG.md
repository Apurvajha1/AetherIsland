# Changelog

## [2.0.0] — 2026-12-17

Biggest visual & stability update yet.

### Added
- **Pure OLED Black Apple Dynamic Island (`#000000`):** Switched both the collapsed pill, detached circular satellite bubble, and expanded cards to true OLED pitch black with a hairline `#202227` graphite rim so it melts into the camera cutout.
- **Apple Music Live Activity Redesign:** Rounded-square album art (`58.dp`, `14.dp` radius) with subtle Android 12+ `RenderEffect` breathing glow, bold white title + muted gray artist / accent lyric line, live waveform visualizer, custom **expanding capsule scrubber** (`5.dp` idle → `9.dp` dragging) with `MM:SS` / `-MM:SS` tabular timestamps, and balanced bottom transport row (**Heart**, **Prev**, bouncy **Play/Pause**, **Next**, **Open App**).
- **Interactive Onboarding:** Live morphing pitch-black mini Dynamic Island preview at the top of every step (morphs across Music, Call, Timer, and Navigation), stretching capsule page dots, sliding step transitions, and gently drifting organic ribbons.

### Fixed
- **Zero-Flicker Windowing & Tap Lock:** Added an `AtomicBoolean` re-entrancy lock on `updateViewLayout`, `360ms` `ACTION_OUTSIDE` guard, `650ms` post-collapse shrink delay, and critically damped Apple-style spring curves (`SpringPhysics.kt`) combined with `pointerInput(Unit)` + `280ms` tap debounce so tapping never interrupts the render loop.
- **Dynamic Auto-Priority & Call Detection:** Playing music (`82`) beats timers/alerts/downloads (never calls `100`); paused music drops to `45`. VoIP/WhatsApp calls with Answer/Decline/Hang-up actions are promoted to `100`.
- **Music Reliability & Memory Leaks:** Auto-refreshes stale `MediaController` sessions, persists favorites in `SharedPreferences`, cancels superseded palette jobs, clears `WindowManager` listeners on detach, and drops unused `bigPicture` allocations.
