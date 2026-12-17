package com.aetherisland.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.ui.components.ModernHeroShapes

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed organic flowing shapes framing the background behind all text
        val bgTransition = rememberInfiniteTransition(label = "bg_drift")
        val driftY by bgTransition.animateFloat(
            initialValue = -14f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "drift_y"
        )
        Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { translationY = driftY }) {
            val w = size.width
            val h = size.height

            val topWave = Path().apply {
                moveTo(w * 0.38f, 0f)
                cubicTo(w * 0.25f, h * 0.16f, w * 0.62f, h * 0.22f, w, h * 0.18f)
                lineTo(w, 0f)
                close()
            }
            drawPath(topWave, color = primaryColor.copy(alpha = 0.14f))

            val lowerSweep = Path().apply {
                moveTo(0f, h * 0.56f)
                cubicTo(w * 0.48f, h * 0.52f, w * 0.72f, h * 0.74f, w * 0.58f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(lowerSweep, color = secondaryColor.copy(alpha = 0.12f))

            val accentCorner = Path().apply {
                moveTo(w * 0.68f, h)
                quadraticTo(w * 0.76f, h * 0.76f, w, h * 0.70f)
                lineTo(w, h)
                close()
            }
            drawPath(accentCorner, color = tertiaryColor.copy(alpha = 0.16f))

            val ribbonLine = Path().apply {
                moveTo(w * 0.55f, 0f)
                cubicTo(w * 0.42f, h * 0.24f, w * 0.90f, h * 0.34f, w, h * 0.46f)
            }
            drawPath(
                ribbonLine,
                color = primaryColor.copy(alpha = 0.22f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
            val bottomLine = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.36f, h * 0.60f, w * 0.58f, h * 0.80f, w * 0.44f, h)
            }
            drawPath(
                bottomLine,
                color = tertiaryColor.copy(alpha = 0.22f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step ${step + 1} of $totalSteps",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onFinish) {
                        Text("Skip")
                    }
                }
                LinearProgressIndicator(
                    progress = { (step + 1).toFloat() / totalSteps },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (currentStep) {
                        0 -> {
                            ModernHeroShapes(
                                primaryColor = MaterialTheme.colorScheme.primary,
                                secondaryColor = MaterialTheme.colorScheme.secondary,
                                tertiaryColor = MaterialTheme.colorScheme.tertiary,
                                size = 148.dp
                            )
                            Text(
                                text = "Welcome to AetherIsland",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Your zero-ad, open-source Dynamic Island for Android 10–16 with Material You themes, starburst media art, priority alerts, and 120Hz spring physics.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            ElevatedCard(
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "100% offline & private — zero ads, zero trackers, zero internet permission.",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        1 -> {
                            ModernHeroShapes(
                                primaryColor = Color(0xFFF59E0B),
                                secondaryColor = Color(0xFFF43F5E),
                                tertiaryColor = Color(0xFFFBBF24),
                                size = 132.dp
                            )
                            Text(
                                text = "Important Warnings",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            ElevatedCard(
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.WarningAmber, null, tint = Color(0xFFF59E0B))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Android 14–16 Restricted Settings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Text(
                                        "Sideloaded APKs have Accessibility & Notification Access greyed out by default. Open App Info -> 3-dot menu -> Allow restricted settings.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        OutlinedButton(onClick = {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        }) {
                                            Icon(Icons.Rounded.Security, null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Open App Info")
                                        }
                                    }
                                }
                            }
                            ElevatedCard(
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Text(
                                    text = "Experimental software: Overlay alignment and OEM battery killers (MIUI, HyperOS, OneUI, ColorOS) vary by device. Grant Unrestricted Battery in the next step.",
                                    modifier = Modifier.padding(14.dp),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        2 -> {
                            ModernHeroShapes(
                                primaryColor = Color(0xFF10B981),
                                secondaryColor = Color(0xFF38BDF8),
                                tertiaryColor = Color(0xFF6366F1),
                                size = 116.dp
                            )
                            Text(
                                text = "Quick System Bindings",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("1. Enable Accessibility Overlay")
                            }
                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("2. Enable Notification & Media Listener")
                            }
                            FilledTonalButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("3. Allow Unrestricted Battery")
                            }
                        }

                        3 -> {
                            ModernHeroShapes(
                                primaryColor = Color(0xFF8B5CF6),
                                secondaryColor = Color(0xFFEC4899),
                                tertiaryColor = Color(0xFF38BDF8),
                                size = 132.dp
                            )
                            Text(
                                text = "Ready to Launch!",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Tap Preview Music below to test your Dynamic Island around the camera cutout, then fine-tune in the Calibrate tab anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            FilledTonalButton(
                                onClick = {
                                    IslandRepository.upsertActivity(
                                        LiveActivity.MediaPlayback(
                                            id = "onboarding_music_preview",
                                            packageName = context.packageName,
                                            title = "AetherWave (Preview)",
                                            artist = "AetherIsland",
                                            album = "Material You Edition",
                                            lyricLine = "Smooth 120Hz spring motion",
                                            isPlaying = true,
                                            positionMs = 30_000L,
                                            durationMs = 195_000L,
                                            lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.MusicNote, null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview Music Pill")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { step-- }) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++ else onFinish()
                    }
                ) {
                    Text(if (step < totalSteps - 1) "Next" else "Get Started")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        if (step < totalSteps - 1) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Check,
                        null
                    )
                }
            }
        }
    }
}
