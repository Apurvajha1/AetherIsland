package com.aetherisland.app.ui.overlay

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun DynamicIslandRoot(state: IslandState) {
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

    val isExpanded = state.mode == IslandMode.EXPANDED_CARD
    val isSplit = state.mode == IslandMode.SPLIT_DUAL_PILL && state.secondaryActivity != null
    val primary = state.primaryActivity
    val focusManager = LocalFocusManager.current
    val scheme = MaterialTheme.colorScheme

    val safeCompactWidth = if (config.autoCenterCutout) {
        minOf(config.compactWidthDp, state.safeCompactMaxWidthDp)
    } else {
        config.compactWidthDp
    }

    val expandedWidth = (screenW - 24f).coerceIn(304f, 396f).dp
    val expandedMediaHeight = (screenH * 0.24f).coerceIn(194f, 224f).dp

    val targetWidth = when (state.mode) {
        IslandMode.EXPANDED_CARD -> expandedWidth
        else -> safeCompactWidth.dp
    }
    val targetHeight = when (state.mode) {
        IslandMode.EXPANDED_CARD -> when (primary) {
            is LiveActivity.MediaPlayback -> expandedMediaHeight
            is LiveActivity.NotificationAlert -> if (primary.directReply != null) 192.dp else 142.dp
            is LiveActivity.ActiveCall -> 152.dp
            else -> 140.dp
        }
        else -> config.compactHeightDp.dp
    }
    val targetRadius = if (isExpanded) 32.dp else config.cornerRadiusDp.dp
    val targetPaddingH = if (isExpanded) 16.dp else 10.dp
    val targetPaddingV = if (isExpanded) 12.dp else 3.dp
    val targetBorderW = if (isExpanded) 1.5.dp else 1.dp

    val widthSpec = if (isExpanded) SpringPhysics.ExpandWidthSpec else SpringPhysics.CollapseSizeSpec
    val heightSpec = if (isExpanded) SpringPhysics.ExpandHeightSpec else SpringPhysics.CollapseSizeSpec

    val animWidth by animateDpAsState(targetValue = targetWidth, animationSpec = widthSpec, label = "w")
    val animHeight by animateDpAsState(targetValue = targetHeight, animationSpec = heightSpec, label = "h")
    val animRadius by animateDpAsState(targetValue = targetRadius, animationSpec = widthSpec, label = "r")
    val animPaddingH by animateDpAsState(targetValue = targetPaddingH, animationSpec = widthSpec, label = "ph")
    val animPaddingV by animateDpAsState(targetValue = targetPaddingV, animationSpec = heightSpec, label = "pv")
    val animBorderW by animateDpAsState(targetValue = targetBorderW, animationSpec = widthSpec, label = "bw")

    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isExpanded) 0.955f else 1.0f,
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "press"
    )

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val smoothDragX by animateFloatAsState(targetValue = dragOffsetX, animationSpec = SpringPhysics.PillFloatSpec, label = "dx")
    val smoothDragY by animateFloatAsState(targetValue = dragOffsetY, animationSpec = SpringPhysics.PillFloatSpec, label = "dy")
    val swipeAlpha = (1f - (abs(smoothDragX) / 160f)).coerceIn(0.35f, 1f)

    // True Material You tonal colors pulling live from the active app theme!
    val accentColor = when (primary) {
        is LiveActivity.MediaPlayback -> Color(primary.dominantColor)
        is LiveActivity.HardwarePopup -> Color(primary.accentColor)
        is LiveActivity.ActiveCall -> Color(0xFF22C55E)
        is LiveActivity.Navigation -> Color(0xFF38BDF8)
        is LiveActivity.TimerChronometer -> Color(0xFFF59E0B)
        is LiveActivity.NotificationAlert -> Color(primary.accentColor)
        is LiveActivity.ProgressTask -> scheme.primary
    }

    val targetContainerColor = when {
        !isExpanded -> androidx.compose.ui.graphics.lerp(Color(0xFF14151E), scheme.primary, 0.22f)
        primary is LiveActivity.MediaPlayback -> androidx.compose.ui.graphics.lerp(Color(primary.surfaceTintColor), Color(primary.dominantColor), 0.16f)
        primary is LiveActivity.ActiveCall -> Color(0xFF0E3320)
        primary is LiveActivity.Navigation -> Color(0xFF0C2E4A)
        primary is LiveActivity.TimerChronometer -> Color(0xFF332107)
        else -> androidx.compose.ui.graphics.lerp(Color(0xFF161826), scheme.primary, 0.28f)
    }
    val animContainer by animateColorAsState(targetValue = targetContainerColor, animationSpec = SpringPhysics.ColorSpec, label = "container")
    val animBorder by animateColorAsState(
        targetValue = if (isExpanded) accentColor.copy(alpha = 0.85f) else scheme.primary.copy(alpha = 0.45f),
        animationSpec = SpringPhysics.ColorSpec,
        label = "border"
    )

    val gestureModifier = if (!isExpanded) {
        Modifier
            .pointerInput(state.mode, primary.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        HapticHelper.tick(context, config.hapticsEnabled, view)
                        IslandRepository.setExpanded(true)
                    },
                    onLongPress = {
                        HapticHelper.click(context, config.hapticsEnabled, view)
                        IslandRepository.setExpanded(true)
                    }
                )
            }
            .pointerInput(state.mode, primary.id) {
                detectDragGestures(
                    onDragEnd = {
                        if (abs(dragOffsetX) > 90f) {
                            HapticHelper.click(context, config.hapticsEnabled, view)
                            IslandRepository.removeActivity(primary.id)
                        }
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                    },
                    onDragCancel = {
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-160f, 160f)
                    }
                )
            }
    } else {
        Modifier.pointerInput(state.mode, primary.id) {
            detectVerticalDragGestures(
                onDragEnd = {
                    if (dragOffsetY < -36f) {
                        HapticHelper.tick(context, config.hapticsEnabled, view)
                        focusManager.clearFocus()
                        IslandRepository.setInlineReplyFocused(false)
                        IslandRepository.setExpanded(false)
                    }
                    dragOffsetY = 0f
                },
                onDragCancel = { dragOffsetY = 0f },
                onVerticalDrag = { change, dragAmount ->
                    if (dragAmount < 0f || dragOffsetY < 0f) {
                        change.consume()
                        dragOffsetY = (dragOffsetY + dragAmount).coerceIn(-80f, 0f)
                    }
                }
            )
        }
    }

    LaunchedEffect(state.mode) {
        if (!isExpanded) {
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
                .offset { IntOffset(smoothDragX.roundToInt(), smoothDragY.roundToInt()) }
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    alpha = swipeAlpha
                }
                .then(gestureModifier)
        ) {
            val pillShape = RoundedCornerShape(animRadius)

            // Pure solid Material You tonal surface with animated padding & border (zero snap flicker)
            Box(
                modifier = Modifier
                    .size(animWidth, animHeight)
                    .clip(pillShape)
                    .background(animContainer)
                    .border(
                        width = animBorderW,
                        color = animBorder,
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
                        (fadeIn(tween(150, delayMillis = 25, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(170, delayMillis = 25, easing = FastOutSlowInEasing))) togetherWith
                            fadeOut(tween(75, easing = FastOutSlowInEasing))
                    },
                    label = "island_expand_state"
                ) { expanded ->
                    if (expanded) {
                        ExpandedActivityHost(
                            activity = primary,
                            animationsFrozen = state.animationsFrozen,
                            hapticsEnabled = config.hapticsEnabled,
                            blurEnabled = config.blurEffectsEnabled,
                            onClose = {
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

            AnimatedVisibility(
                visible = isSplit && !isExpanded && state.secondaryActivity != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.5f),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.5f)
            ) {
                val sec = state.secondaryActivity
                if (sec != null) {
                    Row {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(config.compactHeightDp.dp)
                                .clip(CircleShape)
                                .background(androidx.compose.ui.graphics.lerp(Color(0xFF14151E), scheme.primary, 0.22f))
                                .border(1.dp, scheme.primary.copy(alpha = 0.5f), CircleShape),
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
        is LiveActivity.ActiveCall -> Icon(Icons.Rounded.Call, null, tint = Color(0xFF4ADE80), modifier = Modifier.size(14.dp))
        is LiveActivity.TimerChronometer -> Icon(Icons.Rounded.Timer, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
        is LiveActivity.Navigation -> Icon(directionIcon(activity.direction), null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
        is LiveActivity.HardwarePopup -> Icon(hardwareIcon(activity.eventType), null, tint = Color(activity.accentColor), modifier = Modifier.size(14.dp))
        is LiveActivity.ProgressTask -> CircularProgressIndicator(
            progress = { if (activity.maxProgress > 0) activity.progress.toFloat() / activity.maxProgress else 0f },
            modifier = Modifier.size(14.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary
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
