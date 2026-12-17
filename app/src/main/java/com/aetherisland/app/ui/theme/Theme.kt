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

private val LiquidGlassScheme = darkColorScheme(
    primary = Color(0xFF67E8F9),
    onPrimary = Color(0xFF05242B),
    primaryContainer = Color(0xFF163240),
    onPrimaryContainer = Color(0xFFCFFAFE),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1F1147),
    secondaryContainer = Color(0xFF282047),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E1F),
    background = Color(0xFF07090F),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111622),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1B2335),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF3A455C)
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
        AppThemeId.LIQUID_GLASS -> LiquidGlassScheme
    }
}

@Composable
fun AetherIslandTheme(
    themeId: AppThemeId = AppThemeId.PRISM_AURORA,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = schemeFor(themeId),
        shapes = AetherShapes,
        content = content
    )
}
