# Changelog

## [1.0.0] - 2026-12-17

Initial clean public release of **AetherIsland** — a pitch-black OLED Dynamic Island for Android 10–16.

### Added
- **OLED Dynamic Island UI**: Pure `#000000` capsule with hairline `#22242A` rim and subtle activity-tinted rim glow on expansion.
- **Unified Single-Timeline Spring Morph**: Smoothly interpolates width, height, corner radius, and layer fades from one spring progress curve with zero `AnimatedContent` teardown flicker.
- **iOS 18-Inspired Music Live Activity**: `64dp` rounded album art with ambient blurred halo, live animated waveform, expanding capsule scrubber (`MM:SS` / `-MM:SS`), persistent favorites, and balanced transport controls.
- **Interactive Satellite Bubble**: Detached right-side circle for secondary live activities; tapping promotes and expands it immediately while keeping active calls on top.
- **Screen-Space Cutout Detection**: Uses `WindowManager.currentWindowMetrics.windowInsets.displayCutout` (API 30+) and `display.cutout` (API 29) for horizontal and vertical alignment around the hole punch.
- **Unified App Redirection (`AppLaunchHelper`)**: Uses `PendingIntent` with Android 14+ background-activity-start permission and falls back to the app's launcher intent.
- **Priority Arbitration Engine**: Active Calls (`100`) > Hardware Popups (`92`) > Navigation (`88`) > Playing Music (`82`) > Timers (`76`) > Notifications (`68`) > Downloads (`55`) > Paused Music (`45`).
- **Interactive Onboarding & Calibration**: 4-step walkthrough with a live morphing preview pill, per-app blocklist, and real-time geometry sliders.
- **Animated Product Website (`docs/index.html`)**: GitHub Pages landing page with an interactive Dynamic Island simulator.

### Fixed
- Eliminated Android 14–16 overlay jump/clipping artifacts by keeping `Gravity.TOP | Gravity.CENTER_HORIZONTAL` constant and using exact pixel widths with a two-phase transition gate.
- Fixed main pill shifting left when the satellite bubble appeared or exited.
- Fixed compact pill text clipping (`Silent`, `Personal Hotspot`) and expanded music control clipping on `360×804dp` displays.
- Fixed memory leaks by removing unused notification bitmap caching and properly cancelling media palette jobs and listeners on detach.
