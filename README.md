<div align="center">

# AetherIsland

**An OLED-black, Apple-inspired Dynamic Island for Android 10–16**  
Pitch-black `#000000` island · Fluid spring physics · Music Live Activity · Zero ads

![Version](https://img.shields.io/badge/Release-v2.0.0-000000?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-10%E2%80%9316%20(API%2029--36)-30D158?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-FF9F0A?style=for-the-badge)

</div>

AetherIsland turns the camera cutout area on Android 10–16 into a pitch-black, Apple-inspired Dynamic Island for live music, calls, messages with quick reply, turn-by-turn navigation, timers, downloads, and hardware events—with **zero** network access and zero ads.

## Release Roadmap

```mermaid
flowchart TD
    V100["v1.0.0 · Foundation\nInitial Dynamic Island"]
    V120["v1.2.x · Priority & Stability\nDynamic Priority · Memory Leak Fixes"]
    V200["v2.0.0 (Current) · Apple OLED Redesign\nPitch-Black #000000 Pill · Music Live Activity\nAnti-Flicker Windowing · Interactive Onboarding"]
    V210["v2.1.0 · Audio & Lyrics\nSynced LRC Lyrics · Output Switcher"]

    V100 --> V120 --> V200 --> V210
```

See **[CHANGELOG.md](CHANGELOG.md)** for full release notes.

## Priority Order

`Calls (100)` > `Hardware (92)` > `Navigation (88)` > `Playing Music (82)` > `Timers (76)` > `Notifications (68)` > `Downloads (55)` > `Paused Music (45)`

Calls always stay on top; actively playing music rises above notifications, timers, and downloads, while paused music automatically drops to `45` so incoming alerts surface naturally.

## Warnings & Permissions

> [!WARNING]
> **Experimental Software:** Test AetherIsland thoroughly on your device before relying on it for daily calls or urgent notifications.

> [!IMPORTANT]
> **Android 13–16 Restricted Settings:** For sideloaded APKs, open **System Settings → Apps → AetherIsland → 3-dot menu (⋮) → Allow restricted settings** before enabling Accessibility and Notification Access.

- **Accessibility Service (`TYPE_ACCESSIBILITY_OVERLAY`)** is used solely to render the pill above the status bar. It never reads screen content or logs keystrokes.
- **100% Offline:** Declares no `INTERNET` permission.

## Building & Releases

- Official releases publish **only** on `v*` git tags or manual `workflow_dispatch`.
- Local build: `./gradlew assembleDebug` (AGP `8.7.2`, Kotlin `2.0.21`, Gradle `8.9`, `compileSdk = 35`).
- See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

---

AetherIsland was created 100% with the help of AI. Released under the [MIT License](LICENSE).
