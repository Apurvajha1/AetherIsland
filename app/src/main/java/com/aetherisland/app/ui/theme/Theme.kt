package com.aetherisland.app.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aetherisland.app.domain.model.AppThemeId

private val PrismAuroraScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF062030),
    primaryContainer = Color(0xFF153455),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = Color(0xFFC084FC),
    onSecondary = Color(0xFF2B0F47),
    secondaryContainer = Color(0xFF3B1D5E),
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = Color(0xFFFB7185),
    onTertiary = Color(0xFF3E0A18),
    background = Color(0xFF090B16),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111527),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B213B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155)
)

private val SunsetCoralScheme = lightColorScheme(
    primary = Color(0xFFF43F5E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF6B0F23),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF3D2200),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF573300),
    tertiary = Color(0xFF8B5CF6),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFFF7F5),
    onBackground = Color(0xFF1F1618),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1618),
    surfaceVariant = Color(0xFFFCECE9),
    onSurfaceVariant = Color(0xFF634E50),
    outline = Color(0xFFEBD2CE)
)

private val OceanMintScheme = lightColorScheme(
    primary = Color(0xFF0EA5E9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF10B981),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFF6366F1),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF2FAF9),
    onBackground = Color(0xFF0F2024),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F2024),
    surfaceVariant = Color(0xFFE0F2F1),
    onSurfaceVariant = Color(0xFF425E61),
    outline = Color(0xFFC5E1E3)
)

private val LavenderPopScheme = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF3B0764),
    secondary = Color(0xFFEC4899),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFF14B8A6),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF7FF),
    onBackground = Color(0xFF1D152E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D152E),
    surfaceVariant = Color(0xFFF1EBFE),
    onSurfaceVariant = Color(0xFF564B70),
    outline = Color(0xFFDCD0F7)
)

private val AetherShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun schemeFor(themeId: AppThemeId): ColorScheme {
    val context = LocalContext.current
    return when (themeId) {
        AppThemeId.MATERIAL_YOU -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            dynamicDarkColorScheme(context)
        } else {
            PrismAuroraScheme
        }
        AppThemeId.PRISM_AURORA -> PrismAuroraScheme
        AppThemeId.SUNSET_CORAL -> SunsetCoralScheme
        AppThemeId.OCEAN_MINT -> OceanMintScheme
        AppThemeId.LAVENDER_POP -> LavenderPopScheme
    }
}

@Composable
fun AetherIslandTheme(
    themeId: AppThemeId = AppThemeId.MATERIAL_YOU,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = schemeFor(themeId),
        shapes = AetherShapes,
        content = content
    )
}
