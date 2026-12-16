package com.aetherisland.app.ui.overlay

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

object SpringPhysics {
    val PillSizeSpec: SpringSpec<Dp> = spring(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    val PillFloatSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.70f,
        stiffness = 400f
    )

    val ColorSpec: SpringSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val RingerShakeSpec: SpringSpec<Float> = spring(
        dampingRatio = 0.22f,
        stiffness = Spring.StiffnessHigh
    )
}
