<div align="center">

# AetherIsland

**A colorful, zero-ad, open-source Dynamic Island for Android 10–16**  
Apple-style Liquid Glass overlay · Material You & vibrant themes · Smooth 120Hz spring physics

![Version](https://img.shields.io/badge/Release-v1.0.0-6366F1?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)

</div>

---

## Overview

AetherIsland turns the camera cutout area on Android 10–16 into a responsive, floating **Liquid Glass** pill for live music, calls, messages with quick reply, turn-by-turn navigation, timers, downloads, and hardware events. It uses modern geometric visuals, colorful themes, and **zero** network access.

---

## Key Features (`v1.0.0`)

| Area | What's Included |
| :--- | :--- |
| **Liquid Glass Island** | Translucent frosted-glass overlay with specular edge borders, smooth spring morphing, detached circular satellite bubble for dual activities, and swipe-up dismissal. |
| **Color Themes** | Switch live between **Material You** (Android 12+ wallpaper colors), **Aurora**, **Sunset**, **Mint**, and **Glass**. |
| **Live Music Card** | Rounded album art with breathing `Palette` radial glow, 5-bar animated waveform, `basicMarquee()` track text, `MM:SS` scrubber, Favorite heart button, and `-10s` / `Prev` / `Play-Pause` / `Next` / `+10s` controls. |
| **Messages & Calls** | Full-width notification header with glass action buttons (Mark Read, Open, Close), wrapped readable text body, inline `RemoteInput` quick-reply bar, and call controls. |
| **Hardware & Navigation** | Live charging wattage, Bluetooth, ringer mode, screen recording, hotspot popups, turn-by-turn navigation arrows, `tnum` timers, and progress rings. |

---

## Release Roadmap

```mermaid
flowchart TD
    V100["v1.0.0 · Foundation\nLiquid Glass Pill · 5 Themes\nFixed Message & Music Cards · Clean Tag Releases"]
    V110["v1.1.0 · Polish & Blur\nReal RenderEffect Blur · Haptic Ticks\nCompact Lyrics Ticker"]
    V120["v1.2.0 · Smart Context\nPer-App Accent Colors\nAuto-Hide in Landscape Video & Games"]
    V130["v1.3.0 · Audio & Devices\nBluetooth Battery Ring Popups\nQuick Audio Output Switcher"]
    V200["v2.0.0 · Studio\nInteractive Pill Layout Editor\nExportable Theme Presets · Backup/Restore"]

    V100 --> V110 --> V120 --> V130 --> V200
```

See [ROADMAP.md](ROADMAP.md) for the exact goals and checklist for every release, and [CHANGELOG.md](CHANGELOG.md) for what changed in `v1.0.0`.

---

## Warnings & Permissions

> [!WARNING]
> **Experimental Software:** Test AetherIsland thoroughly on your device before relying on it for daily calls or urgent notifications.

> [!IMPORTANT]
> **Android 13–16 Restricted Settings:** For sideloaded APKs, Android greys out Accessibility and Notification Listener toggles by default. To enable them:
> 1. Open **System Settings → Apps → AetherIsland**
> 2. Tap the **3-dot menu (`⋮`)** in the top-right corner
> 3. Tap **Allow restricted settings**

- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`)** is used solely to render the pill above the status bar. It does not read screen content, log keystrokes, or automate taps.
- **100% Offline:** Declares no `INTERNET` permission. No ads, no analytics, and no data leaves your device.
- **Notification Shade Safe:** Keeps the top swipe strip and side status-bar areas clear so pulling down your notification panel always works.

---

## Architecture

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences persistence
├── domain/
│   ├── model/               # Immutable IslandState, IslandConfig & LiveActivity models
│   └── repository/          # Thread-safe StateFlow repository & priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # ModernHeroShapes (animated geometric prism canvas)
    ├── overlay/             # DynamicIslandRoot, CompactIslandContent, ExpandedMediaCard, ExpandedActivityCards
    ├── screens/             # OnboardingScreen, PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/               # Material You + Aurora, Sunset, Mint, and Glass themes
    └── MainActivity.kt      # Single-activity Material 3 dashboard
```

---

## Releases & Building

- **Releases:** Official releases (starting with `v1.0.0`) are published **only** on `v*` git tags or manual `workflow_dispatch`. Routine pushes to `main` compile and upload CI artifacts without creating new releases.
- **Local Build:** Open in Android Studio (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`) and run:
  ```bash
  ./gradlew assembleDebug
  ```
- **Contributing:** Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

---

## Note & License

AetherIsland was created 100% with the help of AI. Released under the [MIT License](LICENSE).
