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
    'O' to Color(0xFF090D18),
    'B' to Color(0xFF334155),
    'L' to Color(0xFF64748B),
    'V' to Color(0xFF0F172A),
    'C' to Color(0xFF38BDF8),
    'W' to Color(0xFFF8FAFC),
    'P' to Color(0xFFA855F7),
    'A' to Color(0xFFFBBF24),
    'G' to Color(0xFF34D399),
    'R' to Color(0xFFF43F5E)
)

private val BaseWavingFrameA = listOf(
    ".......CC.......",
    ".......OO.......",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVCWVVWCVBO..",
    "..OBVCCVVCCVBO..",
    "..OBPVVVVVVPBO..",
    "..OBBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    ".CCOBBCCCCBBO...",
    ".O.OBBCCCCBBO...",
    "...OOBBBBBBOOO..",
    "....OO....OO....",
    "...OOO....OOO..."
)

private val BaseWavingFrameB = listOf(
    ".C.....CC.......",
    ".......OO.......",
    "....OOOOOOOO....",
    "...OLLLLLLLLO...",
    "..OLBBBBBBBBLO..",
    "..OBVVVVVVVVBO..",
    "..OBVCWVVWCVBO..",
    "..OBVCCVVCCVBO..",
    "..OBPVVVVVVPBO..",
    "..OBBBBBBBBBBO..",
    ".COOOOOOOOOOO...",
    ".O.OBBCCCCBBO...",
    "...OBBCCCCBBOO..",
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
    ".....PPPPPP.....",
    "....POOOOOOP....",
    "...POOOOOOOOP...",
    "..POLBBBBBBLLO..",
    "..POBVVVVVVVBO..",
    ".PPOBVCCVVCCBO..",
    ".PPOBVCWVVWCBO..",
    ".PPOBPVVVVVPBO..",
    "..POBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBPPPPBBO.C.",
    "..OOBBPPPPBBO.CC",
    "..O.OBBBBBBO..C.",
    "....OO....OO.CC.",
    "...OOO....OOO...",
    "................"
)

private val MusicFrameB = listOf(
    ".....CCCCCC.....",
    "....COOOOOOC....",
    "...COOOOOOOOC...",
    "..COLBBBBBBLLO..",
    "..COBVVVVVVVBO..",
    ".CCOBVCCVVCCBO..",
    ".CCOBVVVVVVVBO..",
    ".CCOBPVVVVVPBO..",
    "..COBBBBBBBBBO..",
    "...OOOOOOOOOO...",
    "...OBBCCCCBBO...",
    "..OOBBCCCCBBO.P.",
    "..O.OBBBBBBO..PP",
    "....OO....OO..P.",
    "...OOO....OOOPP.",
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
        val gridCount = 16
        val cell = floor(this.size.minDimension / gridCount)
        val offsetX = floor((this.size.width - cell * gridCount) / 2f)
        val yNudge = if (bobStep > 0.5f) -cell * 0.5f else 0f
        val offsetY = floor((this.size.height - cell * gridCount) / 2f + yNudge)

        // Subtle retro pixel shadow
        drawRect(
            color = Color(0x33000000),
            topLeft = Offset(offsetX + cell * 3f, offsetY + cell * 15.2f),
            size = Size(cell * 10f, cell * 0.9f)
        )

        for (y in sprite.indices) {
            val row = sprite[y]
            for (x in row.indices) {
                var ch = row[x]
                if (isBlinking == 1 && (y == 6 || y == 7) && (ch == 'C' || ch == 'W' || ch == 'G')) {
                    ch = if (y == 7) 'C' else 'V'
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
