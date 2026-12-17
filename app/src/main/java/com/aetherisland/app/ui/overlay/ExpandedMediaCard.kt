package com.aetherisland.app.ui.overlay

import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.service.MediaSessionTracker
import com.aetherisland.app.ui.components.HapticHelper
import kotlinx.coroutines.delay

/**
 * Full Apple Dynamic Island Music Live Activity redesign:
 * - Pitch-black OLED canvas (inherited from DynamicIslandRoot)
 * - Rounded-square album art (58.dp, 14.dp radius) with subtle RenderEffect ambient glow
 * - Crisp white title + muted gray artist / accent lyric ticker
 * - Live tinted waveform visualizer on the top-right
 * - Ultra-sleek capsule scrubber that expands from 5.dp to 9.dp on drag with MM:SS / -MM:SS
 * - Spacious balanced bottom transport row: Heart · Prev · Play/Pause · Next · Open App
 */
@Composable
fun ExpandedMediaCard(
    media: LiveActivity.MediaPlayback,
    animationsFrozen: Boolean,
    hapticsEnabled: Boolean = true,
    blurEnabled: Boolean = true,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val dominant by animateColorAsState(Color(media.dominantColor), animationSpec = tween(420), label = "dom")
    val accent by animateColorAsState(Color(media.accentColor), animationSpec = tween(420), label = "acc")

    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var playPulse by remember { mutableStateOf(false) }

    LaunchedEffect(media.isPlaying, media.positionMs, media.lastPositionUpdateElapsedMs) {
        while (true) {
            nowElapsed = SystemClock.elapsedRealtime()
            if (!media.isPlaying) break
            delay(250L)
        }
    }

    LaunchedEffect(playPulse) {
        if (playPulse) {
            delay(130L)
            playPulse = false
        }
    }

    val livePosMs = if (media.isPlaying) {
        val elapsedSinceUpdate = (nowElapsed - media.lastPositionUpdateElapsedMs).coerceAtLeast(0L)
        (media.positionMs + (elapsedSinceUpdate * media.playbackSpeed).toLong())
            .coerceIn(0L, media.durationMs.coerceAtLeast(1L))
    } else {
        media.positionMs.coerceIn(0L, media.durationMs.coerceAtLeast(1L))
    }

    val currentFraction = if (isScrubbing) {
        scrubFraction
    } else if (media.durationMs > 0L) {
        (livePosMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val glowTransition = rememberInfiniteTransition(label = "apple_art_glow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = if (media.isPlaying && !animationsFrozen) 0.65f else 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val artScale by animateFloatAsState(
        targetValue = if (media.isPlaying) 1.0f else 0.88f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "artScale"
    )
    val playScale by animateFloatAsState(
        targetValue = if (playPulse) 0.80f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "playScale"
    )
    val favScale by animateFloatAsState(
        targetValue = if (media.isFavorite) 1.24f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "favScale"
    )
    val scrubberHeight by animateDpAsState(
        targetValue = if (isScrubbing) 9.dp else 5.dp,
        animationSpec = SpringPhysics.ScrubberThicknessSpec,
        label = "scrubberHeight"
    )

    val artShape = remember { RoundedCornerShape(14.dp) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP ROW: Album art · Title + Artist/Lyric · Live Waveform + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clickable {
                        HapticHelper.click(context, hapticsEnabled, view)
                        try { media.contentIntent?.send() } catch (_: Exception) {}
                    },
                contentAlignment = Alignment.Center
            ) {
                if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .graphicsLayer { alpha = glowAlpha }
                            .blur(16.dp)
                            .background(dominant, artShape)
                    )
                }

                val art = media.albumArt
                if (art != null) {
                    Image(
                        bitmap = art.asImageBitmap(),
                        contentDescription = media.album,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .graphicsLayer {
                                scaleX = artScale
                                scaleY = artScale
                            }
                            .clip(artShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .graphicsLayer {
                                scaleX = artScale
                                scaleY = artScale
                            }
                            .clip(artShape)
                            .background(Brush.linearGradient(listOf(dominant, accent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = media.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                val subtitle = if (media.lyricLine.isNotBlank()) media.lyricLine else media.artist
                Text(
                    text = subtitle,
                    color = if (media.lyricLine.isNotBlank()) accent else Color(0xFFA1A1AA),
                    fontSize = 13.sp,
                    fontWeight = if (media.lyricLine.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WaveformVisualizer(
                    isPlaying = media.isPlaying,
                    animationsFrozen = animationsFrozen,
                    tintColor = dominant,
                    accentColor = accent,
                    width = 24.dp,
                    height = 18.dp
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Collapse",
                        tint = Color(0xFFD4D4D8),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // MIDDLE ROW: Apple-style slim capsule scrubber with elapsed / remaining timestamps
        val shownMs = if (isScrubbing) (scrubFraction * media.durationMs).toLong() else livePosMs
        val remainingMs = (media.durationMs - shownMs).coerceAtLeast(0L)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = formatTimeMs(shownMs),
                style = TabularStyle,
                color = Color(0xFFA1A1AA),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(media.durationMs) {
                        detectTapGestures { offset ->
                            if (media.durationMs > 0L) {
                                val f = (offset.x / barWidthPx).coerceIn(0f, 1f)
                                HapticHelper.tick(context, hapticsEnabled, view)
                                MediaSessionTracker.seekTo((f * media.durationMs).toLong())
                            }
                        }
                    }
                    .pointerInput(media.durationMs) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isScrubbing = true
                                scrubFraction = (offset.x / barWidthPx).coerceIn(0f, 1f)
                            },
                            onDragEnd = {
                                HapticHelper.tick(context, hapticsEnabled, view)
                                if (media.durationMs > 0L) {
                                    MediaSessionTracker.seekTo((scrubFraction * media.durationMs).toLong())
                                }
                                isScrubbing = false
                            },
                            onDragCancel = { isScrubbing = false },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                scrubFraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(scrubberHeight)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(currentFraction.coerceIn(0.01f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (isScrubbing) 1f else 0.92f))
                    )
                }
            }

            Text(
                text = if (media.durationMs > 0L) "-${formatTimeMs(remainingMs)}" else "0:00",
                style = TabularStyle,
                color = Color(0xFFA1A1AA),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // BOTTOM ROW: Balanced Apple Music transport controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        HapticHelper.click(context, hapticsEnabled, view)
                        MediaSessionTracker.toggleFavorite()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (media.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (media.isFavorite) Color(0xFFFF375F) else Color(0xFFA1A1AA),
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            scaleX = favScale
                            scaleY = favScale
                        }
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable {
                        HapticHelper.tick(context, hapticsEnabled, view)
                        MediaSessionTracker.skipToPrevious()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    }
                    .clip(CircleShape)
                    .clickable {
                        playPulse = true
                        HapticHelper.click(context, hapticsEnabled, view)
                        MediaSessionTracker.togglePlayPause()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (media.isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable {
                        HapticHelper.tick(context, hapticsEnabled, view)
                        MediaSessionTracker.skipToNext()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        HapticHelper.tick(context, hapticsEnabled, view)
                        try { media.contentIntent?.send() } catch (_: Exception) {}
                        onClose()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open player",
                    tint = Color(0xFFA1A1AA),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}
