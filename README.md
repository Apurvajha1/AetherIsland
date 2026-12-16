<div align="center">

# AetherIsland

**Zero-ad, open-source Dynamic Island for Android (API 29–36 / Android 10–16)**  
Built with **Kotlin 2.0**, **Jetpack Compose**, **Material You**, and **120Hz Spring Physics**.

> **100% AI-Built Project:** This entire application, architecture, CI/CD pipeline, and documentation were created **100% with the help of AI**.

[![Android CI & Release](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white)](.github/workflows/release.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.10.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![API](https://img.shields.io/badge/API-29%E2%80%9336%20(Android%2010%E2%80%9316)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

</div>

---

## Important Warnings (Read Before Installing)

> [!WARNING]
> **Experimental Software — Use at Your Own Risk**  
> AetherIsland is an experimental, AI-authored open-source project. Overlay behavior, cutout alignment, and OEM notification templates vary across manufacturers (Samsung OneUI, Xiaomi HyperOS/MIUI, OnePlus/OPPO ColorOS, Pixel, etc.).

> [!CAUTION]
> **Android 14 / 15 / 16 Sideloaded APK "Restricted Settings" Block**  
> When installing `app-debug.apk` outside the Play Store, Android automatically greys out **Accessibility** and **Notification Access**.  
> **Fix:** Open **Settings -> Apps -> AetherIsland** (or tap **Open App Info** inside the app's Setup tab) -> tap the **top-right 3-dot menu (`⋮`)** -> tap **Allow restricted settings**.

> [!NOTE]
> **Accessibility Service & Privacy**  
> AetherIsland requests `BIND_ACCESSIBILITY_SERVICE` **only** to render the `TYPE_ACCESSIBILITY_OVERLAY` window above the status bar. It requests **no `INTERNET` permission**, contains **zero ads or analytics**, and never logs or transmits screen content.

> [!IMPORTANT]
> **OEM Battery Killers**  
> Devices running MIUI/HyperOS, ColorOS/OxygenOS, FuntouchOS, or OneUI aggressively kill background `NotificationListenerService` processes. Grant **Unrestricted Battery Usage** in the Setup tab and lock the app in Recents if needed.

---

## Features

- **Winged Camera-Cutout Layout**  
  Splits the compact pill into a **Left Wing + Center Cutout Gap + Right Wing** so your physical punch-hole camera never covers song titles, caller names, or timers.
- **Material You Companion App**  
  Uses `dynamicDarkColorScheme` on Android 12+, expressive 22–28dp tonal cards, live `Preview Pill` / `Preview Music` buttons, and 120Hz zero-lag calibration sliders.
- **Live Media Player & Album-Art Tinting**  
  Syncs with `MediaSessionManager`, extracts vibrant & dark-muted colors via Android `Palette`, renders a dual-gradient 5-bar waveform, and supports real-time interpolated scrubbing (`MM:SS / MM:SS`), `-10s` / `+10s` seek, skip, play/pause, and tap-to-open-app.
- **Split Dual-Pill Mode**  
  Shows a detached secondary circular bubble `6dp` apart when two live activities run simultaneously.
- **Calls, Navigation, Timers, Progress Rings & Hardware Popups**  
  Incoming/ongoing call controls, Google Maps/Waze turn-by-turn arrows & ETA, live `MM:SS` chronometers, download/delivery progress rings, charger wattage/battery %, Bluetooth earbuds, ringer mode shake, and inline `RemoteInput` direct reply.

---

## Setup

1. Download `app-debug.apk` from **GitHub Releases** and install it.
2. Open **AetherIsland -> Setup**.
3. Follow the **Restricted Settings** warning if on Android 13–16.
4. Enable **Accessibility Overlay Service**, **Notification & Media Listener**, and **Unrestricted Battery Usage**.
5. Open **Calibrate** -> tap **Music** or **Pill** -> adjust **Camera Cutout Gap** and **X/Y offsets** to match your punch-hole camera.

---

## Building from Source

```bash
git clone https://github.com/<your-username>/AetherIsland.git
cd AetherIsland
gradle assembleDebug assembleRelease
```

---

## Contributing & License

- Contributions are welcome—see [CONTRIBUTING.md](CONTRIBUTING.md).
- Released under the [MIT License](LICENSE).
