package com.aetherisland.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aetherisland.app.data.datastore.SettingsDataStore
import com.aetherisland.app.domain.model.IslandConfig
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.SystemEventType
import com.aetherisland.app.domain.repository.IslandRepository
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CalibrationScreen() {
    val context = LocalContext.current
    val dataStore = remember { SettingsDataStore(context) }
    val scope = rememberCoroutineScope()
    val islandState by IslandRepository.state.collectAsState()
    val config = islandState.config

    fun updateLive(transform: (IslandConfig) -> IslandConfig) {
        IslandRepository.updateConfig(transform(IslandRepository.state.value.config))
    }

    fun persist(transform: (IslandConfig) -> IslandConfig) {
        val next = transform(IslandRepository.state.value.config)
        IslandRepository.updateConfig(next)
        scope.launch { dataStore.updateConfig { next } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Cutout & Geometry Calibration",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Cutout offset: X=${islandState.cutoutCenterXOffsetPx}px · Status-bar barrier max: ${islandState.safeCompactMaxWidthDp.toInt()}dp",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    IslandRepository.upsertActivity(
                        LiveActivity.HardwarePopup(
                            id = "calibration_preview",
                            eventType = SystemEventType.CHARGING_CONNECTED,
                            title = "Preview",
                            subtitle = "Adjusting live",
                            batteryPercent = 92,
                            expiresAtMs = System.currentTimeMillis() + 10_000L
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pill")
            }
            FilledTonalButton(
                onClick = {
                    IslandRepository.upsertActivity(
                        LiveActivity.MediaPlayback(
                            id = "calibration_music_preview",
                            packageName = context.packageName,
                            title = "Midnight City (Preview)",
                            artist = "M83",
                            album = "Hurry Up, We're Dreaming",
                            isPlaying = true,
                            positionMs = 45_000L,
                            durationMs = 243_000L,
                            lastPositionUpdateElapsedMs = SystemClock.elapsedRealtime()
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.MusicNote, null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Music")
            }
            OutlinedButton(
                onClick = { scope.launch { dataStore.resetCalibration() } },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.RestartAlt, null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset")
            }
        }

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-Center Camera Cutout", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Uses DisplayCutout boundingRects automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = config.autoCenterCutout,
                    onCheckedChange = { checked -> persist { it.copy(autoCenterCutout = checked) } }
                )
            }
        }

        StepperCalibrationCard(
            label = "Camera Cutout Gap",
            valueText = "${config.cutoutGapDp.roundToInt()} dp",
            value = config.cutoutGapDp,
            range = 0f..90f,
            onStep = { delta -> persist { it.copy(cutoutGapDp = (it.cutoutGapDp + delta).coerceIn(0f, 90f)) } },
            onSlide = { v -> updateLive { it.copy(cutoutGapDp = v.roundToInt().toFloat()) } },
            onSlideFinished = { persist { it } }
        )

        StepperCalibrationCard(
            label = "Horizontal Offset (X)",
            valueText = "${config.offsetX} px",
            value = config.offsetX.toFloat(),
            range = -200f..200f,
            onStep = { delta -> persist { it.copy(offsetX = (it.offsetX + delta).coerceIn(-200, 200)) } },
            onSlide = { v -> updateLive { it.copy(offsetX = v.roundToInt()) } },
            onSlideFinished = { persist { it } }
        )

        StepperCalibrationCard(
            label = "Vertical Offset (Y)",
            valueText = "${config.offsetY} px",
            value = config.offsetY.toFloat(),
            range = -60f..140f,
            onStep = { delta -> persist { it.copy(offsetY = (it.offsetY + delta).coerceIn(-60, 140)) } },
            onSlide = { v -> updateLive { it.copy(offsetY = v.roundToInt()) } },
            onSlideFinished = { persist { it } }
        )

        StepperCalibrationCard(
            label = "Compact Wing Width",
            valueText = "${config.compactWidthDp.roundToInt()} dp",
            value = config.compactWidthDp,
            range = 80f..260f,
            onStep = { delta -> persist { it.copy(compactWidthDp = (it.compactWidthDp + delta).coerceIn(80f, 260f)) } },
            onSlide = { v -> updateLive { it.copy(compactWidthDp = v.roundToInt().toFloat()) } },
            onSlideFinished = { persist { it } }
        )

        StepperCalibrationCard(
            label = "Compact Pill Height",
            valueText = "${config.compactHeightDp.roundToInt()} dp",
            value = config.compactHeightDp,
            range = 24f..54f,
            onStep = { delta -> persist { it.copy(compactHeightDp = (it.compactHeightDp + delta).coerceIn(24f, 54f)) } },
            onSlide = { v -> updateLive { it.copy(compactHeightDp = v.roundToInt().toFloat()) } },
            onSlideFinished = { persist { it } }
        )

        StepperCalibrationCard(
            label = "Corner Radius",
            valueText = "${config.cornerRadiusDp.roundToInt()} dp",
            value = config.cornerRadiusDp,
            range = 8f..36f,
            onStep = { delta -> persist { it.copy(cornerRadiusDp = (it.cornerRadiusDp + delta).coerceIn(8f, 36f)) } },
            onSlide = { v -> updateLive { it.copy(cornerRadiusDp = v.roundToInt().toFloat()) } },
            onSlideFinished = { persist { it } }
        )
    }
}

@Composable
private fun StepperCalibrationCard(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onStep: (Int) -> Unit,
    onSlide: (Float) -> Unit,
    onSlideFinished: () -> Unit
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onStep(-1) }) {
                        Icon(Icons.Rounded.Remove, "Decrease")
                    }
                    Text(valueText, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onStep(1) }) {
                        Icon(Icons.Rounded.Add, "Increase")
                    }
                }
            }
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onSlide,
                onValueChangeFinished = onSlideFinished,
                valueRange = range
            )
        }
    }
}
