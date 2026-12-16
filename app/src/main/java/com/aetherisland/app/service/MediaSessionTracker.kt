package com.aetherisland.app.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.palette.graphics.Palette
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.repository.IslandRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MediaSessionTracker(
    private val context: Context,
    private val notificationListenerComponent: ComponentName
) {
    private var scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val sessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private var activeController: MediaController? = null
    private var lastArtHash: Int = 0
    private var cachedDominantColor: Int = DEFAULT_DOMINANT
    private var cachedAccentColor: Int = DEFAULT_ACCENT
    private var cachedSurfaceTintColor: Int = DEFAULT_SURFACE_TINT

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentMedia()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentMedia()
        }

        override fun onSessionDestroyed() {
            activeController?.unregisterCallback(this)
            activeController = null
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachTopController(controllers.orEmpty())
    }

    fun start() {
        val manager = sessionManager ?: return
        try {
            manager.addOnActiveSessionsChangedListener(
                sessionsListener,
                notificationListenerComponent,
                mainHandler
            )
            val initial = manager.getActiveSessions(notificationListenerComponent)
            attachTopController(initial)
        } catch (_: SecurityException) {
        }
    }

    fun stop() {
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
    }

    fun refresh() {
        val manager = sessionManager ?: return
        try {
            attachTopController(manager.getActiveSessions(notificationListenerComponent))
        } catch (_: SecurityException) {
        }
    }

    private fun attachTopController(controllers: List<MediaController>) {
        val config = IslandRepository.state.value.config
        if (!config.enableMedia) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = null
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            return
        }

        val candidate = controllers.firstOrNull { controller ->
            controller.packageName !in config.blockedPackages &&
                controller.playbackState?.state != PlaybackState.STATE_NONE &&
                controller.playbackState?.state != PlaybackState.STATE_STOPPED
        } ?: controllers.firstOrNull {
            it.packageName !in config.blockedPackages &&
                it.playbackState?.state != PlaybackState.STATE_NONE
        }

        if (candidate?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = candidate
            candidate?.registerCallback(controllerCallback, mainHandler)
        }

        if (candidate == null) {
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
        } else {
            publishCurrentMedia()
        }
    }

    private fun publishCurrentMedia() {
        val controller = activeController ?: run {
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            return
        }
        val config = IslandRepository.state.value.config
        if (!config.enableMedia || controller.packageName in config.blockedPackages) {
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            return
        }

        val playbackState = controller.playbackState
        val stateCode = playbackState?.state ?: PlaybackState.STATE_NONE
        val isPlaying = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_BUFFERING

        if (stateCode == PlaybackState.STATE_STOPPED || stateCode == PlaybackState.STATE_NONE) {
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            return
        }

        val metadata = controller.metadata
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Playing Media"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: controller.packageName.substringAfterLast('.')
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val positionMs = playbackState?.position?.coerceAtLeast(0L) ?: 0L
        val speed = playbackState?.playbackSpeed?.takeIf { it > 0f } ?: 1.0f
        val updateElapsed = playbackState?.lastPositionUpdateTime?.takeIf { it > 0L }
            ?: SystemClock.elapsedRealtime()

        val rawBitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val scaledArt = rawBitmap?.let { scaleBitmap(it, 240) }

        if (scaledArt != null) {
            val artHash = System.identityHashCode(rawBitmap) + title.hashCode()
            if (artHash != lastArtHash) {
                lastArtHash = artHash
                extractPaletteColorsAsync(
                    scaledArt, controller, title, artist, album,
                    isPlaying, positionMs, durationMs, speed, updateElapsed
                )
            }
        } else {
            cachedDominantColor = DEFAULT_DOMINANT
            cachedAccentColor = DEFAULT_ACCENT
            cachedSurfaceTintColor = DEFAULT_SURFACE_TINT
        }

        IslandRepository.upsertActivity(
            LiveActivity.MediaPlayback(
                id = MEDIA_ACTIVITY_ID,
                packageName = controller.packageName,
                title = title,
                artist = artist,
                album = album,
                albumArt = scaledArt,
                dominantColor = cachedDominantColor,
                accentColor = cachedAccentColor,
                surfaceTintColor = cachedSurfaceTintColor,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                playbackSpeed = speed,
                lastPositionUpdateElapsedMs = updateElapsed,
                sessionToken = controller.sessionToken,
                contentIntent = controller.sessionActivity
            )
        )
    }

    private fun extractPaletteColorsAsync(
        bitmap: Bitmap,
        controller: MediaController,
        title: String,
        artist: String,
        album: String,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long,
        speed: Float,
        updateElapsed: Long
    ) {
        scope.launch {
            val palette = try {
                Palette.from(bitmap).maximumColorCount(16).generate()
            } catch (_: Exception) {
                null
            }
            val vibrant = palette?.getVibrantColor(DEFAULT_DOMINANT) ?: DEFAULT_DOMINANT
            val lightVibrant = palette?.getLightVibrantColor(vibrant) ?: DEFAULT_ACCENT
            val darkMuted = palette?.getDarkMutedColor(DEFAULT_SURFACE_TINT) ?: DEFAULT_SURFACE_TINT
            cachedDominantColor = vibrant
            cachedAccentColor = lightVibrant
            cachedSurfaceTintColor = darkMuted

            if (activeController?.sessionToken == controller.sessionToken) {
                IslandRepository.upsertActivity(
                    LiveActivity.MediaPlayback(
                        id = MEDIA_ACTIVITY_ID,
                        packageName = controller.packageName,
                        title = title,
                        artist = artist,
                        album = album,
                        albumArt = bitmap,
                        dominantColor = cachedDominantColor,
                        accentColor = cachedAccentColor,
                        surfaceTintColor = cachedSurfaceTintColor,
                        isPlaying = isPlaying,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        playbackSpeed = speed,
                        lastPositionUpdateElapsedMs = updateElapsed,
                        sessionToken = controller.sessionToken,
                        contentIntent = controller.sessionActivity
                    )
                )
            }
        }
    }

    private fun scaleBitmap(source: Bitmap, maxSizePx: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxSizePx && height <= maxSizePx) return source
        val ratio = minOf(maxSizePx.toFloat() / width, maxSizePx.toFloat() / height)
        return Bitmap.createScaledBitmap(
            source,
            (width * ratio).toInt().coerceAtLeast(1),
            (height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    companion object {
        const val MEDIA_ACTIVITY_ID = "media_session_active"
        private const val DEFAULT_DOMINANT = 0xFF38BDF8.toInt()
        private const val DEFAULT_ACCENT = 0xFFA855F7.toInt()
        private const val DEFAULT_SURFACE_TINT = 0xFF0E1522.toInt()

        fun togglePlayPause() {
            val controller = IslandNotificationListener.mediaTracker?.activeController ?: return
            val state = controller.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        }

        fun skipToNext() {
            IslandNotificationListener.mediaTracker?.activeController?.transportControls?.skipToNext()
        }

        fun skipToPrevious() {
            IslandNotificationListener.mediaTracker?.activeController?.transportControls?.skipToPrevious()
        }

        fun seekTo(positionMs: Long) {
            val controller = IslandNotificationListener.mediaTracker?.activeController ?: return
            controller.transportControls.seekTo(positionMs)
            val current = IslandRepository.state.value.allActivities
                .filterIsInstance<LiveActivity.MediaPlayback>()
                .firstOrNull()
            if (current != null) {
                IslandRepository.upsertActivity(
                    current.copy(
                        positionMs = positionMs,
                        lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                    )
                )
            }
        }

        fun seekBy(deltaMs: Long) {
            val current = IslandRepository.state.value.allActivities
                .filterIsInstance<LiveActivity.MediaPlayback>()
                .firstOrNull() ?: return
            val elapsed = if (current.isPlaying) {
                ((SystemClock.elapsedRealtime() - current.lastPositionUpdateElapsedMs) * current.playbackSpeed).toLong()
            } else {
                0L
            }
            val nowPos = (current.positionMs + elapsed).coerceAtLeast(0L)
            val target = (nowPos + deltaMs).coerceIn(0L, current.durationMs.coerceAtLeast(1L))
            seekTo(target)
        }
    }
}
