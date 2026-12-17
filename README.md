<div align="center">

# AetherIsland

**A pitch-black OLED Dynamic Island for Android 10–16.**  
Fluid spring physics, live music controls, interactive dual-activity satellite bubbles, and smart priority arbitration — zero ads, zero tracking, fully open source.

<p>
  <a href="https://github.com/Apurvajha1/AetherIsland/releases/latest"><img src="https://img.shields.io/badge/release-v1.0.1-000000?style=flat-square&logo=github" alt="Release" /></a>
  <a href="#installation"><img src="https://img.shields.io/badge/Android-10--16%20(API%2029--36)-30D158?style=flat-square&logo=android&logoColor=white" alt="Android" /></a>
  <a href="#tech-stack"><img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="https://github.com/Apurvajha1/AetherIsland"><img src="https://img.shields.io/badge/Get%20it%20on-Obtainium-6C5CE7?style=flat-square&logo=android&logoColor=white" alt="Get it on Obtainium" /></a>
  <a href="https://apurvajha1.github.io/AetherIsland/"><img src="https://img.shields.io/badge/Live%20Website-GitHub%20Pages-0A84FF?style=flat-square" alt="Website" /></a>
</p>

<br />

<img src="assets/aether-demo.gif" width="420" alt="AetherIsland Dynamic Island demo" />

</div>

## Overview

AetherIsland transforms your Android camera cutout into a reactive, pure-black (`#000000`) Dynamic Island modeled after iOS 18 Live Activities. Built entirely in Kotlin and Jetpack Compose with a unified single-timeline spring morph, it delivers crisp animations without interrupting apps or cluttering your screen.

## Screenshots

<p align="center">
  <img src="assets/modules.jpg" width="230" alt="Modules Screen" />
  <img src="assets/setup.jpg" width="230" alt="Setup & Permissions Screen" />
  <img src="assets/calibrate.jpg" width="230" alt="Cutout Calibration Screen" />
</p>

## Features

| Feature | Details |
| :--- | :--- |
| **Pure OLED Dynamic Island** | True `#000000` capsule with a hairline `#22242A` rim and subtle activity-tinted edge glow when expanded. |
| **Unified Spring Physics** | Single-timeline spring morph drives width, height, corner radius, and layer fades smoothly with zero teardown flicker. |
| **iOS 18 Music Live Activity** | `64dp` rounded album art with ambient blurred halo, live animated waveform, expanding capsule scrubber (`MM:SS` / `-MM:SS`), heart favorites, and playback controls. |
| **Interactive Satellite Bubble** | Dual active tasks split into a centered primary pill and a floating right-side satellite circle. Tap the satellite to promote and expand it instantly. |
| **Exact Cutout Auto-Centering** | Reads physical screen-space `DisplayCutout` metrics via `currentWindowMetrics` (API 30+) and `display.cutout` (API 29) to align both horizontally and vertically. |
| **Reliable App Redirection** | Opens source apps using `PendingIntent` with Android 14+ background-launch flags and automatic launcher-intent fallback. |
| **Smart Priority Arbitration** | Active Calls (`100`) > Hardware Popups (`92`) > Navigation (`88`) > Playing Music (`82`) > Timers (`76`) > Notifications (`68`) > Downloads (`55`) > Paused Music (`45`). |
| **Interactive Onboarding** | 4-step walkthrough featuring a live morphing Dynamic Island preview pill for Music, Calls, Timers, and Navigation. |
| **Privacy & Calibration** | Local-only processing (no internet permission, no ads, no analytics), per-app blocklist, and live X/Y/width/height calibration sliders. |

## Installation

- **GitHub Releases**: Download the latest signed APK from [Releases](https://github.com/Apurvajha1/AetherIsland/releases/latest).
- **Obtainium (auto-updates)**: Tap **Add App** and paste `https://github.com/Apurvajha1/AetherIsland`.

After installing:
1. Open **AetherIsland** and grant **Accessibility Service** (draws the overlay) and **Notification Access** (reads live media, timers, calls, and alerts).
2. Optional: fine-tune position and pill width under **Calibrate**.

## Permissions & Privacy

- **Accessibility Service**: Required only to display the `TYPE_ACCESSIBILITY_OVERLAY` pill over the status bar cutout. Does not read screen text or perform automated actions.
- **Notification Listener**: Used solely in memory to show active media, calls, timers, navigation, downloads, and alerts. Nothing leaves your device.
- **Zero network tracking**: No analytics SDKs, no crash telemetry, no ads.

## Project Structure

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/        # SettingsDataStore persistence
├── domain/model/          # IslandState, IslandConfig, LiveActivity models
├── domain/repository/     # IslandRepository priority & pinning engine
├── service/               # Accessibility overlay, Notification listener, Media tracker
└── ui/
    ├── components/        # AppLaunchHelper, HapticHelper, shapes
    ├── overlay/           # OverlayWindowManager, DynamicIslandRoot, Compact & Expanded cards
    ├── screens/           # Onboarding, Calibration, App Filter, Permissions
    └── theme/             # Material 3 & OLED dark theme
assets/                    # Demo GIF & app screenshots
docs/index.html            # Animated GitHub Pages landing site
```

## Tech Stack

- **Language**: Kotlin `2.0.21`
- **UI**: Jetpack Compose (`BOM 2024.10.01`), Material 3
- **Build**: Gradle `8.9`, AGP `8.7.2`, `compileSdk = 35`, `minSdk = 29`
- **CI/CD**: GitHub Actions (`.github/workflows/release.yml`)

## Build from Source

```bash
git clone https://github.com/Apurvajha1/AetherIsland.git
cd AetherIsland
./gradlew assembleRelease
```

---

<div align="center">
<sub>Crafted with assistance from AI.</sub>
</div>
