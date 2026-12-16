package com.aetherisland.app.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val AetherFallbackDarkScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF003547),
    primaryContainer = Color(0xFF004D66),
    onPrimaryContainer = Color(0xFFC2E8FF),
    secondary = Color(0xFFD8B4FE),
    onSecondary = Color(0xFF3E1C59),
    secondaryContainer = Color(0xFF553371),
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = Color(0xFF86EFAC),
    onTertiary = Color(0xFF003919),
    background = Color(0xFF0A0B0F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF1D1E26),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF32343F)
)

private val AetherShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AetherIslandTheme(
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        AetherFallbackDarkScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = AetherShapes,
        content = content
    )
}
