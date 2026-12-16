package com.aetherisland.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

enum class MascotMood {
    WAVING,
    WARNING,
    SHIELD,
    MUSIC
}

@Composable
fun AetherMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp
) {
    val transition = rememberInfiniteTransition(label = "mascot")
    val floatY by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    val waveAngle by transition.animateFloat(
        initialValue = -10f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200L)
            isBlinking = true
            delay(130L)
            isBlinking = false
        }
    }

    val primaryAccent = when (mood) {
        MascotMood.WAVING -> Color(0xFF38BDF8)
        MascotMood.WARNING -> Color(0xFFF59E0B)
        MascotMood.SHIELD -> Color(0xFF22C55E)
        MascotMood.MUSIC -> Color(0xFFA855F7)
    }
    val secondaryAccent = when (mood) {
        MascotMood.WAVING -> Color(0xFFA855F7)
        MascotMood.WARNING -> Color(0xFFEF4444)
        MascotMood.SHIELD -> Color(0xFF38BDF8)
        MascotMood.MUSIC -> Color(0xFF38BDF8)
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f + floatY)

        // Ambient aura behind Aether
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAccent.copy(alpha = glowPulse * 0.45f), Color.Transparent),
                center = center,
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = center
        )

        // Antenna / Halo orb
        val antennaBase = Offset(center.x, center.y - h * 0.20f)
        val antennaTip = Offset(center.x, center.y - h * 0.34f)
        drawLine(
            color = primaryAccent.copy(alpha = 0.7f),
            start = antennaBase,
            end = antennaTip,
            strokeWidth = w * 0.025f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = primaryAccent,
            radius = w * 0.055f,
            center = antennaTip
        )

        // Cute floating pill-shaped body
        val bodyW = w * 0.68f
        val bodyH = h * 0.40f
        val bodyLeft = center.x - bodyW / 2f
        val bodyTop = center.y - bodyH / 2f
        val corner = CornerRadius(bodyH / 2f, bodyH / 2f)

        drawRoundRect(
            color = Color(0xFF040508),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = corner
        )

        // Gradient rim around body
        drawRoundRect(
            brush = Brush.linearGradient(listOf(primaryAccent, secondaryAccent)),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = corner,
            style = Stroke(width = w * 0.03f)
        )

        // Expressive eyes
        val eyeY = center.y - bodyH * 0.05f
        val eyeOffsetX = bodyW * 0.19f
        val eyeRadius = w * 0.052f
        val eyeHeight = if (isBlinking) w * 0.015f else eyeRadius * 2.2f

        for (dir in listOf(-1f, 1f)) {
            val ex = center.x + dir * eyeOffsetX
            drawRoundRect(
                color = primaryAccent,
                topLeft = Offset(ex - eyeRadius, eyeY - eyeHeight / 2f),
                size = Size(eyeRadius * 2f, eyeHeight),
                cornerRadius = CornerRadius(eyeRadius, eyeRadius)
            )
        }

        // Mood-specific mouth / accessory
        val mouthY = center.y + bodyH * 0.20f
        when (mood) {
            MascotMood.WAVING -> {
                drawArc(
                    color = Color.White,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x - w * 0.07f, mouthY - w * 0.04f),
                    size = Size(w * 0.14f, w * 0.08f),
                    style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                )
                // Little waving arm on right
                val armStart = Offset(bodyLeft + bodyW + w * 0.02f, center.y)
                val armEnd = Offset(bodyLeft + bodyW + w * 0.11f, center.y - h * 0.08f + waveAngle * 0.4f)
                drawLine(
                    color = primaryAccent,
                    start = armStart,
                    end = armEnd,
                    strokeWidth = w * 0.035f,
                    cap = StrokeCap.Round
                )
            }
            MascotMood.WARNING -> {
                drawLine(
                    color = Color(0xFFFCD34D),
                    start = Offset(center.x - w * 0.06f, mouthY),
                    end = Offset(center.x + w * 0.06f, mouthY),
                    strokeWidth = w * 0.026f,
                    cap = StrokeCap.Round
                )
            }
            MascotMood.SHIELD -> {
                drawArc(
                    color = Color(0xFF4ADE80),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x - w * 0.06f, mouthY - w * 0.03f),
                    size = Size(w * 0.12f, w * 0.07f),
                    style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                )
            }
            MascotMood.MUSIC -> {
                // Headphones band + earcups
                drawArc(
                    color = secondaryAccent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(bodyLeft - w * 0.03f, bodyTop - h * 0.11f),
                    size = Size(bodyW + w * 0.06f, bodyH * 0.9f),
                    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                )
                drawCircle(secondaryAccent, radius = w * 0.055f, center = Offset(bodyLeft - w * 0.02f, center.y))
                drawCircle(primaryAccent, radius = w * 0.055f, center = Offset(bodyLeft + bodyW + w * 0.02f, center.y))
            }
        }
    }
}
