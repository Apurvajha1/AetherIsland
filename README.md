<div align="center">

# AetherIsland

**Zero-ad, open-source Dynamic Island for Android (API 29–36 / Android 10–16)**  
Built with **Kotlin 2.0**, **Jetpack Compose**, **Material You**, and **120Hz Spring Physics**.

[![Android CI & Release](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white)](.github/workflows/release.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.10.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![API](https://img.shields.io/badge/API-29%E2%80%9336%20(Android%2010%E2%80%9316)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

</div>

---

## Features

- **120Hz Spring Physics & Material You Companion UI**  
  Dynamic Color (`dynamicDarkColorScheme`) on Android 12+, tonal elevation cards, and silky spring-driven pill morphing (`Hidden` -> `Compact Pill` -> `Split Dual-Pill` -> `Expanded Card`).
- **Live Media Player & Album-Art Tinting**  
  Syncs with `MediaSessionManager`, extracts vibrant & dark-muted colors via Android `Palette`, renders a 5-bar organic waveform visualizer, and supports real-time interpolated seek scrubbing (`MM:SS / MM:SS`), play/pause, skip, and tap-to-open-app.
- **Split Dual-Pill Mode**  
  Displays a detached secondary circular bubble `6dp` apart when two live activities run simultaneously (e.g., music + timer or navigation).
- **Calls, Navigation, Timers & Progress Rings**  
  - Incoming & ongoing call controls (Accept, Decline, Mute, Speaker, Hang up) with live `MM:SS` chronometer.  
  - Google Maps & Waze turn-by-turn directional arrows, distance, and ETA.  
  - Live countdown/countup timers and circular download/delivery progress rings.
- **Hardware Event Popups**  
  Charging wattage (`W`) & battery percentage, Bluetooth earbud connection banners, ringer mode (Silent/Vibrate/Ring) with spring shake, and active Screen Recording / Personal Hotspot indicators.
- **Inline Direct Reply (`RemoteInput`)**  
  Dynamically toggles `FLAG_NOT_FOCUSABLE` only while typing inside an expanded notification reply field, then immediately restores system back-navigation and keyboard behavior.
- **Cutout Auto-Centering & 1px Calibration**  
  Reads `WindowInsets.displayCutout` (`boundingRects`) automatically and provides a +/- 1px live calibration screen with an invisible `10dp` bottom touch-padding hit-box so the status bar never steals taps.
- **Battery & Ghost-Pill Safe**  
  Syncs against `getActiveNotifications()` to prevent stuck pills and freezes decorative waveform animations when `ACTION_SCREEN_OFF` or Power Saver mode is active.

---

## Architecture

```
com.aetherisland.app
├── data/datastore/        # Jetpack DataStore preferences (calibration, toggles, app filter)
├── domain/
│   ├── model/             # IslandMode, IslandConfig, IslandState, LiveActivity hierarchy
│   └── repository/        # Thread-safe StateFlow state holder & ghost-pill sync
├── receiver/              # SystemEventReceiver (Boot, Charger, Bluetooth, Ringer, Power Saver)
├── service/
│   ├── IslandAccessibilityService.kt
│   ├── IslandNotificationListener.kt
│   ├── MediaSessionTracker.kt
│   └── ServiceLifecycleOwner.kt
└── ui/
    ├── overlay/           # OverlayWindowManager, SpringPhysics, WaveformVisualizer, IslandComposables
    ├── screens/           # PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/             # Material You Dynamic Color & Shapes
    └── MainActivity.kt
```

---

## Setup & Android 14–16 Sideloaded APK Note

1. Install `app-debug.apk` (or `app-release-unsigned.apk` signed with your key) from **GitHub Releases**.
2. Open **AetherIsland -> Setup**:
   - **Android 14 / 15 / 16 Restricted Settings:** If Accessibility or Notification Access is greyed out after sideloading, tap **Open App Info (Restricted Settings)** -> tap the top-right **3-dot menu** -> **Allow restricted settings**.
   - Enable **Accessibility Overlay Service**.
   - Enable **Notification & Media Listener**.
   - Grant **Unrestricted Battery Usage** to prevent OEM task killers (MIUI, HyperOS, OneUI, ColorOS) from stopping background sync.

---

## Building from Source

```bash
git clone https://github.com/<your-username>/AetherIsland.git
cd AetherIsland
gradle assembleDebug assembleRelease
```

---

## Contributing

Contributions, bug reports, and feature requests are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

Released under the [MIT License](LICENSE).
