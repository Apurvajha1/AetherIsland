package com.aetherisland.app.domain.model

import android.app.PendingIntent
import android.app.RemoteInput
import android.graphics.Bitmap
import android.media.session.MediaSession
import android.os.SystemClock
import androidx.compose.runtime.Immutable

enum class AppThemeId(val displayName: String) {
    MATERIAL_YOU("Material You"),
    PRISM_AURORA("Aurora"),
    SUNSET_CORAL("Sunset"),
    OCEAN_MINT("Mint"),
    LAVENDER_POP("Lavender")
}

enum class IslandMode {
    HIDDEN,
    COMPACT_PILL,
    SPLIT_DUAL_PILL,
    EXPANDED_CARD
}

enum class NavigationDirection {
    STRAIGHT,
    LEFT,
    RIGHT,
    SLIGHT_LEFT,
    SLIGHT_RIGHT,
    U_TURN,
    ROUNDABOUT,
    DESTINATION
}

enum class SystemEventType {
    CHARGING_CONNECTED,
    CHARGING_DISCONNECTED,
    BLUETOOTH_CONNECTED,
    BLUETOOTH_DISCONNECTED,
    RINGER_SILENT,
    RINGER_VIBRATE,
    RINGER_NORMAL,
    SCREEN_RECORDING,
    HOTSPOT_ACTIVE
}

@Immutable
data class DirectReplyAction(
    val actionTitle: String,
    val pendingIntent: PendingIntent,
    val remoteInput: RemoteInput
)

sealed interface LiveActivity {
    val id: String
    val packageName: String
    val priority: Int
    val timestampMs: Long

    // Priority 100: Calls ALWAYS take precedence over everything
    data class ActiveCall(
        override val id: String,
        override val packageName: String,
        override val priority: Int = 100,
        override val timestampMs: Long = System.currentTimeMillis(),
        val callerName: String,
        val callerNumber: String = "",
        val statusText: String = "Ongoing call",
        val isIncoming: Boolean = false,
        val isMuted: Boolean = false,
        val isSpeaker: Boolean = false,
        val startTimeElapsedMs: Long? = null,
        val avatar: Bitmap? = null,
        val acceptIntent: PendingIntent? = null,
        val declineIntent: PendingIntent? = null,
        val hangupIntent: PendingIntent? = null,
        val muteIntent: PendingIntent? = null,
        val speakerIntent: PendingIntent? = null,
        val contentIntent: PendingIntent? = null
    ) : LiveActivity

    // Priority 92: Brief hardware popups (charging, Bluetooth, ringer)
    data class HardwarePopup(
        override val id: String,
        override val packageName: String = "android",
        override val priority: Int = 92,
        override val timestampMs: Long = System.currentTimeMillis(),
        val eventType: SystemEventType,
        val title: String,
        val subtitle: String = "",
        val batteryPercent: Int? = null,
        val wattageWatts: Float? = null,
        val accentColor: Int = 0xFF38BDF8.toInt(),
        val expiresAtMs: Long = System.currentTimeMillis() + 3400L
    ) : LiveActivity

    // Priority 88: Live turn-by-turn navigation
    data class Navigation(
        override val id: String,
        override val packageName: String,
        override val priority: Int = 88,
        override val timestampMs: Long = System.currentTimeMillis(),
        val instruction: String,
        val distanceText: String,
        val etaText: String,
        val direction: NavigationDirection = NavigationDirection.STRAIGHT,
        val appName: String = "Maps",
        val contentIntent: PendingIntent? = null
    ) : LiveActivity

    // Dynamic priority: 82 when actively playing (beats alerts/timers/downloads, never calls);
    // drops to 45 when paused so notifications & timers naturally rise above paused music.
    data class MediaPlayback(
        override val id: String = "media_session_active",
        override val packageName: String,
        override val priority: Int = 82,
        override val timestampMs: Long = System.currentTimeMillis(),
        val title: String,
        val artist: String,
        val album: String = "",
        val lyricLine: String = "",
        val albumArt: Bitmap? = null,
        val dominantColor: Int = 0xFF6366F1.toInt(),
        val accentColor: Int = 0xFFEC4899.toInt(),
        val surfaceTintColor: Int = 0xFF1D1B38.toInt(),
        val isPlaying: Boolean = false,
        val isFavorite: Boolean = false,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val playbackSpeed: Float = 1.0f,
        val lastPositionUpdateElapsedMs: Long = SystemClock.elapsedRealtime(),
        val sessionToken: MediaSession.Token? = null,
        val contentIntent: PendingIntent? = null
    ) : LiveActivity

    // Priority 76: Timers & countdowns
    data class TimerChronometer(
        override val id: String,
        override val packageName: String,
        override val priority: Int = 76,
        override val timestampMs: Long = System.currentTimeMillis(),
        val title: String,
        val subtitle: String = "",
        val baseElapsedRealtimeMs: Long,
        val isCountDown: Boolean = true,
        val isPaused: Boolean = false,
        val contentIntent: PendingIntent? = null
    ) : LiveActivity

    // Priority 68: Incoming messages & general notifications
    data class NotificationAlert(
        override val id: String,
        override val packageName: String,
        override val priority: Int = 68,
        override val timestampMs: Long = System.currentTimeMillis(),
        val appName: String,
        val title: String,
        val text: String,
        val appIcon: Bitmap? = null,
        val isMessaging: Boolean = false,
        val directReply: DirectReplyAction? = null,
        val markReadIntent: PendingIntent? = null,
        val contentIntent: PendingIntent? = null,
        val accentColor: Int = 0xFF38BDF8.toInt()
    ) : LiveActivity

    // Priority 55: Background downloads & progress tasks
    data class ProgressTask(
        override val id: String,
        override val packageName: String,
        override val priority: Int = 55,
        override val timestampMs: Long = System.currentTimeMillis(),
        val title: String,
        val subtitle: String = "",
        val progress: Int = 0,
        val maxProgress: Int = 100,
        val isIndeterminate: Boolean = false,
        val appIcon: Bitmap? = null,
        val contentIntent: PendingIntent? = null
    ) : LiveActivity
}

@Immutable
data class IslandConfig(
    val enabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val appTheme: AppThemeId = AppThemeId.MATERIAL_YOU,
    val hapticsEnabled: Boolean = true,
    val blurEffectsEnabled: Boolean = true,
    val autoHideLandscape: Boolean = false,
    val offsetX: Int = 0,
    val offsetY: Int = 10,
    val compactWidthDp: Float = 136f,
    val compactHeightDp: Float = 36f,
    val cutoutGapDp: Float = 32f,
    val cornerRadiusDp: Float = 22f,
    val autoCenterCutout: Boolean = true,
    val enableMedia: Boolean = true,
    val enableCalls: Boolean = true,
    val enableNavigation: Boolean = true,
    val enableTimers: Boolean = true,
    val enableProgress: Boolean = true,
    val enableHardwareEvents: Boolean = true,
    val enableNotifications: Boolean = true,
    val splitDualPill: Boolean = true,
    val animationsEnabled: Boolean = true,
    val blockedPackages: Set<String> = emptySet()
)

@Immutable
data class IslandState(
    val mode: IslandMode = IslandMode.HIDDEN,
    val primaryActivity: LiveActivity? = null,
    val secondaryActivity: LiveActivity? = null,
    val allActivities: List<LiveActivity> = emptyList(),
    val config: IslandConfig = IslandConfig(),
    val animationsFrozen: Boolean = false,
    val isInlineReplyFocused: Boolean = false,
    val cutoutCenterXOffsetPx: Int = 0,
    val cutoutTopPx: Int = 0,
    val safeCompactMaxWidthDp: Float = 152f
)
