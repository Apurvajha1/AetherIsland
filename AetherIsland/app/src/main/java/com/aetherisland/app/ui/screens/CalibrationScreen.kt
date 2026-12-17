package com.aetherisland.app.ui.screens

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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
            text = "Detected cutout offset: X=${islandState.cutoutCenterXOffsetPx}px, Top=${islandState.cutoutTopPx}px",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    IslandRepository.upsertActivity(
                        LiveActivity.HardwarePopup(
                            id = "calibration_preview",
                            eventType = SystemEventType.CHARGING_CONNECTED,
                            title = "Calibration Preview",
                            subtitle = "Adjusting 1px live",
                            batteryPercent = 92,
                            expiresAtMs = System.currentTimeMillis() + 8000L
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preview Pill")
            }
            OutlinedButton(
                onClick = { scope.launch { dataStore.resetCalibration() } },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.RestartAlt, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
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
                    onCheckedChange = { checked ->
                        scope.launch {
                            dataStore.updateConfig { it.copy(autoCenterCutout = checked) }
                        }
                    }
                )
            }
        }

        StepperCalibrationCard(
            label = "Horizontal Offset (X)",
            valueText = "${config.offsetX} px",
            value = config.offsetX.toFloat(),
            range = -200f..200f,
            onStep = { delta ->
                scope.launch {
                    dataStore.updateConfig { it.copy(offsetX = (it.offsetX + delta).coerceIn(-200, 200)) }
                }
            },
            onSlide = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(offsetX = v.roundToInt()) }
                }
            }
        )

        StepperCalibrationCard(
            label = "Vertical Offset (Y)",
            valueText = "${config.offsetY} px",
            value = config.offsetY.toFloat(),
            range = -60f..140f,
            onStep = { delta ->
                scope.launch {
                    dataStore.updateConfig { it.copy(offsetY = (it.offsetY + delta).coerceIn(-60, 140)) }
                }
            },
            onSlide = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(offsetY = v.roundToInt()) }
                }
            }
        )

        StepperCalibrationCard(
            label = "Compact Pill Width",
            valueText = "${config.compactWidthDp.roundToInt()} dp",
            value = config.compactWidthDp,
            range = 80f..240f,
            onStep = { delta ->
                scope.launch {
                    dataStore.updateConfig { it.copy(compactWidthDp = (it.compactWidthDp + delta).coerceIn(80f, 240f)) }
                }
            },
            onSlide = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(compactWidthDp = v.roundToInt().toFloat()) }
                }
            }
        )

        StepperCalibrationCard(
            label = "Compact Pill Height",
            valueText = "${config.compactHeightDp.roundToInt()} dp",
            value = config.compactHeightDp,
            range = 24f..54f,
            onStep = { delta ->
                scope.launch {
                    dataStore.updateConfig { it.copy(compactHeightDp = (it.compactHeightDp + delta).coerceIn(24f, 54f)) }
                }
            },
            onSlide = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(compactHeightDp = v.roundToInt().toFloat()) }
                }
            }
        )

        StepperCalibrationCard(
            label = "Corner Radius",
            valueText = "${config.cornerRadiusDp.roundToInt()} dp",
            value = config.cornerRadiusDp,
            range = 8f..36f,
            onStep = { delta ->
                scope.launch {
                    dataStore.updateConfig { it.copy(cornerRadiusDp = (it.cornerRadiusDp + delta).coerceIn(8f, 36f)) }
                }
            },
            onSlide = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(cornerRadiusDp = v.roundToInt().toFloat()) }
                }
            }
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
    onSlide: (Float) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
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
                valueRange = range
            )
        }
    }
}
