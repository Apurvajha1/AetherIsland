<div align="center">

# AetherIsland

**An OLED-black, Apple-inspired Dynamic Island for Android 10–16**  
Pitch-black `#000000` pill · Fluid spring physics · Music Live Activity · Zero ads · 100% offline

![Version](https://img.shields.io/badge/Release-v2.0.0-000000?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-30D158?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-FF9F0A?style=for-the-badge)

</div>

AetherIsland turns the camera cutout area on Android 10–16 into a pitch-black (`#000000`), Apple-inspired Dynamic Island for live music, calls, messages with quick reply, turn-by-turn navigation, timers, downloads, and hardware events—with **zero** ads, zero trackers, and zero internet permission.

## What's Inside (`v2.0.0`)

| Area | Highlights |
| :--- | :--- |
| **Apple OLED Pill** | True `#000000` pitch-black background with a hairline `#202227` graphite rim that melts into the camera cutout, plus a detached circular satellite bubble for dual live activities. |
| **Music Live Activity** | Rounded-square album art with ambient Android 12+ `RenderEffect` glow, live tinted waveform, custom **expanding capsule scrubber** (`5.dp` → `9.dp` on drag) with `MM:SS` / `-MM:SS` timestamps, persistent Heart favorites, and bouncy transport controls. |
| **Smart Auto-Priority** | Calls always stay on top; actively playing music rises above timers, messages, and downloads; paused music automatically drops to priority `45` so incoming alerts surface naturally. |
| **Interactive Onboarding** | Live morphing mini Dynamic Island preview across Music, Call, Timer, and Navigation, stretching capsule page dots, sliding step transitions, and drifting organic ribbons. |
| **Themes & Polish** | Switch app UI live between **Material You**, **Aurora**, **Sunset**, **Mint**, and **Lavender**; includes haptic ticks, `RenderEffect` glow toggle, and auto-hide in landscape. |

## Priority Order

```text
Calls (100)  >  Hardware (92)  >  Navigation (88)  >  Playing Music (82)  >  Timers (76)  >  Notifications (68)  >  Downloads (55)  >  Paused Music (45)
```

VoIP and messaging calls with Answer / Decline / Hang-up actions are promoted to priority `100` automatically even if the app omits `CATEGORY_CALL`.

## Release Roadmap & Planned Features

```mermaid
flowchart TD
    V200["v2.0.0 (Current) · Apple OLED Redesign\nPitch-Black #000000 Pill · Music Live Activity\nAnti-Flicker Windowing · Interactive Onboarding"]
    V210["v2.1.0 · Audio & Synced Lyrics\nReal-Time LRC Lyrics · Audio Output Switcher\nBluetooth Earbud Battery Rings"]
    V220["v2.2.0 · Live Activities Pro\nSports & Delivery Trackers · Focus Mode Mute Rules\nPer-App Custom Pill Accent Colors"]
    V230["v2.3.0 · Gestures & Polish\nPinch/Swipe-Down Quick Actions · Smart Charging ETA\nScreen-Off Minimal AOD Peek"]
    V300["v3.0.0 · Customization Studio\nInteractive Drag-to-Resize Calibration\nBackup/Restore & Shareable Theme Presets"]

    V200 --> V210 --> V220 --> V230 --> V300
```

### Planned Feature Breakdown
- **`v2.1.0` — Audio & Synced Lyrics:** Time-synced LRC lyric ticker inside the expanded music card, quick output switcher (Phone Speaker / Wired / Bluetooth), and circular Bluetooth earbud battery ring popups on connect.
- **`v2.2.0` — Live Activities Pro:** Live score/delivery countdown cards, smart Focus/DND mute rules per app, and custom per-app accent colors in the App Filter tab.
- **`v2.3.0` — Gestures & Ergonomics:** Swipe-down gesture shortcuts, smarter charging wattage & estimated time-to-full display, and an optional low-power minimal AOD peek.
- **`v3.0.0` — Customization Studio:** Visual drag-and-resize cutout calibration studio plus one-tap backup/restore and shareable JSON preset packs.

See **[CHANGELOG.md](CHANGELOG.md)** for full release history.

## Warnings & Permissions

> [!WARNING]
> **Experimental Software:** Test AetherIsland thoroughly on your device before relying on it for daily calls or urgent notifications.

> [!IMPORTANT]
> **Android 13–16 Restricted Settings:** For sideloaded APKs, open **System Settings → Apps → AetherIsland → 3-dot menu (⋮) → Allow restricted settings** before enabling Accessibility and Notification Access.

- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`)** is used solely to render the pill above the status bar. It never reads screen content or logs keystrokes.
- **100% Offline:** Declares no `INTERNET` permission.

## Why Pure Kotlin + Compose?

AetherIsland uses pure **Kotlin + Jetpack Compose** rather than mixing C++/NDK or Rust. For a lightweight status-bar overlay driven by spring animations and Android binder callbacks, JNI bridge overhead and multi-ABI native builds add fragility without measurable speed gains over ART-compiled Kotlin and GPU-backed Compose layers.

## Architecture

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences persistence
├── domain/
│   ├── model/               # Immutable IslandState, IslandConfig & LiveActivity models
│   └── repository/          # Thread-safe StateFlow repository & dynamic priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # IslandShapes, HapticHelper & ModernHeroShapes
    ├── overlay/             # DynamicIslandRoot, CompactIslandContent, ExpandedMediaCard, ExpandedActivityCards, SpringPhysics
    ├── screens/             # OnboardingScreen, PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/               # Material You + Aurora, Sunset, Mint & Lavender themes
    └── MainActivity.kt      # Single-activity Material 3 dashboard
```

## Building & Releases

- Official releases publish **only** on `v*` git tags or manual `workflow_dispatch`.
- Build artifacts are uploaded under **`AetherIsland-Artifacts`**.
- Local build: `./gradlew assembleDebug` (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`).
- Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

---

AetherIsland was created 100% with the help of AI. Released under the [MIT License](LICENSE).
