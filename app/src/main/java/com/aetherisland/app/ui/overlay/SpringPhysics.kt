package com.aetherisland.app.ui.overlay

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Silky iOS 18-inspired fluid springs:
 * velvety organic expand with gentle cushion, crisp zero-jitter settle on collapse.
 */
object SpringPhysics {
    val ExpandWidthSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.80f,
        stiffness = 310f,
        visibilityThreshold = 0.2.dp
    )

    val ExpandHeightSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.80f,
        stiffness = 290f,
        visibilityThreshold = 0.2.dp
    )

    val CollapseSizeSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.88f,
        stiffness = 380f,
        visibilityThreshold = 0.2.dp
    )

    val PillFloatSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 420f
    )

    val ScrubberThicknessSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.72f,
        stiffness = 480f
    )

    val ColorSpec: SpringSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val RingerShakeSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.26f,
        stiffness = Spring.StiffnessHigh
    )
}
