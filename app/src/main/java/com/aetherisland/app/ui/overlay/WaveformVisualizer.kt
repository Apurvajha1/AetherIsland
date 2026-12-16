package com.aetherisland.app.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaveformVisualizer(
    isPlaying: Boolean,
    animationsFrozen: Boolean,
    tintColor: Color,
    accentColor: Color = tintColor,
    modifier: Modifier = Modifier,
    width: Dp = 24.dp,
    height: Dp = 16.dp
) {
    var phase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, animationsFrozen) {
        if (isPlaying && !animationsFrozen) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dt = (now - lastNanos) / 1_000_000_000f
                        phase = (phase + dt * 5.6f) % (2f * PI.toFloat())
                    }
                    lastNanos = now
                }
            }
        }
    }

    val barPhases = remember { floatArrayOf(0.0f, 1.25f, 2.5f, 3.75f, 5.0f) }
    val barSpeeds = remember { floatArrayOf(1.0f, 1.35f, 0.9f, 1.45f, 1.1f) }
    val brush = remember(tintColor, accentColor) {
        Brush.verticalGradient(listOf(accentColor, tintColor))
    }

    Canvas(modifier = modifier.size(width, height)) {
        val count = 5
        val gap = size.width * 0.13f
        val barW = (size.width - gap * (count - 1)) / count
        val corner = CornerRadius(barW / 2f, barW / 2f)

        for (i in 0 until count) {
            val wave = (sin(phase * barSpeeds[i] + barPhases[i]) + 1f) * 0.5f
            val secondary = (sin(phase * 0.6f + barPhases[i] * 1.3f) + 1f) * 0.5f
            val fraction = if (isPlaying && !animationsFrozen) {
                0.24f + 0.76f * (wave * 0.72f + secondary * 0.28f)
            } else if (isPlaying) {
                0.52f
            } else {
                0.20f
            }
            val barH = (size.height * fraction).coerceAtLeast(barW)
            val x = i * (barW + gap)
            val y = (size.height - barH) / 2f

            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }
    }
}
