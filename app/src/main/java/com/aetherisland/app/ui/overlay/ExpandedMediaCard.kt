package com.aetherisland.app.ui.overlay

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.service.MediaSessionTracker
import kotlinx.coroutines.delay

@Composable
fun ExpandedMediaCard(
    media: LiveActivity.MediaPlayback,
    animationsFrozen: Boolean,
    onClose: () -> Unit
) {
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
    val artBreath by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (media.isPlaying && !animationsFrozen) 1.05f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "artBreath"
    )

    val favScale by animateFloatAsState(
        targetValue = if (media.isFavorite) 1.22f else 1.0f,
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "favScale"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactWidth = maxWidth < 310.dp
        val artSize = if (isCompactWidth) 54.dp else 64.dp
        val playSize = if (isCompactWidth) 42.dp else 48.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album art with Apple-style ambient radial glow
                Box(
                    modifier = Modifier
                        .size(artSize + 6.dp)
                        .clickable {
                            try {
                                media.contentIntent?.send()
                            } catch (_: Exception) {
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(artSize + 6.dp)
                            .graphicsLayer {
                                scaleX = artBreath * 1.18f
                                scaleY = artBreath * 1.18f
                            }
                            .background(
                                Brush.radialGradient(
                                    listOf(dominant.copy(alpha = 0.62f), accent.copy(alpha = 0.28f), Color.Transparent)
                                ),
                                shape = CircleShape
                            )
                    )

                    val art = media.albumArt
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = media.album,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    scaleX = artBreath
                                    scaleY = artBreath
                                    shape = RoundedCornerShape(18.dp)
                                    clip = true
                                }
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.50f), dominant.copy(alpha = 0.25f))
                                    ),
                                    RoundedCornerShape(18.dp)
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(artSize)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(dominant.copy(alpha = 0.68f), accent.copy(alpha = 0.48f))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media.title,
                        color = Color.White,
                        fontSize = if (isCompactWidth) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = media.artist,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (media.album.isNotBlank()) {
                        Text(
                            text = media.album,
                            color = dominant.copy(alpha = 0.92f),
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                WaveformVisualizer(
                    isPlaying = media.isPlaying,
                    animationsFrozen = animationsFrozen,
                    tintColor = dominant,
                    accentColor = accent,
                    width = 22.dp,
                    height = 18.dp
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Glass Favorite button
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (media.isFavorite) Color(0xFFF43F5E).copy(alpha = 0.24f)
                            else Color.White.copy(alpha = 0.11f)
                        )
                        .border(0.7.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable { MediaSessionTracker.toggleFavorite() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite song",
                        tint = if (media.isFavorite) Color(0xFFFB7185) else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                scaleX = favScale
                                scaleY = favScale
                            }
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.11f))
                        .border(0.7.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(14.dp))
                }
            }

            // Progress scrubber + timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = currentFraction,
                    onValueChange = { f ->
                        isScrubbing = true
                        scrubFraction = f
                    },
                    onValueChangeFinished = {
                        if (media.durationMs > 0L) {
                            MediaSessionTracker.seekTo((scrubFraction * media.durationMs).toLong())
                        }
                        isScrubbing = false
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = dominant,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

            // Glass transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { MediaSessionTracker.seekBy(-10_000L) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "Back 10s", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { MediaSessionTracker.skipToPrevious() }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Box(
                    modifier = Modifier
                        .size(playSize)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(dominant.copy(alpha = 0.75f), accent.copy(alpha = 0.65f)))
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape)
                        .clickable { MediaSessionTracker.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (media.isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(onClick = { MediaSessionTracker.skipToNext() }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(26.dp))
                }
                IconButton(onClick = { MediaSessionTracker.seekBy(10_000L) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10s", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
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
