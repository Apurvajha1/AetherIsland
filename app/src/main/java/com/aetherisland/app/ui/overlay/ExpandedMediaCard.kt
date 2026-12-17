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
    val dominant by animateColorAsState(Color(media.dominantColor), animationSpec = tween(420), label = "dom")
    val accent by animateColorAsState(Color(media.accentColor), animationSpec = tween(420), label = "acc")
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
        initialValue = -5f,
        targetValue = if (media.isPlaying && !animationsFrozen) 5f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "artRotate"
    )
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = if (media.isPlaying && !animationsFrozen) 1.12f else 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val favScale by animateFloatAsState(
        targetValue = if (media.isFavorite) 1.28f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "favScale"
    )
    // Material 3 Expressive morphing Play/Pause corner radius
    val playCorner by animateDpAsState(
        targetValue = if (media.isPlaying) 12.dp else 22.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "playCorner"
    )

    val starburstShape = remember { StarburstCookieShape(lobes = 12, innerRadiusFraction = 0.78f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactWidth = maxWidth < 312.dp
        val artSize = if (isCompactWidth) 68.dp else 78.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section: Starburst Art + Song Title + Compact Lyric/Artist + Favorite Heart & Morphing Play Pill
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
                    if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Box(
                            modifier = Modifier
                                .size(artSize * 0.96f)
                                .graphicsLayer {
                                    scaleX = glowPulse
                                    scaleY = glowPulse
                                }
                                .blur(20.dp)
                                .background(
                                    Brush.radialGradient(listOf(dominant.copy(alpha = 0.90f), accent.copy(alpha = 0.55f))),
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
                                .border(2.dp, dominant.copy(alpha = 0.85f), starburstShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    rotationZ = if (media.isPlaying && !animationsFrozen) artRotate else 0f
                                    shape = starburstShape
                                    clip = true
                                }
                                .background(Brush.linearGradient(listOf(dominant, accent))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = media.title,
                            color = Color.White,
                            fontSize = if (isCompactWidth) 15.sp else 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).basicMarquee()
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onClose),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    val subtitle = if (media.lyricLine.isNotBlank()) media.lyricLine else media.artist
                    Text(
                        text = subtitle,
                        color = if (media.lyricLine.isNotBlank()) accent else Color.White.copy(alpha = 0.80f),
                        fontSize = 12.sp,
                        fontWeight = if (media.lyricLine.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (media.isFavorite) Color(0xFFFB7185).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    HapticHelper.click(context, hapticsEnabled, view)
                                    MediaSessionTracker.toggleFavorite()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (media.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite song",
                                tint = if (media.isFavorite) Color(0xFFFB7185) else Color.White.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .size(19.dp)
                                    .graphicsLayer {
                                        scaleX = favScale
                                        scaleY = favScale
                                    }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(playCorner))
                                .background(Brush.horizontalGradient(listOf(dominant, accent)))
                                .clickable {
                                    HapticHelper.tick(context, hapticsEnabled, view)
                                    MediaSessionTracker.togglePlayPause()
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (media.isPlaying) "Pause" else "Play",
                                tint = Color(0xFF0A0B0F),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        WaveformVisualizer(
                            isPlaying = media.isPlaying,
                            animationsFrozen = animationsFrozen,
                            tintColor = dominant,
                            accentColor = accent,
                            width = 26.dp,
                            height = 17.dp
                        )
                    }
                }
            }

            // Bottom row: Prev (|<) ——— smooth unclipped scrubber ——— Next (>|)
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
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(26.dp))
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
                            thumbColor = accent,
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
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val shownMs = if (isScrubbing) (scrubFraction * media.durationMs).toLong() else livePosMs
                    Text(
                        text = formatTimeMs(shownMs),
                        style = TabularStyle,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.5.sp
                    )
                    Text(
                        text = formatTimeMs(media.durationMs),
                        style = TabularStyle,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.5.sp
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
