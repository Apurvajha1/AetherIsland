<div align="center">

# AetherIsland

**A zero-ad, open-source Dynamic Island for Android 10–16**  
Built with Kotlin, Jetpack Compose, screen-adaptive 120Hz spring physics, 4 curated themes, and 24×24 pixel-art anime companions.

![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)
![AI Built](https://img.shields.io/badge/Built%20With-100%25%20AI-A855F7?style=for-the-badge&logo=openai&logoColor=white)

</div>

> [!NOTE]
> **AI Attribution:** This entire project—including its Kotlin/Jetpack Compose codebase, screen-adaptive spring physics, 24×24 pixel-art anime mascots, rectangular pixel launcher icon, and documentation—was **created 100% with the help of AI**.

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
- **Status Bar Fit & Notification Shade:** AetherIsland automatically measures your camera cutout to create an invisible status-bar barrier and leaves the top-edge and side status bar areas untouched so you can always pull down your notification panel.

---

## Features

| Category | Capabilities |
| :--- | :--- |
| **Apple-Style Dynamic Island** | Screen-adaptive expand/collapse springs, detached circular satellite bubble when 2 activities run simultaneously, and vertical swipe-up or tap-outside dismissal. |
| **Adaptive Live Music Card** | Compact pill with rounded album art + 5-bar waveform; expanded card adapts to any phone width with `Palette` radial glow, `basicMarquee()`, interactive `MM:SS` scrubber, **Favorite (Heart)** toggle, and `-10s` / `Prev` / `Play-Pause` / `Next` / `+10s` controls. |
| **4 Curated Themes** | Switch live between **Sunlit** (warm cream & terracotta), **Sakura** (blossom rose), **Matcha** (sage & gold), and **Obsidian** (dark mode). |
| **24×24 Pixel-Art Anime Mascots** | Choose between **Hinata**, **Sakura**, and **Sora**—rendered subtly in the app background and featured in the 4-step onboarding & rectangular pixel launcher icon. |
| **Live Activities** | Active calls (mute/speaker/hangup), notifications with inline `RemoteInput` quick-reply, turn-by-turn navigation, `tnum` timers/chronometers, progress rings, and hardware popups. |

---

## Recent Bug Fixes & Improvements

- **Fixed Notification Panel Pull-Down:** Narrowed the collapsed overlay window to the safe cutout corridor and offset `y` below the top swipe strip so SystemUI notification shade gestures work everywhere.
- **Fixed Right-Edge Jump & Auto-Cutout Blink:** Disabled `windowAnimations`, added `Box(Modifier.fillMaxWidth())` top-center anchoring, and measured `DisplayCutout` once per attach.
- **Fixed Music Controls & Added Favorite Button:** Eliminated expanded gesture conflicts blocking button/slider touches, added `AudioManager` media-key fallback, and added a spring-animated heart button (`setRating` / custom action + local state).
- **Screen-Adaptive Sizing:** Expanded width/height and media card layout now scale dynamically via `LocalConfiguration` and `BoxWithConstraints`.

---

## Modular Architecture

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences (config, theme, mascot, onboarding)
├── domain/
│   ├── model/               # IslandState, IslandConfig, AppThemeId, AnimeMascotId, LiveActivity
│   └── repository/          # Thread-safe StateFlow repository & priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # 24x24 pixel-art anime mascots (AetherMascot)
    ├── overlay/             # Modular Dynamic Island UI & windowing
    │   ├── OverlayWindowManager.kt
    │   ├── SpringPhysics.kt
    │   ├── WaveformVisualizer.kt
    │   ├── DynamicIslandRoot.kt
    │   ├── CompactIslandContent.kt
    │   ├── ExpandedMediaCard.kt
    │   └── ExpandedActivityCards.kt
    ├── screens/             # OnboardingScreen, PermissionsOnboarding, CalibrationScreen, AppFilterScreen
    ├── theme/               # 4-theme Material 3 ColorSchemes
    └── MainActivity.kt      # Responsive Material 3 dashboard with background mascot
```

---

## Building & Contributing

- **Automated CI Releases:** Every push to `main` compiles `app-debug.apk` via GitHub Actions (`.github/workflows/release.yml`) and publishes it to GitHub Releases.
- **Local Build:** Open in Android Studio (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`) and run `./gradlew assembleDebug`.
- **Contributing:** See [CONTRIBUTING.md](CONTRIBUTING.md) for module guidelines and pull request checklists.

## License

Released under the [MIT License](LICENSE).
