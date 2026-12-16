package com.aetherisland.app.ui.overlay

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object SpringPhysics {
    val ExpandWidthSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.80f,
        stiffness = 420f,
        visibilityThreshold = 0.25.dp
    )

    val ExpandHeightSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.78f,
        stiffness = 380f,
        visibilityThreshold = 0.25.dp
    )

    val CollapseSizeSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.88f,
        stiffness = 500f,
        visibilityThreshold = 0.25.dp
    )

    val PillFloatSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.68f,
        stiffness = 520f
    )

    val ColorSpec: SpringSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val RingerShakeSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.24f,
        stiffness = Spring.StiffnessHigh
    )
}
