<div align="center">

# AetherIsland

**A colorful, zero-ad, open-source Dynamic Island for Android 10–16**  
Material You Expressive aesthetics · Starburst media card · Priority-aware live activities · Smooth 120Hz spring physics

![Version](https://img.shields.io/badge/Release-v1.2.1-6366F1?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)

</div>

AetherIsland turns the camera cutout area on Android 10–16 into a colorful, tonal **Material You** pill for live music, calls, messages with quick reply, turn-by-turn navigation, timers, downloads, and hardware events—with **zero** network access and zero ads.

## Release Roadmap

```mermaid
flowchart TD
    V100["v1.0.0 · Foundation\nInitial Dynamic Island"]
    V110["v1.1.0 · Polish & Blur\nHaptic Ticks · RenderEffect Blur"]
    V120["v1.2.1 (Current) · Material You\nAnti-Flicker Gestures · Expressive Music\nDynamic Priority · Memory Leak Fixes"]
    V200["v2.0.0 · Studio\nInteractive Pill Editor · Theme Import/Export"]

    V100 --> V110 --> V120 --> V200
```

For what changed in each release, see **[CHANGELOG.md](CHANGELOG.md)**.

## Priority Order

`Calls (100)` > `Hardware (92)` > `Navigation (88)` > `Music (82)` > `Timers (76)` > `Notifications (68)` > `Downloads (55)`

Calls always stay on top; actively playing music stays above regular notifications, timers, and downloads (never calls). Paused music automatically drops to priority `45` so incoming alerts and timers surface naturally.

## Warnings & Permissions

> [!WARNING]
> **Experimental Software:** Test AetherIsland thoroughly on your device before relying on it for daily calls or urgent notifications.

> [!IMPORTANT]
> **Android 13–16 Restricted Settings:** For sideloaded APKs, Android greys out Accessibility and Notification Listener toggles by default:
> 1. Open **System Settings → Apps → AetherIsland**
> 2. Tap the **3-dot menu (`⋮`)** → **Allow restricted settings**

- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`)** is used solely to render the pill above the status bar. It never reads screen content or logs keystrokes.
- **100% Offline:** Declares no `INTERNET` permission.

## Why Pure Kotlin + Compose?

AetherIsland uses pure **Kotlin + Jetpack Compose** rather than C++/NDK or Rust. For a lightweight status-bar overlay with spring animations and binder callbacks, JNI bridge overhead and multi-ABI native builds add fragility without meaningful speed gains over ART-compiled Kotlin and GPU-backed Compose.

## Architecture

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences persistence
├── domain/
│   ├── model/               # IslandState, IslandConfig & LiveActivity priority models
│   └── repository/          # Thread-safe StateFlow repository & priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # IslandShapes, HapticHelper & ModernHeroShapes
    ├── overlay/             # DynamicIslandRoot, CompactIslandContent, ExpandedMediaCard, ExpandedActivityCards
    ├── screens/             # OnboardingScreen, PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/               # Material You + Aurora, Sunset, Mint & Lavender Pop themes
    └── MainActivity.kt      # Single-activity Material 3 dashboard
```

## Building & Releases

- Official releases are published **only** on `v*` git tags or manual `workflow_dispatch`.
- Local build (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`): `./gradlew assembleDebug`
- See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

---

AetherIsland was created 100% with the help of AI. Released under the [MIT License](LICENSE).
