package com.aetherisland.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Warm Sunlit Terracotta & Cream palette inspired by warm editorial interfaces
private val SunlitLightScheme = lightColorScheme(
    primary = Color(0xFFD97757),
    onPrimary = Color(0xFFFFFBF7),
    primaryContainer = Color(0xFFFBE5DA),
    onPrimaryContainer = Color(0xFF5C2312),
    secondary = Color(0xFFE59A23),
    onSecondary = Color(0xFF3E2400),
    secondaryContainer = Color(0xFFFEF0C7),
    onSecondaryContainer = Color(0xFF543500),
    tertiary = Color(0xFF2E8B6E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF6F0),
    onBackground = Color(0xFF1F1B18),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1F1B18),
    surfaceVariant = Color(0xFFF1EAE0),
    onSurfaceVariant = Color(0xFF635A51),
    outline = Color(0xFFE2D7C8)
)

private val AetherShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AetherIslandTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SunlitLightScheme,
        shapes = AetherShapes,
        content = content
    )
}
