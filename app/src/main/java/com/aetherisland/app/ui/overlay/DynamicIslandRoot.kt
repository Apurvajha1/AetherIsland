package com.aetherisland.app.ui.overlay

import android.content.res.Configuration
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.model.IslandState
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.ui.components.HapticHelper
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

internal val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

// Pure OLED Apple Dynamic Island pitch black + hairline graphite rim
private val AppleIslandBlack = Color(0xFF000000)
private val AppleIslandRim = Color(0xFF202227)

@Composable
fun DynamicIslandRoot(
    state: IslandState,
    visualExpanded: Boolean = state.mode == IslandMode.EXPANDED_CARD,
    windowIsWide: Boolean = false
) {
    if (state.mode == IslandMode.HIDDEN || state.primaryActivity == null) {
        return
    }

    val config = state.config
    val context = LocalContext.current
    val view = LocalView.current
    val configuration = LocalConfiguration.current

    if (config.autoHideLandscape && configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        return
    }

    val screenW = configuration.screenWidthDp.toFloat()
    val screenH = configuration.screenHeightDp.toFloat()

    val isExpanded = visualExpanded
    val isSplit = state.mode == IslandMode.SPLIT_DUAL_PILL && state.secondaryActivity != null
    val primary = state.primaryActivity
    val focusManager = LocalFocusManager.current

    val currentExpanded by rememberUpdatedState(isExpanded)
    val currentPrimaryId by rememberUpdatedState(primary.id)
    val currentHaptics by rememberUpdatedState(config.hapticsEnabled)
    var lastTapMs by remember { mutableLongStateOf(0L) }

    val safeCompactWidth = if (config.autoCenterCutout) {
        minOf(config.compactWidthDp, state.safeCompactMaxWidthDp)
    } else {
        config.compactWidthDp
    }

    val expandedWidth = (screenW - 20f).coerceIn(316f, 408f).dp
    // Generous height so the 64.dp art + scrubber + 48.dp transport bar never clip on 360x804dp phones
    val expandedMediaHeight = (screenH * 0.24f).coerceIn(194f, 214f).dp

    val targetWidth = if (isExpanded) expandedWidth else safeCompactWidth.dp
    val targetHeight = when {
        !isExpanded -> config.compactHeightDp.coerceAtLeast(34f).dp
        primary is LiveActivity.MediaPlayback -> expandedMediaHeight
        primary is LiveActivity.NotificationAlert -> if (primary.directReply != null) 196.dp else 144.dp
        primary is LiveActivity.ActiveCall -> 150.dp
        else -> 136.dp
    }
    val targetRadius = if (isExpanded) 38.dp else config.cornerRadiusDp.dp
    val targetPaddingH = if (isExpanded) 18.dp else 9.dp
    val targetPaddingV = if (isExpanded) 14.dp else 0.dp

    val widthSpec = if (isExpanded) SpringPhysics.ExpandWidthSpec else SpringPhysics.CollapseSizeSpec
    val heightSpec = if (isExpanded) SpringPhysics.ExpandHeightSpec else SpringPhysics.CollapseSizeSpec

    val animWidth by animateDpAsState(targetValue = targetWidth, animationSpec = widthSpec, label = "w")
    val animHeight by animateDpAsState(targetValue = targetHeight, animationSpec = heightSpec, label = "h")
    val animRadius by animateDpAsState(targetValue = targetRadius, animationSpec = widthSpec, label = "r")
    val animPaddingH by animateDpAsState(targetValue = targetPaddingH, animationSpec = widthSpec, label = "ph")
    val animPaddingV by animateDpAsState(targetValue = targetPaddingV, animationSpec = heightSpec, label = "pv")

    // When the WindowManager canvas is MATCH_PARENT (x=0), smoothly shift the compact pill to match
    // the exact cutout offset so there is zero horizontal jump at either end of the morph.
    val compactShiftPx = if (windowIsWide && !isExpanded) {
        (if (config.autoCenterCutout) state.cutoutCenterXOffsetPx else 0) + config.offsetX
    } else {
        0
    }
    val animShiftX by animateFloatAsState(
        targetValue = compactShiftPx.toFloat(),
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "shiftX"
    )

    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isExpanded) 0.945f else 1.0f,
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "press"
    )

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val smoothDragX by animateFloatAsState(targetValue = dragOffsetX, animationSpec = SpringPhysics.PillFloatSpec, label = "dx")
    val smoothDragY by animateFloatAsState(targetValue = dragOffsetY, animationSpec = SpringPhysics.PillFloatSpec, label = "dy")
    val swipeAlpha = (1f - (abs(smoothDragX) / 160f)).coerceIn(0.35f, 1f)

    // Stable pointerInput(Unit) — never cancelled or re-triggered on expand/collapse
    val stableTapModifier = Modifier.pointerInput(Unit) {
        detectTapGestures(
            onPress = {
                if (!currentExpanded) {
                    isPressed = true
                    try {
                        tryAwaitRelease()
                    } finally {
                        isPressed = false
                    }
                }
            },
            onTap = {
                val now = SystemClock.elapsedRealtime()
                if (now - lastTapMs < 280L) return@detectTapGestures
                lastTapMs = now
                if (!currentExpanded) {
                    HapticHelper.tick(context, currentHaptics, view)
                    IslandRepository.setExpanded(true)
                }
            },
            onLongPress = {
                val now = SystemClock.elapsedRealtime()
                if (now - lastTapMs < 280L) return@detectTapGestures
                lastTapMs = now
                if (!currentExpanded) {
                    HapticHelper.click(context, currentHaptics, view)
                    IslandRepository.setExpanded(true)
                }
            }
        )
    }

    val stableDragModifier = Modifier
        .pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    if (!currentExpanded && abs(dragOffsetX) > 90f) {
                        HapticHelper.click(context, currentHaptics, view)
                        IslandRepository.removeActivity(currentPrimaryId)
                    }
                    dragOffsetX = 0f
                    dragOffsetY = 0f
                },
                onDragCancel = {
                    dragOffsetX = 0f
                    dragOffsetY = 0f
                },
                onDrag = { change, dragAmount ->
                    if (!currentExpanded) {
                        change.consume()
                        dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-160f, 160f)
                    }
                }
            )
        }
        .pointerInput(Unit) {
            detectVerticalDragGestures(
                onDragEnd = {
                    if (currentExpanded && dragOffsetY < -36f) {
                        val now = SystemClock.elapsedRealtime()
                        if (now - lastTapMs >= 280L) {
                            lastTapMs = now
                            HapticHelper.tick(context, currentHaptics, view)
                            focusManager.clearFocus()
                            IslandRepository.setInlineReplyFocused(false)
                            IslandRepository.setExpanded(false)
                        }
                    }
                    dragOffsetY = 0f
                },
                onDragCancel = { dragOffsetY = 0f },
                onVerticalDrag = { change, dragAmount ->
                    if (currentExpanded && (dragAmount < 0f || dragOffsetY < 0f)) {
                        change.consume()
                        dragOffsetY = (dragOffsetY + dragAmount).coerceIn(-80f, 0f)
                    }
                }
            )
        }

    LaunchedEffect(state.mode) {
        if (state.mode != IslandMode.EXPANDED_CARD) {
            focusManager.clearFocus()
            IslandRepository.setInlineReplyFocused(false)
        }
    }

    LaunchedEffect(primary.id) {
        if (primary is LiveActivity.HardwarePopup) {
            val remaining = (primary.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(800L)
            delay(remaining)
            IslandRepository.removeActivity(primary.id)
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(top = 2.dp)
                .offset { IntOffset((smoothDragX + animShiftX).roundToInt(), smoothDragY.roundToInt()) }
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    alpha = swipeAlpha
                }
                .then(stableTapModifier)
                .then(stableDragModifier)
        ) {
            val pillShape = RoundedCornerShape(animRadius)

            // True pitch-black OLED Apple Dynamic Island with subtle hairline graphite rim
            Box(
                modifier = Modifier
                    .size(animWidth, animHeight)
                    .clip(pillShape)
                    .background(AppleIslandBlack)
                    .border(
                        width = 0.75.dp,
                        color = AppleIslandRim,
                        shape = pillShape
                    )
                    .padding(
                        horizontal = animPaddingH,
                        vertical = animPaddingV
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = isExpanded,
                    transitionSpec = {
                        fadeIn(tween(150, delayMillis = 45, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(65, easing = FastOutSlowInEasing))
                    },
                    contentAlignment = Alignment.Center,
                    label = "island_expand_state"
                ) { expanded ->
                    if (expanded) {
                        ExpandedActivityHost(
                            activity = primary,
                            animationsFrozen = state.animationsFrozen,
                            hapticsEnabled = config.hapticsEnabled,
                            blurEnabled = config.blurEffectsEnabled,
                            onClose = {
                                val now = SystemClock.elapsedRealtime()
                                if (now - lastTapMs < 280L) return@ExpandedActivityHost
                                lastTapMs = now
                                HapticHelper.tick(context, config.hapticsEnabled, view)
                                focusManager.clearFocus()
                                IslandRepository.setInlineReplyFocused(false)
                                IslandRepository.setExpanded(false)
                            }
                        )
                    } else {
                        CompactPillContent(
                            activity = primary,
                            cutoutGapDp = config.cutoutGapDp.dp,
                            animationsFrozen = state.animationsFrozen
                        )
                    }
                }
            }

            // Detached pure-black Apple satellite bubble for dual live activities
            AnimatedVisibility(
                visible = isSplit && !isExpanded && state.secondaryActivity != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.4f),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.4f)
            ) {
                val sec = state.secondaryActivity
                if (sec != null) {
                    Row {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(config.compactHeightDp.coerceAtLeast(34f).dp)
                                .clip(CircleShape)
                                .background(AppleIslandBlack)
                                .border(0.75.dp, AppleIslandRim, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            SatelliteMiniIcon(sec, state.animationsFrozen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SatelliteMiniIcon(activity: LiveActivity, animationsFrozen: Boolean) {
    when (activity) {
        is LiveActivity.MediaPlayback -> WaveformVisualizer(
            isPlaying = activity.isPlaying,
            animationsFrozen = animationsFrozen,
            tintColor = Color(activity.dominantColor),
            accentColor = Color(activity.accentColor),
            width = 16.dp,
            height = 11.dp
        )
        is LiveActivity.ActiveCall -> Icon(Icons.Rounded.Call, null, tint = Color(0xFF30D158), modifier = Modifier.size(14.dp))
        is LiveActivity.TimerChronometer -> Icon(Icons.Rounded.Timer, null, tint = Color(0xFFFF9F0A), modifier = Modifier.size(14.dp))
        is LiveActivity.Navigation -> Icon(directionIcon(activity.direction), null, tint = Color(0xFF0A84FF), modifier = Modifier.size(14.dp))
        is LiveActivity.HardwarePopup -> Icon(hardwareIcon(activity.eventType), null, tint = Color(activity.accentColor), modifier = Modifier.size(14.dp))
        is LiveActivity.ProgressTask -> CircularProgressIndicator(
            progress = { if (activity.maxProgress > 0) activity.progress.toFloat() / activity.maxProgress else 0f },
            modifier = Modifier.size(14.dp),
            strokeWidth = 2.dp,
            color = Color(0xFF0A84FF)
        )
        is LiveActivity.NotificationAlert -> Icon(Icons.Rounded.Notifications, null, tint = Color(activity.accentColor), modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun ExpandedActivityHost(
    activity: LiveActivity,
    animationsFrozen: Boolean,
    hapticsEnabled: Boolean,
    blurEnabled: Boolean,
    onClose: () -> Unit
) {
    when (activity) {
        is LiveActivity.ActiveCall -> ExpandedCallContent(activity, onClose)
        is LiveActivity.MediaPlayback -> ExpandedMediaCard(activity, animationsFrozen, hapticsEnabled, blurEnabled, onClose)
        is LiveActivity.Navigation -> ExpandedNavigationContent(activity, onClose)
        is LiveActivity.TimerChronometer -> ExpandedTimerContent(activity, onClose)
        is LiveActivity.ProgressTask -> ExpandedProgressContent(activity, onClose)
        is LiveActivity.HardwarePopup -> ExpandedHardwareContent(activity, onClose)
        is LiveActivity.NotificationAlert -> ExpandedNotificationContent(activity, onClose)
    }
}
