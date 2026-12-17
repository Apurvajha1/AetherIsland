# Changelog

All notable releases of **AetherIsland** are documented here.

## [1.0.0] — 2026-12-17

First clean official release.

### Added
- **Liquid Glass Dynamic Island** with translucent frosted styling, specular gradient borders, and Apple-style detached circular satellite bubble for dual activities.
- **5 Colorful Themes:** Material You (Android 12+ wallpaper colors), Aurora, Sunset, Mint, and Glass.
- **Modern Geometric Artwork:** Replaced legacy character assets with GPU-accelerated `ModernHeroShapes` and a colorful overlapping glass app icon.
- **Live Music Card:** Ambient `Palette` radial glow, animated 5-bar waveform, `basicMarquee()` track info, interactive `MM:SS` scrubber, Favorite heart toggle, and `-10s` / `Prev` / `Play-Pause` / `Next` / `+10s` controls.
- **Modular Overlay Architecture:** Split overlay UI into `DynamicIslandRoot`, `CompactIslandContent`, `ExpandedMediaCard`, and `ExpandedActivityCards`.
- **Clean Release Workflow:** GitHub Releases now publish only on `v*` tags or manual `workflow_dispatch`.
- **Documentation:** Added `ROADMAP.md` with release flowchart and `CHANGELOG.md`.

### Fixed
- Fixed expanded message notifications clipping at the top edge when opened.
- Fixed notification panel pull-down being blocked by the collapsed overlay window.
- Fixed horizontal right-edge jump when closing expanded cards.
- Fixed auto-cutout blinking caused by repeated `DisplayCutout` inset recalculations.
- Fixed expanded music button/slider taps being intercepted by outer drag gestures.
- Fixed `GlassIconButton` trailing-lambda compilation error in `ExpandedActivityCards.kt`.
- Removed all legacy anime/mascot code and references.
