package com.aetherisland.app.ui.overlay

import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.service.MediaSessionTracker
import com.aetherisland.app.ui.components.HapticHelper
import com.aetherisland.app.ui.components.StarburstCookieShape
import kotlinx.coroutines.delay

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
    val dominant = Color(media.dominantColor)
    val accent = Color(media.accentColor)
    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(media.isPlaying, media.positionMs, media.lastPositionUpdateElapsedMs) {
        while (true) {
            nowElapsed = SystemClock.elapsedRealtime()
            if (!media.isPlaying) break
            delay(250L)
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

    val pulseTransition = rememberInfiniteTransition(label = "art_pulse")
    val artRotate by pulseTransition.animateFloat(
        initialValue = -3f,
        targetValue = if (media.isPlaying && !animationsFrozen) 3f else -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "artRotate"
    )

    val favScale by animateFloatAsState(
        targetValue = if (media.isFavorite) 1.24f else 1.0f,
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "favScale"
    )

    val starburstShape = remember { StarburstCookieShape(lobes = 12, innerRadiusFraction = 0.78f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactWidth = maxWidth < 310.dp
        val artSize = if (isCompactWidth) 66.dp else 76.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section matching sketch: Starburst Art on left + Song Name, Lyrics/Artist & Heart on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(artSize)
                        .clickable {
                            HapticHelper.click(context, hapticsEnabled, view)
                            try {
                                media.contentIntent?.send()
                            } catch (_: Exception) {
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Real RenderEffect blur halo on Android 12+ when enabled
                    if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Box(
                            modifier = Modifier
                                .size(artSize * 0.92f)
                                .blur(18.dp)
                                .background(
                                    Brush.radialGradient(listOf(dominant.copy(alpha = 0.85f), accent.copy(alpha = 0.45f))),
                                    shape = CircleShape
                                )
                        )
                    }

                    val art = media.albumArt
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = media.album,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    rotationZ = if (media.isPlaying && !animationsFrozen) artRotate else 0f
                                    shape = starburstShape
                                    clip = true
                                }
                                .border(2.dp, dominant.copy(alpha = 0.65f), starburstShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(artSize)
                                .clip(starburstShape)
                                .background(Brush.linearGradient(listOf(dominant, accent))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = media.title,
                            color = Color.White,
                            fontSize = if (isCompactWidth) 15.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).basicMarquee()
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onClose),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    // Artist + compact lyric line if provided
                    val subtitle = if (media.lyricLine.isNotBlank()) media.lyricLine else media.artist
                    Text(
                        text = subtitle,
                        color = if (media.lyricLine.isNotBlank()) accent else Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        fontWeight = if (media.lyricLine.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )

                    // Row directly under song title: Heart (Favorite) + Play/Pause pill + Waveform
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (media.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite song",
                            tint = if (media.isFavorite) Color(0xFFFB7185) else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = favScale
                                    scaleY = favScale
                                }
                                .clickable {
                                    HapticHelper.click(context, hapticsEnabled, view)
                                    MediaSessionTracker.toggleFavorite()
                                }
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(dominant)
                                .clickable {
                                    HapticHelper.tick(context, hapticsEnabled, view)
                                    MediaSessionTracker.togglePlayPause()
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (media.isPlaying) "Pause" else "Play",
                                tint = Color(0xFF0A0B0F),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        WaveformVisualizer(
                            isPlaying = media.isPlaying,
                            animationsFrozen = animationsFrozen,
                            tintColor = dominant,
                            accentColor = accent,
                            width = 24.dp,
                            height = 16.dp
                        )
                    }
                }
            }

            // Bottom row matching sketch EXACTLY: Prev (|<)  ——— scrubber ———  Next (>|)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            HapticHelper.tick(context, hapticsEnabled, view)
                            MediaSessionTracker.skipToPrevious()
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    Slider(
                        value = currentFraction,
                        onValueChange = { f ->
                            isScrubbing = true
                            scrubFraction = f
                        },
                        onValueChangeFinished = {
                            HapticHelper.tick(context, hapticsEnabled, view)
                            if (media.durationMs > 0L) {
                                MediaSessionTracker.seekTo((scrubFraction * media.durationMs).toLong())
                            }
                            isScrubbing = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = dominant,
                            activeTrackColor = dominant,
                            inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    )

                    IconButton(
                        onClick = {
                            HapticHelper.tick(context, hapticsEnabled, view)
                            MediaSessionTracker.skipToNext()
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val shownMs = if (isScrubbing) (scrubFraction * media.durationMs).toLong() else livePosMs
                    Text(
                        text = formatTimeMs(shownMs),
                        style = TabularStyle,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = formatTimeMs(media.durationMs),
                        style = TabularStyle,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.sp
                    )
                }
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
