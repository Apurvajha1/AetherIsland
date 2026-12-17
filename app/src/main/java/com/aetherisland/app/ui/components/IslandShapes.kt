package com.aetherisland.app.ui.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive scalloped/starburst shape for album art
 * matching the hand-drawn music card design.
 */
class StarburstCookieShape(
    private val lobes: Int = 12,
    private val innerRadiusFraction: Float = 0.78f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = minOf(cx, cy)
        val innerR = outerR * innerRadiusFraction
        val steps = lobes * 8

        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val wave = (cos(lobes * angle) + 1.0) * 0.5
            val r = innerR + (outerR - innerR) * wave.toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
