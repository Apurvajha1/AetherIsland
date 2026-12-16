package com.aetherisland.app.ui.overlay

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
    val isExpanded = state.mode == IslandMode.EXPANDED_CARD
    val isSplit = state.mode == IslandMode.SPLIT_DUAL_PILL && state.secondaryActivity != null
    val primary = state.primaryActivity
    val focusManager = LocalFocusManager.current

    val safeCompactWidth = if (config.autoCenterCutout) {
        minOf(config.compactWidthDp, state.safeCompactMaxWidthDp)
    } else {
        config.compactWidthDp
    }

    val targetWidth = when (state.mode) {
        IslandMode.EXPANDED_CARD -> 352.dp
        IslandMode.SPLIT_DUAL_PILL -> (safeCompactWidth + 16f).coerceAtMost(state.safeCompactMaxWidthDp + 12f).dp
        IslandMode.COMPACT_PILL -> safeCompactWidth.dp
        IslandMode.HIDDEN -> 0.dp
    }
    val targetHeight = when (state.mode) {
        IslandMode.EXPANDED_CARD -> when (primary) {
            is LiveActivity.MediaPlayback -> 216.dp
            is LiveActivity.NotificationAlert -> if (primary.directReply != null) 178.dp else 142.dp
            else -> 142.dp
        }
        else -> config.compactHeightDp.dp
    }
    val targetRadius = if (isExpanded) 34.dp else config.cornerRadiusDp.dp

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
        is LiveActivity.MediaPlayback -> Color(primary.dominantColor).copy(alpha = if (isExpanded) 0.72f else 0.45f)
        is LiveActivity.HardwarePopup -> Color(primary.accentColor).copy(alpha = 0.65f)
        is LiveActivity.ActiveCall -> Color(0xFF22C55E).copy(alpha = 0.65f)
        else -> Color.White.copy(alpha = 0.22f)
    }
    val animBorderTop by animateColorAsState(targetValue = targetBorderTop, animationSpec = SpringPhysics.ColorSpec, label = "borderTop")

    val targetSurfaceTint = when {
        isExpanded && primary is LiveActivity.MediaPlayback -> Color(primary.surfaceTintColor).copy(alpha = 0.62f)
        else -> Color(0xFF000000)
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

    // Center inside the fixed 372dp window so it never jumps horizontally
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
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

            val pillShape = RoundedCornerShape(animRadius)
            val borderBrush = Brush.verticalGradient(
                listOf(animBorderTop, Color.White.copy(alpha = 0.06f))
            )

            Box(
                modifier = Modifier
                    .size(animWidth, animHeight)
                    .graphicsLayer {
                        shape = pillShape
                        clip = true
                    }
                    .background(Color.Black)
                    .background(
                        Brush.verticalGradient(
                            listOf(animSurfaceTint.copy(alpha = 0.56f), Color.Black.copy(alpha = 0.96f))
                        )
                    )
                    .border(width = 1.dp, brush = borderBrush, shape = pillShape)
                    .padding(horizontal = if (isExpanded) 16.dp else 10.dp, vertical = if (isExpanded) 14.dp else 3.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Triple(isExpanded, isSplit, primary.id),
                    transitionSpec = {
                        (fadeIn(tween(180, delayMillis = 40, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.94f, animationSpec = tween(200, delayMillis = 40, easing = FastOutSlowInEasing))) togetherWith
                            (fadeOut(tween(100, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 0.94f, animationSpec = tween(100, easing = FastOutSlowInEasing)))
                    },
                    label = "island_content"
                ) { (expanded, split, _) ->
                    when {
                        expanded -> ExpandedActivityHost(
                            activity = primary,
                            animationsFrozen = state.animationsFrozen,
                            onClose = {
                                focusManager.clearFocus()
                                IslandRepository.setInlineReplyFocused(false)
                                IslandRepository.setExpanded(false)
                            }
                        )
                        split && state.secondaryActivity != null -> SplitDualPillContent(
                            primary = primary,
                            secondary = state.secondaryActivity,
                            cutoutGapDp = config.cutoutGapDp.dp,
                            animationsFrozen = state.animationsFrozen
                        )
                        else -> CompactPillContent(
                            activity = primary,
                            cutoutGapDp = config.cutoutGapDp.dp,
                            animationsFrozen = state.animationsFrozen
                        )
                    }
                }
            }
        }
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
