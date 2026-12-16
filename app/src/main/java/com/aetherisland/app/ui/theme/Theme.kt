package com.aetherisland.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aetherisland.app.domain.model.AppThemeId

private val SunlitClaudeScheme = lightColorScheme(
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

private val SakuraBlossomScheme = lightColorScheme(
    primary = Color(0xFFE11D48),
    onPrimary = Color(0xFFFFF5F7),
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF5B0B1E),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF4A0427),
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF5E0D36),
    tertiary = Color(0xFFD97757),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFFF5F7),
    onBackground = Color(0xFF26171C),
    surface = Color(0xFFFFFBFD),
    onSurface = Color(0xFF26171C),
    surfaceVariant = Color(0xFFFCE7EC),
    onSurfaceVariant = Color(0xFF6E515A),
    outline = Color(0xFFF3D0DA)
)

private val MatchaMorningScheme = lightColorScheme(
    primary = Color(0xFF2E8B6E),
    onPrimary = Color(0xFFF4FBF7),
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF3E2400),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF543500),
    tertiary = Color(0xFFD97757),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F8F4),
    onBackground = Color(0xFF17221B),
    surface = Color(0xFFFBFEFB),
    onSurface = Color(0xFF17221B),
    surfaceVariant = Color(0xFFE6F0E8),
    onSurfaceVariant = Color(0xFF4E6254),
    outline = Color(0xFFD2E2D5)
)

private val MidnightObsidianScheme = darkColorScheme(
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

fun schemeFor(themeId: AppThemeId): ColorScheme = when (themeId) {
    AppThemeId.SUNLIT_CLAUDE -> SunlitClaudeScheme
    AppThemeId.SAKURA_BLOSSOM -> SakuraBlossomScheme
    AppThemeId.MATCHA_MORNING -> MatchaMorningScheme
    AppThemeId.MIDNIGHT_OBSIDIAN -> MidnightObsidianScheme
}

@Composable
fun AetherIslandTheme(
    themeId: AppThemeId = AppThemeId.SUNLIT_CLAUDE,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = schemeFor(themeId),
        shapes = AetherShapes,
        content = content
    )
}
