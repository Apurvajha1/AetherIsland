<div align="center">

# AetherIsland

**A zero-ad, open-source, Material You Dynamic Island for Android 10–16**  
Built with Kotlin, Jetpack Compose, hardware-layered 120Hz spring physics, and a retro pixel-art mascot.

![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)
![AI Built](https://img.shields.io/badge/Built%20With-100%25%20AI-A855F7?style=for-the-badge&logo=openai&logoColor=white)

</div>

> [!NOTE]
> **AI Attribution:** This entire project—including its Kotlin/Jetpack Compose codebase, hardware-layered spring physics, 16×16 retro pixel-art mascot, rectangular pixel launcher icon, and documentation—was **created 100% with the help of AI**.

---

## Important Warnings

> [!WARNING]
> **Experimental Open-Source Software:** AetherIsland is an experimental project. Test it thoroughly on your device before relying on it for daily notifications or calls.

> [!IMPORTANT]
> **Android 13–16 Restricted Settings:** When sideloading `app-debug.apk` outside the Play Store, Android blocks Accessibility and Notification Listener toggles by default. To unlock them:
> 1. Open **System Settings → Apps → AetherIsland**
> 2. Tap the **3-dot menu (`⋮`)** in the top-right corner
> 3. Select **Allow restricted settings**

- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`):** Used **only** to draw the Dynamic Island pill above the status bar and system UI. AetherIsland never reads screen content, logs keystrokes, or automates taps.
- **100% Offline & Private:** Declares **zero `INTERNET` permission** in `AndroidManifest.xml`. No ads, no analytics, and no data ever leaves your device.
- **Status Bar Fit:** Every phone has a different punch-hole size and status bar icon layout. Use the **Calibration** tab to fine-tune `Compact Width` (default `128dp`), `Compact Height` (`30dp`), and `Cutout Gap` (`32dp`) so the pill sits cleanly between your clock and battery percentage.

---

## Features

| Category | Capabilities |
| :--- | :--- |
| **120Hz Spring Physics** | Pre-allocated hardware-layered `ComposeView` bounds (`LAYER_TYPE_HARDWARE`) eliminate SurfaceFlinger window-resize stutter during expand/collapse. |
| **Live Music Island** | Compact pill with rounded album art + 5-bar waveform visualizer; expanded card with `Palette` radial glow, breathing art, `basicMarquee()`, interactive `MM:SS` scrubber, and `-10s` / `Prev` / `Play-Pause` / `Next` / `+10s` controls. |
| **Live Activities** | Active calls (mute/speaker/hangup), notifications with inline `RemoteInput` quick-reply, turn-by-turn navigation, `tnum` timers/chronometers, progress rings, and hardware popups (charging, Bluetooth, ringer, hotspot, screen recording). |
| **Retro Pixel Mascot** | Guided 4-step onboarding featuring **Aether**, a 16×16 pixel-art retro companion, walking you through warnings, permissions, and a live music preview. |
| **Material You & Privacy** | Dynamic color theming on Android 12+, per-app notification filtering with `Dispatchers.IO` icon loading, and zero network access. |

---

## Modular Architecture

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences persistence
├── domain/
│   ├── model/               # Immutable IslandState, IslandConfig & LiveActivity models
│   └── repository/          # Thread-safe StateFlow repository & priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # 16×16 retro pixel-art AetherMascot
    ├── overlay/             # Modular Dynamic Island UI & windowing
    │   ├── OverlayWindowManager.kt
    │   ├── SpringPhysics.kt
    │   ├── WaveformVisualizer.kt
    │   ├── DynamicIslandRoot.kt
    │   ├── CompactIslandContent.kt
    │   ├── ExpandedMediaCard.kt
    │   └── ExpandedActivityCards.kt
    ├── screens/             # OnboardingScreen, PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/               # Material You dynamicDarkColorScheme + fallback palette
    └── MainActivity.kt      # Single-activity Material 3 dashboard
```

---

## Building & Contributing

- **Automated CI Releases:** Every push to `main` compiles `app-debug.apk` via GitHub Actions (`.github/workflows/release.yml`) and publishes it to GitHub Releases.
- **Local Build:** Open in Android Studio (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`) and run:
  ```bash
  ./gradlew assembleDebug
  ```
- **Contributing:** Check out [CONTRIBUTING.md](CONTRIBUTING.md) for module guidelines and pull request checklists.

## License

Released under the [MIT License](LICENSE).
