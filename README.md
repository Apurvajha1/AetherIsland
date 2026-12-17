<div align="center">

# AetherIsland

**A pitch-black, Apple-inspired Dynamic Island for Android 10–16**  
OLED `#000000` pill · Fluid spring physics · Music Live Activity · Zero ads · 100% offline

![Release](https://img.shields.io/badge/Release-v1.0.0-000000?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-30D158?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-FF9F0A?style=for-the-badge)

</div>

AetherIsland turns the camera cutout area on Android 10–16 into a pure pitch-black (`#000000`), Apple-inspired Dynamic Island for live music, calls, messages with quick reply, turn-by-turn navigation, timers, downloads, and hardware events—with **zero** ads, zero trackers, and zero internet permission.

## Features

| Feature | Details |
| :--- | :--- |
| **Apple OLED Dynamic Island** | Pitch-black `#000000` pill with a hairline `#202227` graphite rim and a detached circular satellite bubble for dual live activities. |
| **Music Live Activity** | Rounded-square album art with ambient Android 12+ `RenderEffect` glow, live tinted waveform, expanding capsule scrubber (`5.dp` → `9.dp` on drag) with `MM:SS` / `-MM:SS` timestamps, persistent Favorite heart, and bouncy transport controls. |
| **Smart Priority Engine** | `Calls (100)` > `Hardware (92)` > `Navigation (88)` > `Playing Music (82)` > `Timers (76)` > `Notifications (68)` > `Downloads (55)` > `Paused Music (45)`. |
| **Interactive Onboarding** | Live morphing mini Dynamic Island preview across Music, Call, Timer, and Navigation with drifting organic background ribbons. |
| **Themes & Controls** | Switch the companion app between **Material You**, **Aurora**, **Sunset**, **Mint**, and **Lavender**; includes haptic ticks, `RenderEffect` glow toggle, and auto-hide in landscape. |

## Install

1. Download **`app-debug.apk`** from the latest [Releases](https://github.com/Apurvajha1/AetherIsland/releases) page.
2. On **Android 13–16**, open **Settings → Apps → AetherIsland → 3-dot menu (⋮) → Allow restricted settings** before enabling Accessibility and Notification Access.
3. Grant Accessibility Overlay, Notification Listener, and Unrestricted Battery in the **Setup** tab.

> [!WARNING]
> **Experimental Software:** Test AetherIsland on your device before relying on it for daily calls or urgent notifications.

## Privacy & Permissions

- **100% Offline:** Declares no `INTERNET` permission—no ads, analytics, or telemetry.
- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`)** is used solely to render the pill above the status bar. It never reads screen content or logs keystrokes.

## Project Structure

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

## Building

Open in Android Studio (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`) or run:

```bash
./gradlew assembleDebug
```

Official releases are published only on `v*` git tags. See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

---

AetherIsland was created 100% with the help of AI. Released under the [MIT License](LICENSE).
