package com.aetherisland.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modern colorful geometric shapes & translucent glass prism artwork.
 * Zero bitmaps, GPU-accelerated vector canvas at 120Hz.
 */
@Composable
fun ModernHeroShapes(
    primaryColor: Color = Color(0xFF38BDF8),
    secondaryColor: Color = Color(0xFFC084FC),
    tertiaryColor: Color = Color(0xFFFB7185),
    size: Dp = 140.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "prism_shapes")
    val drift by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    val rot by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rot"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Ambient radial glow backdrop
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    primaryColor.copy(alpha = 0.40f * alpha),
                    secondaryColor.copy(alpha = 0.22f * alpha),
                    Color.Transparent
                )
            ),
            radius = minOf(w, h) * 0.56f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Back rounded diamond
        rotate(degrees = 22f + rot, pivot = Offset(w * 0.36f, h * 0.44f)) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        secondaryColor.copy(alpha = 0.85f * alpha),
                        tertiaryColor.copy(alpha = 0.72f * alpha)
                    )
                ),
                topLeft = Offset(w * 0.16f, h * 0.22f + drift),
                size = Size(w * 0.42f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
        }

        // Vibrant floating circle
        drawCircle(
            brush = Brush.linearGradient(
                listOf(
                    tertiaryColor.copy(alpha = 0.90f * alpha),
                    Color(0xFFFBBF24).copy(alpha = 0.80f * alpha)
                )
            ),
            radius = w * 0.19f,
            center = Offset(w * 0.70f, h * 0.32f - drift)
        )

        // Foreground frosted glass rounded square
        rotate(degrees = -12f - rot * 0.5f, pivot = Offset(w * 0.56f, h * 0.62f)) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        primaryColor.copy(alpha = 0.88f * alpha),
                        Color(0xFF34D399).copy(alpha = 0.76f * alpha)
                    )
                ),
                topLeft = Offset(w * 0.34f, h * 0.42f - drift * 0.5f),
                size = Size(w * 0.44f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
        }

        // Crisp translucent white specular ring
        drawCircle(
            color = Color.White.copy(alpha = 0.55f * alpha),
            radius = w * 0.11f,
            center = Offset(w * 0.42f, h * 0.54f + drift * 0.4f)
        )
    }
}
