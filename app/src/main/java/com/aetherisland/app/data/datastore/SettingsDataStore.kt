package com.aetherisland.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aetherisland.app.domain.model.AppThemeId
import com.aetherisland.app.domain.model.IslandConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_island_prefs")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ENABLED = booleanPreferencesKey("island_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val APP_THEME = stringPreferencesKey("app_theme")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val BLUR_EFFECTS_ENABLED = booleanPreferencesKey("blur_effects_enabled")
        val AUTO_HIDE_LANDSCAPE = booleanPreferencesKey("auto_hide_landscape")
        val OFFSET_X = intPreferencesKey("offset_x")
        val OFFSET_Y = intPreferencesKey("offset_y")
        val COMPACT_WIDTH_DP = floatPreferencesKey("compact_width_dp")
        val COMPACT_HEIGHT_DP = floatPreferencesKey("compact_height_dp")
        val CUTOUT_GAP_DP = floatPreferencesKey("cutout_gap_dp")
        val CORNER_RADIUS_DP = floatPreferencesKey("corner_radius_dp")
        val AUTO_CENTER_CUTOUT = booleanPreferencesKey("auto_center_cutout")
        val ENABLE_MEDIA = booleanPreferencesKey("enable_media")
        val ENABLE_CALLS = booleanPreferencesKey("enable_calls")
        val ENABLE_NAVIGATION = booleanPreferencesKey("enable_navigation")
        val ENABLE_TIMERS = booleanPreferencesKey("enable_timers")
        val ENABLE_PROGRESS = booleanPreferencesKey("enable_progress")
        val ENABLE_HARDWARE_EVENTS = booleanPreferencesKey("enable_hardware_events")
        val ENABLE_NOTIFICATIONS = booleanPreferencesKey("enable_notifications")
        val SPLIT_DUAL_PILL = booleanPreferencesKey("split_dual_pill")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
    }

    private fun parseTheme(raw: String?): AppThemeId =
        AppThemeId.entries.firstOrNull { it.name == raw } ?: AppThemeId.MATERIAL_YOU

    val configFlow: Flow<IslandConfig> = context.aetherDataStore.data.map { prefs ->
        IslandConfig(
            enabled = prefs[Keys.ENABLED] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            appTheme = parseTheme(prefs[Keys.APP_THEME]),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            blurEffectsEnabled = prefs[Keys.BLUR_EFFECTS_ENABLED] ?: true,
            autoHideLandscape = prefs[Keys.AUTO_HIDE_LANDSCAPE] ?: false,
            offsetX = prefs[Keys.OFFSET_X] ?: 0,
            offsetY = prefs[Keys.OFFSET_Y] ?: 6,
            compactWidthDp = prefs[Keys.COMPACT_WIDTH_DP] ?: 136f,
            compactHeightDp = prefs[Keys.COMPACT_HEIGHT_DP] ?: 32f,
            cutoutGapDp = prefs[Keys.CUTOUT_GAP_DP] ?: 32f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 22f,
            autoCenterCutout = prefs[Keys.AUTO_CENTER_CUTOUT] ?: true,
            enableMedia = prefs[Keys.ENABLE_MEDIA] ?: true,
            enableCalls = prefs[Keys.ENABLE_CALLS] ?: true,
            enableNavigation = prefs[Keys.ENABLE_NAVIGATION] ?: true,
            enableTimers = prefs[Keys.ENABLE_TIMERS] ?: true,
            enableProgress = prefs[Keys.ENABLE_PROGRESS] ?: true,
            enableHardwareEvents = prefs[Keys.ENABLE_HARDWARE_EVENTS] ?: true,
            enableNotifications = prefs[Keys.ENABLE_NOTIFICATIONS] ?: true,
            splitDualPill = prefs[Keys.SPLIT_DUAL_PILL] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: emptySet()
        )
    }

    suspend fun updateConfig(transform: (IslandConfig) -> IslandConfig) {
        context.aetherDataStore.edit { prefs ->
            val current = IslandConfig(
                enabled = prefs[Keys.ENABLED] ?: true,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                appTheme = parseTheme(prefs[Keys.APP_THEME]),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                blurEffectsEnabled = prefs[Keys.BLUR_EFFECTS_ENABLED] ?: true,
                autoHideLandscape = prefs[Keys.AUTO_HIDE_LANDSCAPE] ?: false,
                offsetX = prefs[Keys.OFFSET_X] ?: 0,
                offsetY = prefs[Keys.OFFSET_Y] ?: 6,
                compactWidthDp = prefs[Keys.COMPACT_WIDTH_DP] ?: 136f,
                compactHeightDp = prefs[Keys.COMPACT_HEIGHT_DP] ?: 32f,
                cutoutGapDp = prefs[Keys.CUTOUT_GAP_DP] ?: 32f,
                cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 22f,
                autoCenterCutout = prefs[Keys.AUTO_CENTER_CUTOUT] ?: true,
                enableMedia = prefs[Keys.ENABLE_MEDIA] ?: true,
                enableCalls = prefs[Keys.ENABLE_CALLS] ?: true,
                enableNavigation = prefs[Keys.ENABLE_NAVIGATION] ?: true,
                enableTimers = prefs[Keys.ENABLE_TIMERS] ?: true,
                enableProgress = prefs[Keys.ENABLE_PROGRESS] ?: true,
                enableHardwareEvents = prefs[Keys.ENABLE_HARDWARE_EVENTS] ?: true,
                enableNotifications = prefs[Keys.ENABLE_NOTIFICATIONS] ?: true,
                splitDualPill = prefs[Keys.SPLIT_DUAL_PILL] ?: true,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
                blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: emptySet()
            )
            val next = transform(current)
            prefs[Keys.ENABLED] = next.enabled
            prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            prefs[Keys.APP_THEME] = next.appTheme.name
            prefs[Keys.HAPTICS_ENABLED] = next.hapticsEnabled
            prefs[Keys.BLUR_EFFECTS_ENABLED] = next.blurEffectsEnabled
            prefs[Keys.AUTO_HIDE_LANDSCAPE] = next.autoHideLandscape
            prefs[Keys.OFFSET_X] = next.offsetX
            prefs[Keys.OFFSET_Y] = next.offsetY
            prefs[Keys.COMPACT_WIDTH_DP] = next.compactWidthDp
            prefs[Keys.COMPACT_HEIGHT_DP] = next.compactHeightDp
            prefs[Keys.CUTOUT_GAP_DP] = next.cutoutGapDp
            prefs[Keys.CORNER_RADIUS_DP] = next.cornerRadiusDp
            prefs[Keys.AUTO_CENTER_CUTOUT] = next.autoCenterCutout
            prefs[Keys.ENABLE_MEDIA] = next.enableMedia
            prefs[Keys.ENABLE_CALLS] = next.enableCalls
            prefs[Keys.ENABLE_NAVIGATION] = next.enableNavigation
            prefs[Keys.ENABLE_TIMERS] = next.enableTimers
            prefs[Keys.ENABLE_PROGRESS] = next.enableProgress
            prefs[Keys.ENABLE_HARDWARE_EVENTS] = next.enableHardwareEvents
            prefs[Keys.ENABLE_NOTIFICATIONS] = next.enableNotifications
            prefs[Keys.SPLIT_DUAL_PILL] = next.splitDualPill
            prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
            prefs[Keys.BLOCKED_PACKAGES] = next.blockedPackages
        }
    }

    suspend fun togglePackageBlocked(packageName: String) {
        updateConfig { current ->
            val updated = if (packageName in current.blockedPackages) {
                current.blockedPackages - packageName
            } else {
                current.blockedPackages + packageName
            }
            current.copy(blockedPackages = updated)
        }
    }

    suspend fun resetCalibration() {
        updateConfig { current ->
            current.copy(
                offsetX = 0,
                offsetY = 6,
                compactWidthDp = 136f,
                compactHeightDp = 32f,
                cutoutGapDp = 32f,
                cornerRadiusDp = 22f,
                autoCenterCutout = true
            )
        }
    }
}
