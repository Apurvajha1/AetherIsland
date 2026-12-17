package com.aetherisland.app.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.Rating
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.palette.graphics.Palette
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.repository.IslandRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MediaSessionTracker(
    private val context: Context,
    private val notificationListenerComponent: ComponentName
) {
    private var scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var paletteJob: Job? = null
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
            paletteJob?.cancel()
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            refresh()
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachTopController(controllers.orEmpty())
    }

    fun start() {
        val appCtx = context.applicationContext
        appContext = appCtx
        loadFavorites(appCtx)
        val manager = sessionManager ?: return
        try {
            manager.addOnActiveSessionsChangedListener(
                sessionsListener,
                notificationListenerComponent,
                mainHandler
            )
            attachTopController(manager.getActiveSessions(notificationListenerComponent))
        } catch (_: SecurityException) {
        }
    }

    fun stop() {
        paletteJob?.cancel()
        paletteJob = null
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
        }
        try {
            activeController?.unregisterCallback(controllerCallback)
        } catch (_: Exception) {
        }
        activeController = null
        scope.cancel()
        mainHandler.removeCallbacksAndMessages(null)
        appContext = null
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
            paletteJob?.cancel()
            try { activeController?.unregisterCallback(controllerCallback) } catch (_: Exception) {}
            activeController = null
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
            return
        }

        // Prefer actively playing/buffering controller first, then paused with metadata
        val candidate = controllers.firstOrNull { controller ->
            controller.packageName !in config.blockedPackages &&
                (controller.playbackState?.state == PlaybackState.STATE_PLAYING ||
                    controller.playbackState?.state == PlaybackState.STATE_BUFFERING)
        } ?: controllers.firstOrNull { controller ->
            controller.packageName !in config.blockedPackages &&
                controller.playbackState?.state != PlaybackState.STATE_NONE &&
                controller.playbackState?.state != PlaybackState.STATE_STOPPED
        } ?: controllers.firstOrNull {
            it.packageName !in config.blockedPackages && it.metadata != null
        }

        if (candidate?.sessionToken != activeController?.sessionToken) {
            try { activeController?.unregisterCallback(controllerCallback) } catch (_: Exception) {}
            activeController = candidate
            try {
                candidate?.registerCallback(controllerCallback, mainHandler)
            } catch (_: Exception) {
            }
        }

        if (candidate == null) {
            IslandRepository.removeActivity(MEDIA_ACTIVITY_ID)
        } else {
            publishCurrentMedia()
        }
    }

    private fun extractLyricLine(metadata: MediaMetadata?, title: String, artist: String): String {
        if (metadata == null) return ""
        val subtitle = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)?.trim().orEmpty()
        if (subtitle.isNotEmpty() && !subtitle.equals(artist, ignoreCase = true) && !subtitle.equals(title, ignoreCase = true)) {
            return subtitle
        }
        val description = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_DESCRIPTION)?.trim().orEmpty()
        if (description.isNotEmpty() && !description.equals(artist, ignoreCase = true) && !description.equals(title, ignoreCase = true)) {
            return description
        }
        return ""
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
        val lyricLine = extractLyricLine(metadata, title, artist)
        val durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val positionMs = playbackState?.position?.coerceAtLeast(0L) ?: 0L
        val speed = playbackState?.playbackSpeed?.takeIf { it > 0f } ?: 1.0f
        val updateElapsed = playbackState?.lastPositionUpdateTime?.takeIf { it > 0L }
            ?: SystemClock.elapsedRealtime()
        val isFav = favoriteKeys.contains("$title|$artist")

        val rawBitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val scaledArt = rawBitmap?.let { scaleBitmap(it, 240) }

        if (scaledArt != null) {
            val artHash = System.identityHashCode(rawBitmap) + title.hashCode()
            if (artHash != lastArtHash) {
                lastArtHash = artHash
                extractPaletteColorsAsync(
                    scaledArt, controller, title, artist, album, lyricLine,
                    isPlaying, isFav, positionMs, durationMs, speed, updateElapsed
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
                priority = if (isPlaying) 82 else 45,
                title = title,
                artist = artist,
                album = album,
                lyricLine = lyricLine,
                albumArt = scaledArt,
                dominantColor = cachedDominantColor,
                accentColor = cachedAccentColor,
                surfaceTintColor = cachedSurfaceTintColor,
                isPlaying = isPlaying,
                isFavorite = isFav,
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
        lyricLine: String,
        isPlaying: Boolean,
        isFavorite: Boolean,
        positionMs: Long,
        durationMs: Long,
        speed: Float,
        updateElapsed: Long
    ) {
        paletteJob?.cancel()
        paletteJob = scope.launch {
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
                        priority = if (isPlaying) 82 else 45,
                        title = title,
                        artist = artist,
                        album = album,
                        lyricLine = lyricLine,
                        albumArt = bitmap,
                        dominantColor = cachedDominantColor,
                        accentColor = cachedAccentColor,
                        surfaceTintColor = cachedSurfaceTintColor,
                        isPlaying = isPlaying,
                        isFavorite = isFavorite,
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
        private const val PREFS_NAME = "aether_favorites"
        private const val KEY_FAVORITES = "favorite_keys"
        private const val DEFAULT_DOMINANT = 0xFF7C3AED.toInt()
        private const val DEFAULT_ACCENT = 0xFFEC4899.toInt()
        private const val DEFAULT_SURFACE_TINT = 0xFF1A1633.toInt()

        @Volatile
        private var appContext: Context? = null
        private val favoriteKeys = mutableSetOf<String>()

        private fun loadFavorites(ctx: Context) {
            try {
                val saved = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getStringSet(KEY_FAVORITES, emptySet())
                synchronized(favoriteKeys) {
                    favoriteKeys.clear()
                    if (saved != null) favoriteKeys.addAll(saved)
                }
            } catch (_: Exception) {
            }
        }

        private fun persistFavorites() {
            val ctx = appContext ?: return
            try {
                val copy = synchronized(favoriteKeys) { favoriteKeys.toSet() }
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putStringSet(KEY_FAVORITES, copy)
                    .apply()
            } catch (_: Exception) {
            }
        }

        private fun getActiveMediaActivity(): LiveActivity.MediaPlayback? {
            return IslandRepository.state.value.allActivities
                .filterIsInstance<LiveActivity.MediaPlayback>()
                .firstOrNull()
        }

        private fun getLiveController(): MediaController? {
            val tracker = IslandNotificationListener.mediaTracker
            tracker?.refresh()
            return tracker?.activeController
        }

        private fun dispatchMediaKey(keyCode: Int) {
            val ctx = appContext ?: return
            val audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val now = SystemClock.uptimeMillis()
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }

        fun togglePlayPause() {
            val controller = getLiveController()
            val current = getActiveMediaActivity()

            if (controller != null) {
                val state = controller.playbackState?.state
                val playing = state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
                try {
                    if (playing) controller.transportControls.pause() else controller.transportControls.play()
                } catch (_: Exception) {
                    dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                }
                if (current != null) {
                    IslandRepository.upsertActivity(
                        current.copy(
                            isPlaying = !playing,
                            priority = if (!playing) 82 else 45,
                            lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                        )
                    )
                }
            } else {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                if (current != null) {
                    val nextPlaying = !current.isPlaying
                    IslandRepository.upsertActivity(
                        current.copy(
                            isPlaying = nextPlaying,
                            priority = if (nextPlaying) 82 else 45,
                            lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                        )
                    )
                }
            }
        }

        fun skipToNext() {
            val controller = getLiveController()
            if (controller != null) {
                try {
                    controller.transportControls.skipToNext()
                } catch (_: Exception) {
                    dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
                }
            } else {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
                val current = getActiveMediaActivity() ?: return
                IslandRepository.upsertActivity(
                    current.copy(positionMs = 0L, lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime())
                )
            }
        }

        fun skipToPrevious() {
            val controller = getLiveController()
            if (controller != null) {
                try {
                    controller.transportControls.skipToPrevious()
                } catch (_: Exception) {
                    dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                }
            } else {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                val current = getActiveMediaActivity() ?: return
                IslandRepository.upsertActivity(
                    current.copy(positionMs = 0L, lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime())
                )
            }
        }

        fun toggleFavorite() {
            val current = getActiveMediaActivity() ?: return
            val key = "${current.title}|${current.artist}"
            val nextFav = !current.isFavorite
            synchronized(favoriteKeys) {
                if (nextFav) favoriteKeys.add(key) else favoriteKeys.remove(key)
            }
            persistFavorites()

            IslandRepository.upsertActivity(current.copy(isFavorite = nextFav))

            val controller = getLiveController() ?: return
            try {
                val customFav = controller.playbackState?.customActions?.firstOrNull { action ->
                    val label = action.name.toString().lowercase()
                    val id = action.action.lowercase()
                    "like" in label || "heart" in label || "fav" in label ||
                        "like" in id || "heart" in id || "fav" in id
                }
                if (customFav != null) {
                    controller.transportControls.sendCustomAction(customFav, customFav.extras)
                } else {
                    controller.transportControls.setRating(Rating.newHeartRating(nextFav))
                }
            } catch (_: Exception) {
            }
        }

        fun seekTo(positionMs: Long) {
            val current = getActiveMediaActivity()
            val clamped = if (current != null && current.durationMs > 0L) {
                positionMs.coerceIn(0L, current.durationMs)
            } else {
                positionMs.coerceAtLeast(0L)
            }
            val controller = getLiveController()
            try {
                controller?.transportControls?.seekTo(clamped)
            } catch (_: Exception) {
            }
            if (current != null) {
                IslandRepository.upsertActivity(
                    current.copy(
                        positionMs = clamped,
                        lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                    )
                )
            }
        }

        fun seekBy(deltaMs: Long) {
            val current = getActiveMediaActivity() ?: return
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
