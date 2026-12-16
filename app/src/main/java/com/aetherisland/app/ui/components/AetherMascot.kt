package com.aetherisland.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aetherisland.app.domain.model.AnimeMascotId
import kotlinx.coroutines.delay
import kotlin.math.floor

enum class MascotMood {
    WAVING,
    WARNING,
    SHIELD,
    MUSIC
}

// 24x24 detailed pixel-art anime girl sprite
// O = outline, H = hair main, h = hair highlight, d = hair shadow
// S = skin, s = skin shadow, E = eye iris, e = eye dark, W = eye shine
// C = cheek blush, R = ribbon/hairpin/headphones, B = outfit main, b = outfit accent, K = sparkle/note
private val AnimeGirlSprite24 = listOf(
    ".......OOOOOOOOOO.......",
    ".....OOHHHHHHHHHHOO.....",
    "....OHHhHHHHHHHHHhHO....",
    "...OHHhHHHHHHHHHHHhHO...",
    "..OHHHhHHHHHHHHHHHhHHO..",
    "..OHHRRHHHHHHHHHHHRHHO..",
    ".OHHHRRHHSSSSSSSHHHHHO..",
    ".OHHHHHSSsSSSSSsSSHHHO..",
    ".OHHHHSSWWWWSSWWWWSSHO..",
    ".OHHHHSSWEeeSSWEeeSSHO..",
    ".OHdHHSSSEeESSEeESSSHO..",
    ".OHdHHSSCCSSSSSSCCSSHO..",
    ".OHdHHHSSSSSSSSSSSSSHO..",
    "..OdHHHHSSSsSSsSSSSHO...",
    "..OdHHHHHOSSSSSSOOHHO...",
    "...OdddOOBBBBBBBBOOHO...",
    "....OOOOBBbbBbbBBBOOO...",
    "...OOBBBBBbBBBbBBBBBOO..",
    "..OBBBSSBBBBBBBBBSSBBBO.",
    "..OSSSO.OBBBBBBBBO.OSSO.",
    "...OOO..OBBBBBBBBO..OOO.",
    "........OBBBOOBBBO......",
    "........OSSSOOSSSO......",
    "........OOOO..OOOO......"
)

private val AnimeGirlMusicOverlay24 = listOf(
    ".....RRRRRRRRRRRRRR.....",
    "....R..............R....",
    "...R................R...",
    "..RR................RR..",
    "..RR................RR..",
    "..RR................RR..",
    "....................K...",
    "...................KK...",
    "....................K..."
)

private fun paletteFor(mascot: AnimeMascotId, mood: MascotMood): Map<Char, Color> {
    val moodRibbon = when (mood) {
        MascotMood.WARNING -> Color(0xFFF59E0B)
        MascotMood.SHIELD -> Color(0xFF2E8B6E)
        else -> null
    }
    return when (mascot) {
        AnimeMascotId.HINATA -> mapOf(
            'O' to Color(0xFF2C1E18),
            'H' to Color(0xFFD97757),
            'h' to Color(0xFFFDE68A),
            'd' to Color(0xFFA64B30),
            'S' to Color(0xFFFFE5D4),
            's' to Color(0xFFF3C6AE),
            'E' to Color(0xFFD97706),
            'e' to Color(0xFF451A03),
            'W' to Color(0xFFFFFFFF),
            'C' to Color(0xFFFB7185),
            'R' to (moodRibbon ?: Color(0xFFFBBF24)),
            'B' to Color(0xFFFAF0E6),
            'b' to Color(0xFFD97757),
            'K' to Color(0xFFF59E0B)
        )
        AnimeMascotId.SAKURA -> mapOf(
            'O' to Color(0xFF2E1824),
            'H' to Color(0xFFF472B6),
            'h' to Color(0xFFFBCFE8),
            'd' to Color(0xFFDB2777),
            'S' to Color(0xFFFFE8EA),
            's' to Color(0xFFF6C6CE),
            'E' to Color(0xFFE11D48),
            'e' to Color(0xFF4C0519),
            'W' to Color(0xFFFFFFFF),
            'C' to Color(0xFFFB7185),
            'R' to (moodRibbon ?: Color(0xFFFB7185)),
            'B' to Color(0xFFFFF1F2),
            'b' to Color(0xFFE11D48),
            'K' to Color(0xFFF472B6)
        )
        AnimeMascotId.SORA -> mapOf(
            'O' to Color(0xFF111827),
            'H' to Color(0xFF38BDF8),
            'h' to Color(0xFFBAE6FD),
            'd' to Color(0xFF0284C7),
            'S' to Color(0xFFFFE4D6),
            's' to Color(0xFFF0C4B0),
            'E' to Color(0xFF0284C7),
            'e' to Color(0xFF0C4A6E),
            'W' to Color(0xFFFFFFFF),
            'C' to Color(0xFFF472B6),
            'R' to (moodRibbon ?: Color(0xFFA855F7)),
            'B' to Color(0xFF1E293B),
            'b' to Color(0xFF38BDF8),
            'K' to Color(0xFF38BDF8)
        )
    }
}

@Composable
fun AetherMascot(
    mood: MascotMood = MascotMood.WAVING,
    mascotId: AnimeMascotId = AnimeMascotId.HINATA,
    size: Dp = 128.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    var isBlinking by remember { mutableIntStateOf(0) }
    var sparkleFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(mood, mascotId) {
        while (true) {
            delay(520L)
            sparkleFrame = (sparkleFrame + 1) % 2
            isBlinking = if ((0..7).random() == 0) 1 else 0
        }
    }

    val bobTransition = rememberInfiniteTransition(label = "anime_bob")
    val bobStep by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobStep"
    )

    val palette = remember(mascotId, mood) { paletteFor(mascotId, mood) }
    val auraColor = palette['h'] ?: Color(0xFFFDE68A)

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { this.alpha = alpha }
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    auraColor.copy(alpha = 0.45f),
                    (palette['H'] ?: Color(0xFFD97757)).copy(alpha = 0.14f),
                    Color.Transparent
                )
            ),
            radius = this.size.minDimension * 0.52f
        )

        val gridCount = 24
        val cell = floor(this.size.minDimension / gridCount)
        val offsetX = floor((this.size.width - cell * gridCount) / 2f)
        val yNudge = if (bobStep > 0.5f) -cell * 0.4f else 0f
        val offsetY = floor((this.size.height - cell * gridCount) / 2f + yNudge)

        for (y in AnimeGirlSprite24.indices) {
            val row = AnimeGirlSprite24[y]
            for (x in row.indices) {
                var ch = row[x]
                if (isBlinking == 1 && (y == 8 || y == 9) && (ch == 'W' || ch == 'E' || ch == 'e')) {
                    ch = if (y == 9) 'O' else 'S'
                }
                val color = palette[ch] ?: continue
                drawRect(
                    color = color,
                    topLeft = Offset(offsetX + x * cell, offsetY + y * cell),
                    size = Size(cell + 0.35f, cell + 0.35f)
                )
            }
        }

        if (mood == MascotMood.MUSIC) {
            for (y in AnimeGirlMusicOverlay24.indices) {
                val row = AnimeGirlMusicOverlay24[y]
                for (x in row.indices) {
                    val ch = row[x]
                    val color = palette[ch] ?: continue
                    val noteY = if (ch == 'K' && sparkleFrame == 1) y - 1 else y
                    if (noteY >= 0) {
                        drawRect(
                            color = color,
                            topLeft = Offset(offsetX + x * cell, offsetY + noteY * cell),
                            size = Size(cell + 0.35f, cell + 0.35f)
                        )
                    }
                }
            }
        }
    }
}
