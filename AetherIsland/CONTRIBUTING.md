# Contributing to AetherIsland

Thank you for helping improve **AetherIsland**!

## Development Setup
- Android Studio Ladybug+ (or Gradle 8.9 + JDK 17)
- `compileSdk = 35`, `minSdk = 29`, `targetSdk = 35`
- Kotlin 2.0.21 + Jetpack Compose BOM `2024.10.01`

## Guidelines
1. Keep zero ads, zero analytics, and zero unnecessary permissions.
2. Ensure all overlay animations respect `IslandState.animationsFrozen` (`ACTION_SCREEN_OFF` and `PowerManager.isPowerSaveMode`).
3. Never leave `FLAG_NOT_FOCUSABLE` cleared when the inline reply field is unfocused or collapsed.
4. Run `gradle assembleDebug` before submitting a pull request.
