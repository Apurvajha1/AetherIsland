package com.aetherisland.app.ui.overlay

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.model.IslandState
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.repository.IslandRepository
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
    val configuration = LocalConfiguration.current
    val screenW = configuration.screenWidthDp.toFloat()
    val screenH = configuration.screenHeightDp.toFloat()

    val isExpanded = state.mode == IslandMode.EXPANDED_CARD
    val isSplit = state.mode == IslandMode.SPLIT_DUAL_PILL && state.secondaryActivity != null
    val primary = state.primaryActivity
    val focusManager = LocalFocusManager.current
    val useGlass = config.islandGlassStyle

    val safeCompactWidth = if (config.autoCenterCutout) {
        minOf(config.compactWidthDp, state.safeCompactMaxWidthDp)
    } else {
        config.compactWidthDp
    }

    val expandedWidth = (screenW - 24f).coerceIn(304f, 396f).dp
    val expandedMediaHeight = (screenH * 0.24f).coerceIn(202f, 232f).dp

    val targetWidth = when (state.mode) {
        IslandMode.EXPANDED_CARD -> expandedWidth
        else -> safeCompactWidth.dp
    }
    val targetHeight = when (state.mode) {
        IslandMode.EXPANDED_CARD -> when (primary) {
            is LiveActivity.MediaPlayback -> expandedMediaHeight
            is LiveActivity.NotificationAlert -> if (primary.directReply != null) 186.dp else 136.dp
            is LiveActivity.ActiveCall -> 148.dp
            else -> 136.dp
        }
        else -> config.compactHeightDp.dp
    }
    val targetRadius = if (isExpanded) 38.dp else config.cornerRadiusDp.dp

    val widthSpec = if (isExpanded) SpringPhysics.ExpandWidthSpec else SpringPhysics.CollapseSizeSpec
    val heightSpec = if (isExpanded) SpringPhysics.ExpandHeightSpec else SpringPhysics.CollapseSizeSpec

    val animWidth by animateDpAsState(targetValue = targetWidth, animationSpec = widthSpec, label = "w")
    val animHeight by animateDpAsState(targetValue = targetHeight, animationSpec = heightSpec, label = "h")
    val animRadius by animateDpAsState(targetValue = targetRadius, animationSpec = widthSpec, label = "r")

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

    val targetBorderTop = when (primary) {
        is LiveActivity.MediaPlayback -> Color(primary.dominantColor).copy(alpha = if (isExpanded) 0.72f else 0.42f)
        is LiveActivity.HardwarePopup -> Color(primary.accentColor).copy(alpha = 0.65f)
        is LiveActivity.ActiveCall -> Color(0xFF4ADE80).copy(alpha = 0.68f)
        is LiveActivity.NotificationAlert -> Color(primary.accentColor).copy(alpha = if (isExpanded) 0.55f else 0.28f)
        else -> Color.White.copy(alpha = if (useGlass) 0.34f else 0.16f)
    }
    val animBorderTop by animateColorAsState(targetValue = targetBorderTop, animationSpec = SpringPhysics.ColorSpec, label = "borderTop")

    val targetSurfaceTint = when {
        isExpanded && primary is LiveActivity.MediaPlayback -> Color(primary.surfaceTintColor).copy(alpha = if (useGlass) 0.72f else 0.52f)
        isExpanded && primary is LiveActivity.NotificationAlert -> Color(primary.accentColor).copy(alpha = if (useGlass) 0.16f else 0.08f)
        else -> Color(0xFF0A0D16)
    }
    val animSurfaceTint by animateColorAsState(targetValue = targetSurfaceTint, animationSpec = SpringPhysics.ColorSpec, label = "tint")

    val gestureModifier = if (!isExpanded) {
        Modifier
            .pointerInput(state.mode, primary.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { IslandRepository.setExpanded(true) },
                    onLongPress = { IslandRepository.setExpanded(true) }
                )
            }
            .pointerInput(state.mode, primary.id) {
                detectDragGestures(
                    onDragEnd = {
                        if (abs(dragOffsetX) > 90f) {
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
                    compositingStrategy = CompositingStrategy.Offscreen
                    scaleX = pressScale
                    scaleY = pressScale
                    alpha = swipeAlpha
                }
                .then(gestureModifier)
        ) {
            val pillShape = RoundedCornerShape(animRadius)
            val borderBrush = Brush.verticalGradient(
                listOf(
                    animBorderTop,
                    Color.White.copy(alpha = if (useGlass) 0.14f else 0.06f)
                )
            )
            val baseAlpha = if (useGlass && isExpanded) 0.88f else 0.96f

            Box(
                modifier = Modifier
                    .size(animWidth, animHeight)
                    .graphicsLayer {
                        shape = pillShape
                        clip = true
                    }
                    .background(Color(0xFF05070D).copy(alpha = baseAlpha))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (useGlass) Color.White.copy(alpha = if (isExpanded) 0.11f else 0.06f) else Color.Transparent,
                                animSurfaceTint.copy(alpha = 0.58f),
                                Color(0xFF05070D).copy(alpha = baseAlpha)
                            )
                        )
                    )
                    .border(width = if (useGlass) 1.dp else 0.8.dp, brush = borderBrush, shape = pillShape)
                    .padding(horizontal = if (isExpanded) 16.dp else 10.dp, vertical = if (isExpanded) 14.dp else 3.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Pair(isExpanded, primary.id),
                    transitionSpec = {
                        (fadeIn(tween(180, delayMillis = 40, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.94f, animationSpec = tween(200, delayMillis = 40, easing = FastOutSlowInEasing))) togetherWith
                            (fadeOut(tween(100, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 0.94f, animationSpec = tween(100, easing = FastOutSlowInEasing)))
                    },
                    label = "island_content"
                ) { (expanded, _) ->
                    if (expanded) {
                        ExpandedActivityHost(
                            activity = primary,
                            animationsFrozen = state.animationsFrozen,
                            onClose = {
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
                                .background(Color(0xFF05070D).copy(alpha = 0.92f))
                                .border(0.9.dp, Color.White.copy(alpha = 0.24f), CircleShape),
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
            color = Color(0xFF38BDF8)
        )
        is LiveActivity.NotificationAlert -> Icon(Icons.Rounded.Notifications, null, tint = Color(activity.accentColor), modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun ExpandedActivityHost(
    activity: LiveActivity,
    animationsFrozen: Boolean,
    onClose: () -> Unit
) {
    when (activity) {
        is LiveActivity.ActiveCall -> ExpandedCallContent(activity, onClose)
        is LiveActivity.MediaPlayback -> ExpandedMediaCard(activity, animationsFrozen, onClose)
        is LiveActivity.Navigation -> ExpandedNavigationContent(activity, onClose)
        is LiveActivity.TimerChronometer -> ExpandedTimerContent(activity, onClose)
        is LiveActivity.ProgressTask -> ExpandedProgressContent(activity, onClose)
        is LiveActivity.HardwarePopup -> ExpandedHardwareContent(activity, onClose)
        is LiveActivity.NotificationAlert -> ExpandedNotificationContent(activity, onClose)
    }
}
