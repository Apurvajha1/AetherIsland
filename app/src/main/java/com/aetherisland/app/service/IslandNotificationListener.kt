package com.aetherisland.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.graphics.drawable.toBitmap
import com.aetherisland.app.data.datastore.SettingsDataStore
import com.aetherisland.app.domain.model.DirectReplyAction
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.NavigationDirection
import com.aetherisland.app.domain.model.SystemEventType
import com.aetherisland.app.domain.repository.IslandRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class IslandNotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var configJob: Job? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        val component = ComponentName(this, IslandNotificationListener::class.java)
        mediaTracker = MediaSessionTracker(applicationContext, component).apply { start() }

        configJob?.cancel()
        configJob = serviceScope.launch {
            SettingsDataStore(applicationContext).configFlow.collect { config ->
                IslandRepository.updateConfig(config)
                mediaTracker?.refresh()
                syncWithActiveNotifications()
            }
        }
        syncWithActiveNotifications()
    }

    override fun onListenerDisconnected() {
        mediaTracker?.stop()
        mediaTracker = null
        configJob?.cancel()
        if (instance === this) {
            instance = null
        }
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        mediaTracker?.stop()
        mediaTracker = null
        serviceScope.cancel()
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        processNotification(sbn)
        syncActiveKeysOnly()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        IslandRepository.removeActivity(sbn.key)
        syncActiveKeysOnly()
    }

    private fun syncWithActiveNotifications() {
        val active = try {
            activeNotifications?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        active.forEach { processNotification(it) }
        val keys = active.mapTo(HashSet()) { it.key }
        IslandRepository.syncActiveNotificationKeys(keys)
    }

    private fun syncActiveKeysOnly() {
        val keys = try {
            activeNotifications?.mapTo(HashSet()) { it.key }.orEmpty()
        } catch (_: Exception) {
            return
        }
        IslandRepository.syncActiveNotificationKeys(keys)
    }

    private fun processNotification(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        if (packageName == applicationContext.packageName) return

        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val config = IslandRepository.state.value.config
        if (!config.enabled || packageName in config.blockedPackages) {
            IslandRepository.removeActivity(sbn.key)
            return
        }

        val extras = notification.extras ?: Bundle.EMPTY

        if (packageName == "com.android.systemui" || packageName == "android") {
            val titleLower = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.lowercase().orEmpty()
            val textLower = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.lowercase().orEmpty()
            val combined = "$titleLower $textLower"
            if (config.enableHardwareEvents && ("screen record" in combined || "recording screen" in combined)) {
                IslandRepository.upsertActivity(
                    LiveActivity.HardwarePopup(
                        id = sbn.key,
                        packageName = packageName,
                        eventType = SystemEventType.SCREEN_RECORDING,
                        title = "Screen Recording",
                        subtitle = "Active",
                        accentColor = 0xFFEF4444.toInt(),
                        expiresAtMs = System.currentTimeMillis() + 60_000L
                    )
                )
                return
            }
            if (config.enableHardwareEvents && ("hotspot" in combined || "tethering" in combined)) {
                IslandRepository.upsertActivity(
                    LiveActivity.HardwarePopup(
                        id = sbn.key,
                        packageName = packageName,
                        eventType = SystemEventType.HOTSPOT_ACTIVE,
                        title = "Personal Hotspot",
                        subtitle = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: "Sharing active",
                        accentColor = 0xFF22C55E.toInt(),
                        expiresAtMs = System.currentTimeMillis() + 60_000L
                    )
                )
                return
            }
        }

        val isMediaStyle = extras.getString(Notification.EXTRA_TEMPLATE)
            ?.contains("MediaStyle", ignoreCase = true) == true
        if (isMediaStyle || notification.category == Notification.CATEGORY_TRANSPORT) {
            return
        }

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

        if (config.enableCalls && (notification.category == Notification.CATEGORY_CALL ||
                extras.getString(Notification.EXTRA_TEMPLATE)?.contains("CallStyle") == true)
        ) {
            val actions = notification.actions.orEmpty()
            val acceptAction = actions.firstOrNull {
                it.title?.toString()?.contains("answer", true) == true ||
                    it.title?.toString()?.contains("accept", true) == true
            }
            val declineAction = actions.firstOrNull {
                it.title?.toString()?.contains("decline", true) == true ||
                    it.title?.toString()?.contains("reject", true) == true
            }
            val hangupAction = actions.firstOrNull {
                it.title?.toString()?.contains("hang", true) == true ||
                    it.title?.toString()?.contains("end", true) == true
            }
            val muteAction = actions.firstOrNull {
                it.title?.toString()?.contains("mute", true) == true
            }
            val speakerAction = actions.firstOrNull {
                it.title?.toString()?.contains("speaker", true) == true
            }

            val isIncoming = acceptAction != null && declineAction != null
            val callStartElapsed = if (!isIncoming && notification.`when` > 0L) {
                val delta = System.currentTimeMillis() - notification.`when`
                (SystemClock.elapsedRealtime() - delta).coerceAtLeast(0L)
            } else {
                null
            }

            IslandRepository.upsertActivity(
                LiveActivity.ActiveCall(
                    id = sbn.key,
                    packageName = packageName,
                    callerName = title.ifEmpty { "Unknown Caller" },
                    statusText = text.ifEmpty { if (isIncoming) "Incoming call" else "Ongoing call" },
                    isIncoming = isIncoming,
                    startTimeElapsedMs = callStartElapsed,
                    avatar = extractLargeIcon(notification),
                    acceptIntent = acceptAction?.actionIntent,
                    declineIntent = declineAction?.actionIntent,
                    hangupIntent = hangupAction?.actionIntent ?: declineAction?.actionIntent,
                    muteIntent = muteAction?.actionIntent,
                    speakerIntent = speakerAction?.actionIntent,
                    contentIntent = notification.contentIntent
                )
            )
            return
        }

        val isNavPackage = packageName == "com.google.android.apps.maps" ||
            packageName == "com.waze" ||
            notification.category == Notification.CATEGORY_NAVIGATION
        if (config.enableNavigation && isNavPackage && (title.isNotEmpty() || text.isNotEmpty())) {
            val combinedNav = "$title $text $subText"
            val distance = Regex("""\b\d+(\.\d+)?\s?(m|km|ft|mi|yd)\b""", RegexOption.IGNORE_CASE)
                .find(combinedNav)?.value ?: ""
            val eta = Regex("""\b\d+\s?(min|hr|h)\b""", RegexOption.IGNORE_CASE)
                .find(combinedNav)?.value ?: subText
            val direction = parseNavigationDirection(combinedNav)

            IslandRepository.upsertActivity(
                LiveActivity.Navigation(
                    id = sbn.key,
                    packageName = packageName,
                    instruction = text.ifEmpty { title },
                    distanceText = distance.ifEmpty { title },
                    etaText = eta,
                    direction = direction,
                    appName = resolveAppName(packageName),
                    contentIntent = notification.contentIntent
                )
            )
            return
        }

        val showChronometer = extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)
        if (config.enableTimers && (showChronometer || notification.category == Notification.CATEGORY_ALARM)) {
            val isCountDown = extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false)
            val whenMs = if (notification.`when` > 0L) notification.`when` else System.currentTimeMillis()
            val baseElapsed = SystemClock.elapsedRealtime() + (whenMs - System.currentTimeMillis())

            IslandRepository.upsertActivity(
                LiveActivity.TimerChronometer(
                    id = sbn.key,
                    packageName = packageName,
                    title = title.ifEmpty { resolveAppName(packageName) },
                    subtitle = text,
                    baseElapsedRealtimeMs = baseElapsed,
                    isCountDown = isCountDown,
                    isPaused = text.contains("paused", ignoreCase = true),
                    contentIntent = notification.contentIntent
                )
            )
            return
        }

        val progressMax = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val progress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        if (config.enableProgress && (progressMax > 0 || indeterminate)) {
            IslandRepository.upsertActivity(
                LiveActivity.ProgressTask(
                    id = sbn.key,
                    packageName = packageName,
                    title = title.ifEmpty { resolveAppName(packageName) },
                    subtitle = text,
                    progress = progress,
                    maxProgress = progressMax.coerceAtLeast(1),
                    isIndeterminate = indeterminate,
                    appIcon = extractSmallOrLargeIcon(notification, packageName),
                    contentIntent = notification.contentIntent
                )
            )
            return
        }

        if (!config.enableNotifications) return
        if (title.isEmpty() && text.isEmpty()) return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 &&
            notification.category != Notification.CATEGORY_MESSAGE
        ) {
            return
        }

        val replyAction = extractDirectReplyAction(notification)
        val markReadAction = notification.actions?.firstOrNull {
            it.title?.toString()?.contains("read", ignoreCase = true) == true
        }?.actionIntent

        IslandRepository.upsertActivity(
            LiveActivity.NotificationAlert(
                id = sbn.key,
                packageName = packageName,
                appName = resolveAppName(packageName),
                title = title.ifEmpty { resolveAppName(packageName) },
                text = text,
                appIcon = extractSmallOrLargeIcon(notification, packageName),
                bigPicture = extractBigPicture(extras),
                isMessaging = replyAction != null || notification.category == Notification.CATEGORY_MESSAGE,
                directReply = replyAction,
                markReadIntent = markReadAction,
                contentIntent = notification.contentIntent,
                accentColor = if (notification.color != 0) notification.color else 0xFF38BDF8.toInt()
            )
        )
    }

    private fun extractDirectReplyAction(notification: Notification): DirectReplyAction? {
        val actions = notification.actions ?: return null
        for (action in actions) {
            val remoteInputs = action.remoteInputs
            val intent = action.actionIntent
            if (!remoteInputs.isNullOrEmpty() && intent != null) {
                return DirectReplyAction(
                    actionTitle = action.title?.toString() ?: "Reply",
                    pendingIntent = intent,
                    remoteInput = remoteInputs.first()
                )
            }
        }
        return null
    }

    private fun parseNavigationDirection(text: String): NavigationDirection {
        val lower = text.lowercase()
        return when {
            "u-turn" in lower || "u turn" in lower -> NavigationDirection.U_TURN
            "roundabout" in lower || "rotary" in lower -> NavigationDirection.ROUNDABOUT
            "slight left" in lower || "keep left" in lower -> NavigationDirection.SLIGHT_LEFT
            "slight right" in lower || "keep right" in lower -> NavigationDirection.SLIGHT_RIGHT
            "left" in lower -> NavigationDirection.LEFT
            "right" in lower -> NavigationDirection.RIGHT
            "arrive" in lower || "destination" in lower -> NavigationDirection.DESTINATION
            else -> NavigationDirection.STRAIGHT
        }
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName.substringAfterLast('.')
        }
    }

    @Suppress("DEPRECATION")
    private fun extractLargeIcon(notification: Notification): Bitmap? {
        val icon: Icon? = notification.getLargeIcon()
        if (icon != null) {
            return try {
                icon.loadDrawable(this)?.toBitmap(96, 96)
            } catch (_: Exception) {
                null
            }
        }
        return notification.largeIcon
    }

    private fun extractSmallOrLargeIcon(notification: Notification, packageName: String): Bitmap? {
        extractLargeIcon(notification)?.let { return it }
        return try {
            packageManager.getApplicationIcon(packageName).toBitmap(72, 72)
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun extractBigPicture(extras: Bundle): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(Notification.EXTRA_PICTURE, Bitmap::class.java)
        } else {
            extras.getParcelable(Notification.EXTRA_PICTURE)
        }
    }

    companion object {
        @Volatile
        private var instance: IslandNotificationListener? = null

        @Volatile
        var mediaTracker: MediaSessionTracker? = null
            private set

        fun isConnected(): Boolean = instance != null

        fun sendDirectReply(context: Context, alert: LiveActivity.NotificationAlert, replyText: String): Boolean {
            val reply = alert.directReply ?: return false
            val trimmed = replyText.trim()
            if (trimmed.isEmpty()) return false

            return try {
                val intent = Intent()
                val results = Bundle().apply {
                    putCharSequence(reply.remoteInput.resultKey, trimmed)
                }
                RemoteInput.addResultsToIntent(arrayOf(reply.remoteInput), intent, results)
                reply.pendingIntent.send(context, 0, intent)
                IslandRepository.removeActivity(alert.id)
                IslandRepository.setExpanded(false)
                true
            } catch (_: PendingIntent.CanceledException) {
                false
            }
        }

        fun dismissNotification(key: String) {
            try {
                instance?.cancelNotification(key)
            } catch (_: Exception) {
            }
            IslandRepository.removeActivity(key)
        }

        fun firePendingIntent(pendingIntent: PendingIntent?) {
            if (pendingIntent == null) return
            try {
                pendingIntent.send()
            } catch (_: PendingIntent.CanceledException) {
            }
        }
    }
}
