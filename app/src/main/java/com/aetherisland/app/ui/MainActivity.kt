package com.aetherisland.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.aetherisland.app.data.datastore.SettingsDataStore
import com.aetherisland.app.domain.model.AppThemeId
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.SystemEventType
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.service.IslandAccessibilityService
import com.aetherisland.app.service.IslandNotificationListener
import com.aetherisland.app.ui.components.ModernHeroShapes
import com.aetherisland.app.ui.screens.AppFilterScreen
import com.aetherisland.app.ui.screens.CalibrationScreen
import com.aetherisland.app.ui.screens.OnboardingScreen
import com.aetherisland.app.ui.screens.PermissionsOnboardingScreen
import com.aetherisland.app.ui.theme.AetherIslandTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dataStore = SettingsDataStore(applicationContext)
        lifecycleScope.launch {
            dataStore.configFlow.collect { config ->
                IslandRepository.updateConfig(config)
            }
        }

        setContent {
            val islandState by IslandRepository.state.collectAsState()
            AetherIslandTheme(themeId = islandState.config.appTheme) {
                AetherIslandAppRoot()
            }
        }
    }
}

@Composable
private fun AetherIslandAppRoot() {
    val context = LocalContext.current
    val dataStore = remember { SettingsDataStore(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val state by IslandRepository.state.collectAsState()
    var replayOnboarding by remember { mutableStateOf(false) }

    if (!state.config.onboardingCompleted || replayOnboarding) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                OnboardingScreen(
                    onFinish = {
                        replayOnboarding = false
                        scope.launch {
                            dataStore.updateConfig { it.copy(onboardingCompleted = true) }
                        }
                    }
                )
            }
        }
    } else {
        AetherIslandMainScaffold(onReplayOnboarding = { replayOnboarding = true })
    }
}

@Composable
private fun AetherIslandMainScaffold(onReplayOnboarding: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ModernHeroShapes(
            primaryColor = MaterialTheme.colorScheme.primary,
            secondaryColor = MaterialTheme.colorScheme.secondary,
            tertiaryColor = MaterialTheme.colorScheme.tertiary,
            size = 280.dp,
            alpha = 0.16f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 0.dp)
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.Home, null) },
                        label = { Text("Modules") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Security, null) },
                        label = { Text("Setup") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.Tune, null) },
                        label = { Text("Calibrate") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Rounded.Apps, null) },
                        label = { Text("Apps") }
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.97f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                    },
                    label = "tab_transition"
                ) { tab ->
                    when (tab) {
                        0 -> ModulesHomeScreen(
                            onOpenSetup = { selectedTab = 1 },
                            onReplayOnboarding = onReplayOnboarding
                        )
                        1 -> PermissionsOnboardingScreen()
                        2 -> CalibrationScreen()
                        3 -> AppFilterScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun ModulesHomeScreen(
    onOpenSetup: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val dataStore = remember { SettingsDataStore(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val state by IslandRepository.state.collectAsState()
    val config = state.config

    val overlayActive = IslandAccessibilityService.isRunning()
    val listenerActive = IslandNotificationListener.isConnected()
    val allReady = overlayActive && listenerActive

    val heroContainerColor by animateColorAsState(
        targetValue = if (allReady) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hero_color"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AetherIsland",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onReplayOnboarding) {
                Text("Tour")
            }
        }

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = heroContainerColor),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ModernHeroShapes(
                        primaryColor = if (allReady) MaterialTheme.colorScheme.primary else Color(0xFFF59E0B),
                        secondaryColor = MaterialTheme.colorScheme.secondary,
                        tertiaryColor = MaterialTheme.colorScheme.tertiary,
                        size = 52.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (allReady) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (allReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (allReady) "Dynamic Island Active" else "Setup Required",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Overlay: ${if (overlayActive) "Running" else "Off"} · Listener: ${if (listenerActive) "Connected" else "Off"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!allReady) {
                        FilledTonalButton(onClick = onOpenSetup, modifier = Modifier.weight(1f)) {
                            Text("Complete Setup")
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            IslandRepository.upsertActivity(
                                LiveActivity.MediaPlayback(
                                    id = "demo_music_preview",
                                    packageName = context.packageName,
                                    title = "AetherWave",
                                    artist = "Material You v1.2.1",
                                    lyricLine = "Starburst art · 120Hz springs",
                                    isPlaying = true,
                                    positionMs = 42_000L,
                                    durationMs = 198_000L,
                                    lastPositionUpdateElapsedMs = android.os.SystemClock.elapsedRealtime()
                                )
                            )
                            IslandRepository.setExpanded(true)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Preview Music")
                    }
                    FilledTonalButton(
                        onClick = {
                            IslandRepository.upsertActivity(
                                LiveActivity.HardwarePopup(
                                    id = "demo_test",
                                    eventType = SystemEventType.CHARGING_CONNECTED,
                                    title = "AetherIsland v1.2.1",
                                    subtitle = "Material You · 120Hz",
                                    batteryPercent = 100,
                                    expiresAtMs = System.currentTimeMillis() + 3500L
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test Popup")
                    }
                }
            }
        }

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Color Theme", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeId.entries.forEach { t ->
                        FilterChip(
                            selected = config.appTheme == t,
                            onClick = { scope.launch { dataStore.updateConfig { it.copy(appTheme = t) } } },
                            label = { Text(t.displayName, maxLines = 1) }
                        )
                    }
                }
            }
        }

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Priority Order", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Calls always take top priority. Music stays above notifications and progress bars.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Calls", "Hardware", "Nav", "Music", "Timers", "Alerts", "Downloads").forEachIndexed { idx, label ->
                        Surface(
                            color = if (idx == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (idx == 0 || idx == 3) FontWeight.Bold else FontWeight.Medium,
                                color = if (idx == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (idx < 6) {
                            Text(">", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        FeatureToggleRow(
            icon = Icons.Rounded.ViewCarousel,
            title = "Enable Dynamic Island",
            subtitle = "Master switch for the status-bar overlay",
            checked = config.enabled,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enabled = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.ViewCarousel,
            title = "Split Dual-Pill Mode",
            subtitle = "Detached circular bubble 6dp apart when 2 activities run",
            checked = config.splitDualPill,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(splitDualPill = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.Vibration,
            title = "Haptic Ticks",
            subtitle = "Subtle tactile ticks when expanding, collapsing, or toggling favorites",
            checked = config.hapticsEnabled,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(hapticsEnabled = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.BlurOn,
            title = "RenderEffect Blur Halo",
            subtitle = "Soft Android 12+ album-art blur glow inside the expanded music card",
            checked = config.blurEffectsEnabled,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(blurEffectsEnabled = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.ScreenRotation,
            title = "Auto-Hide in Landscape",
            subtitle = "Automatically hides the pill during fullscreen video or gaming",
            checked = config.autoHideLandscape,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(autoHideLandscape = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.MusicNote,
            title = "Live Media & Lyrics Ticker",
            subtitle = "Starburst art, favorite heart, scrubber, and compact lyric/artist line",
            checked = config.enableMedia,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enableMedia = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.Call,
            title = "Calls & Chronometer",
            subtitle = "Highest-priority call controls with live MM:SS duration",
            checked = config.enableCalls,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enableCalls = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.Navigation,
            title = "Turn-by-Turn Navigation",
            subtitle = "Google Maps & Waze directional arrows, distance, and ETA",
            checked = config.enableNavigation,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enableNavigation = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.Timer,
            title = "Timers & Progress Rings",
            subtitle = "Live countdowns and circular download/delivery progress",
            checked = config.enableTimers,
            onToggle = { v ->
                scope.launch {
                    dataStore.updateConfig { it.copy(enableTimers = v, enableProgress = v) }
                }
            }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.Bolt,
            title = "Hardware Events",
            subtitle = "Charger wattage, Bluetooth earbuds, ringer mode, screen recording",
            checked = config.enableHardwareEvents,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enableHardwareEvents = v) } } }
        )

        FeatureToggleRow(
            icon = Icons.Rounded.NotificationsActive,
            title = "Notifications & Direct Reply",
            subtitle = "Expandable alerts with inline RemoteInput keyboard focus",
            checked = config.enableNotifications,
            onToggle = { v -> scope.launch { dataStore.updateConfig { it.copy(enableNotifications = v) } } }
        )

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "v1.2.1 (Build 4) · 100% On-Device · Zero ads",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FeatureToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "row_color"
    )

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val iconScale by animateFloatAsState(
                targetValue = if (checked) 1.08f else 0.94f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "icon_scale"
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (checked) 0.22f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onToggle)
        }
    }
}
