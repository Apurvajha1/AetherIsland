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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.floor

enum class MascotMood {
    WAVING,
    WARNING,
    SHIELD,
    MUSIC
}

private val PixelPalette = mapOf(
    'O' to Color(0xFF2B211B),
    'B' to Color(0xFFD97757),
    'L' to Color(0xFFF3A683),
    'V' to Color(0xFF231915),
    'S' to Color(0xFFFDE68A),
    'A' to Color(0xFFF59E0B),
    'W' to Color(0xFFFFFBF7),
    'P' to Color(0xFFE05D44),
    'G' to Color(0xFF2E8B6E),
    'R' to Color(0xFFDC2626)
)

private val BaseWavingFrameA = listOf(
    ".......SS.......",
    "..S....OO....S..",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVSWVVWSVBO..",
    "..OBVSSVVSSVBO..",
    "..OBPVVVVVVPBO..",
    "..OBBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    ".SSOBBAAAABBO...",
    ".O.OBBAAAABBO...",
    "...OOBBBBBBOOO..",
    "....OO....OO....",
    "...OOO....OOO..."
)

private val BaseWavingFrameB = listOf(
    ".S.....AA.....S.",
    ".......OO.......",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVSWVVWSVBO..",
    "..OBVSSVVSSVBO..",
    "..OBPVVVVVVPBO..",
    "..OBBBBBBBBBBO..",
    ".SOOOOOOOOOOO...",
    ".O.OBBAAAABBO...",
    "...OBBAAAABBOO..",
    "....OBBBBBBO.O..",
    "....OO....OO....",
    "...OOO....OOO..."
)

private val WarningFrame = listOf(
    ".......AA.......",
    ".......OO.......",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVAAVVAAVBO..",
    "..OBVAAVVAAVBO..",
    "..OBRVVVVVVRBO..",
    "..OBBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBAAAABBO.AA",
    "..OOBBAAAABBO.AA",
    "..O.OBBBBBBO..OO",
    "....OO....OO..AA",
    "...OOO....OOO..."
)

private val ShieldFrame = listOf(
    ".......GG.......",
    ".......OO.......",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVGWVVWGVBO..",
    "..OBVGGVVGGVBO..",
    "..OBPVVVVVVPBO..",
    "..OBBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBGGGGBBO.GG",
    "..OOBBGGGGBBOGWG",
    "..O.OBBBBBBO.GGG",
    "....OO....OO..G.",
    "...OOO....OOO..."
)

private val MusicFrameA = listOf(
    ".....AAAAAA.....",
    "....AOOOOOOA....",
    "...AOOOOOOOOA...",
    "..AOLBBBBBBLLO..",
    "..AOBVVVVVVVBO..",
    ".AAOBVSSVVSSBO..",
    ".AAOBVSWVVWSBO..",
    ".AAOBPVVVVVPBO..",
    "..AOBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBAAAABBO.S.",
    "..OOBBAAAABBO.SS",
    "..O.OBBBBBBO..S.",
    "....OO....OO.SS.",
    "...OOO....OOO...",
    "................"
)

private val MusicFrameB = listOf(
    ".....SSSSSS.....",
    "....SOOOOOOS....",
    "...SOOOOOOOOS...",
    "..SOLBBBBBBLLO..",
    "..SOBVVVVVVVBO..",
    ".SSOBVSSVVSSBO..",
    ".SSOBVVVVVVVBO..",
    ".SSOBPVVVVVPBO..",
    "..SOBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBSSSSBBO...",
    "..OOBBSSSSBBO.A.",
    "..O.OBBBBBBO..AA",
    "....OO....OO..A.",
    "...OOO....OOOAA.",
    "................"
)

@Composable
fun AetherMascot(
    mood: MascotMood = MascotMood.WAVING,
    size: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    var frameIndex by remember { mutableIntStateOf(0) }
    var isBlinking by remember { mutableIntStateOf(0) }

    LaunchedEffect(mood) {
        while (true) {
            delay(480L)
            frameIndex = (frameIndex + 1) % 2
            isBlinking = if ((0..7).random() == 0) 1 else 0
        }
    }

    val bobTransition = rememberInfiniteTransition(label = "pixel_bob")
    val bobStep by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobStep"
    )

    val sprite = when (mood) {
        MascotMood.WAVING -> if (frameIndex == 0) BaseWavingFrameA else BaseWavingFrameB
        MascotMood.WARNING -> WarningFrame
        MascotMood.SHIELD -> ShieldFrame
        MascotMood.MUSIC -> if (frameIndex == 0) MusicFrameA else MusicFrameB
    }

    Canvas(modifier = modifier.size(size)) {
        // Warm sunlit aura behind the pixel mascot
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color(0xFFFDE68A).copy(alpha = 0.55f),
                    Color(0xFFFDBA74).copy(alpha = 0.22f),
                    Color.Transparent
                )
            ),
            radius = this.size.minDimension * 0.54f
        )

        val gridCount = 16
        val cell = floor(this.size.minDimension / gridCount)
        val offsetX = floor((this.size.width - cell * gridCount) / 2f)
        val yNudge = if (bobStep > 0.5f) -cell * 0.5f else 0f
        val offsetY = floor((this.size.height - cell * gridCount) / 2f + yNudge)

        // Subtle warm ground shadow
        drawRect(
            color = Color(0x262B211B),
            topLeft = Offset(offsetX + cell * 3f, offsetY + cell * 15.2f),
            size = Size(cell * 10f, cell * 0.85f)
        )

        for (y in sprite.indices) {
            val row = sprite[y]
            for (x in row.indices) {
                var ch = row[x]
                if (isBlinking == 1 && (y == 6 || y == 7) && (ch == 'S' || ch == 'W' || ch == 'G')) {
                    ch = if (y == 7) 'A' else 'V'
                }
                val color = PixelPalette[ch] ?: continue
                drawRect(
                    color = color,
                    topLeft = Offset(offsetX + x * cell, offsetY + y * cell),
                    size = Size(cell + 0.4f, cell + 0.4f)
                )
            }
        }
    }
}
