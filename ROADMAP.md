# AetherIsland Roadmap

Clear, focused goals for each release so every version ships meaningfully better without bloat or broken features.

```mermaid
flowchart LR
    V100["v1.0.0\nFoundation"] --> V110["v1.1.0\nBlur & Haptics"]
    V110 --> V120["v1.2.0\nSmart Context"]
    V120 --> V130["v1.3.0\nAudio & Devices"]
    V130 --> V200["v2.0.0\nCustomization Studio"]
```

## v1.0.0 — Clean Foundation (Current)
- Apple-style **Liquid Glass** overlay with specular border highlights and detached satellite bubble.
- 5 live color themes (**Material You**, **Aurora**, **Sunset**, **Mint**, **Glass**) and modern geometric UI artwork.
- Fixed expanded message layout (no top clipping), notification shade pull-down clearance, and fixed-width horizontal centering.
- Live music card with `Palette` radial glow, waveform visualizer, `MM:SS` scrubber, Favorite heart toggle, and `AudioManager` media-key fallback.
- Tag-only GitHub Releases (`v*`) so pushes to `main` never spam broken builds.

## v1.1.0 — Visual Polish & Haptics
- Optional real `RenderEffect` blur behind the expanded glass card on Android 12+.
- Subtle haptic feedback ticks on expand, collapse, favorite, and swipe-dismiss.
- Smooth animated lyrics ticker preview for supported media players.

## v1.2.0 — Smart Context & Ergonomics
- Per-app custom accent colors in the App Filter tab.
- Automatic hide/fade when watching fullscreen landscape video or playing games.
- Improved OEM battery-killer detection tips (HyperOS, OneUI, ColorOS).

## v1.3.0 — Audio & Connectivity
- Circular Bluetooth earbud battery ring popups on connect.
- Quick audio output switcher inside the expanded music card (Speaker / Headphones / Bluetooth).

## v2.0.0 — Customization Studio
- Visual interactive pill editor with live drag-and-resize calibration.
- Shareable JSON theme presets with import/export and backup/restore.
