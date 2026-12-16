# AetherIsland

<p align="center">
  <strong>A zero-ad, open-source, Material You Dynamic Island for Android 10–16 (API 29–36)</strong><br/>
  Built with Kotlin, Jetpack Compose, hardware-layered 120Hz spring physics, and a custom retro pixel-art mascot.
</p>

> **AI Attribution:** This entire project—including its Kotlin/Jetpack Compose architecture, spring physics, retro pixel-art mascot, launcher icon, and documentation—was **created 100% with the help of AI**.

---

## Important Warnings (Read Before Installing)

1. **Experimental Software:** AetherIsland is an open-source, experimental project. Test it thoroughly on your device before relying on it daily.
2. **Accessibility Service Usage:** AetherIsland uses Android's `AccessibilityService` (`TYPE_ACCESSIBILITY_OVERLAY`) **solely** to render the Dynamic Island pill above the status bar and system UI. It does **not** read screen text, log keystrokes, or automate taps.
3. **Android 13–16 Restricted Settings:** If you sideload `app-debug.apk` outside the Play Store, Android blocks Accessibility & Notification Listener toggles by default. To enable them:
   - Open **System Settings -> Apps -> AetherIsland**
   - Tap the **3-dot menu (⋮)** in the top-right corner
   - Select **Allow restricted settings**
4. **100% Offline & Private:** The app declares **no `INTERNET` permission** in `AndroidManifest.xml`. Zero telemetry, zero ads, and zero data ever leaves your phone.
5. **Status Bar Overlap:** Every phone has a different camera cutout and status-bar icon density. Use the **Calibration** tab to tune `Compact Width` (default `128dp`), `Compact Height` (`30dp`), and `Cutout Gap` (`32dp`) so the pill sits cleanly between your clock and battery percentage.

---

## Key Features

- **120Hz Hardware-Layered Spring Physics:** Pre-allocated `ComposeView` hardware layers eliminate SurfaceFlinger window-resize stutter during expand/collapse transitions.
- **Rich Live Music Island:**
  - Compact pill with rounded album art + real-time 5-bar waveform visualizer (`WaveformVisualizer`) sized safely for center punch-hole cutouts.
  - Expanded music card with ambient `Palette` radial album-art glow, breathing art animation, `basicMarquee()` track metadata, interactive `MM:SS` scrubber, and `-10s` / `Prev` / `Play-Pause` / `Next` / `+10s` controls.
- **Live Activities:**
  - **Active Calls:** Caller info, live waveform, mute/speaker/hangup actions.
  - **Notifications & Quick Reply:** App icon, inline `RemoteInput` quick-reply field, mark-as-read, and open-app actions.
  - **Turn-by-Turn Navigation:** Direction arrows, distance, and ETA.
  - **Timers & Progress:** Live `tnum` countdowns (with frozen `"Paused"` state) and download/task progress rings.
  - **Hardware Events:** Charging, Bluetooth, ringer mode, screen recording, and hotspot popups.
- **Retro Pixel-Art Mascot & Guided Onboarding:** 4-step onboarding featuring **Aether**, a crisp 16×16 pixel-art retro companion, walking you through warnings, permissions, and a live music preview.
- **Material You & App Filter:** Dynamic color theming on Android 12+, per-app notification filtering with background icon loading, and live cutout calibration.

---

## Modular Project Structure

```text
app/src/main/java/com/aetherisland/app/
├── data/datastore/          # DataStore Preferences persistence
├── domain/
│   ├── model/               # Immutable IslandState, IslandConfig & LiveActivity models
│   └── repository/          # Thread-safe StateFlow repository & priority arbitration
├── receiver/                # Battery, Bluetooth, Ringer & SystemEventReceiver
├── service/                 # AccessibilityService, NotificationListener & MediaSessionTracker
└── ui/
    ├── components/          # Retro pixel-art AetherMascot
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

- **GitHub Actions CI:** Every push to `main` automatically compiles `app-debug.apk` and attaches it to the latest GitHub Release via `.github/workflows/release.yml`.
- **Local / Android Studio:** Open in Android Studio (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`) and run `./gradlew assembleDebug`.
- See [CONTRIBUTING.md](CONTRIBUTING.md) for module guidelines and pull request instructions.

## License

Licensed under the [MIT License](LICENSE).
