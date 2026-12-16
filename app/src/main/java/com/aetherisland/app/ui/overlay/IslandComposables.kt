package com.aetherisland.app.ui.overlay

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.TurnSlightLeft
import androidx.compose.material.icons.rounded.TurnSlightRight
import androidx.compose.material.icons.rounded.UTurnLeft
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.model.IslandState
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.NavigationDirection
import com.aetherisland.app.domain.model.SystemEventType
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.service.IslandNotificationListener
import com.aetherisland.app.service.MediaSessionTracker
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

@Composable
fun DynamicIslandRoot(state: IslandState) {
    if (state.mode == IslandMode.HIDDEN || state.primaryActivity == null) {
        return
    }

    val config = state.config
    val isExpanded = state.mode == IslandMode.EXPANDED_CARD
    val isSplit = state.mode == IslandMode.SPLIT_DUAL_PILL && state.secondaryActivity != null
    val primary = state.primaryActivity

    val targetWidth = when (state.mode) {
        IslandMode.EXPANDED_CARD -> 364.dp
        IslandMode.SPLIT_DUAL_PILL -> (config.compactWidthDp + config.cutoutGapDp).dp
        IslandMode.COMPACT_PILL -> (config.compactWidthDp + config.cutoutGapDp + 16f).dp
        IslandMode.HIDDEN -> 0.dp
    }
    val targetHeight = when (state.mode) {
        IslandMode.EXPANDED_CARD -> when (primary) {
            is LiveActivity.MediaPlayback -> 204.dp
            is LiveActivity.NotificationAlert -> if (primary.directReply != null) 176.dp else 140.dp
            else -> 140.dp
        }
        else -> config.compactHeightDp.dp
    }
    val targetRadius = if (isExpanded) 34.dp else config.cornerRadiusDp.dp

    val animWidth by animateDpAsState(targetValue = targetWidth, animationSpec = SpringPhysics.PillSizeSpec, label = "w")
    val animHeight by animateDpAsState(targetValue = targetHeight, animationSpec = SpringPhysics.PillSizeSpec, label = "h")
    val animRadius by animateDpAsState(targetValue = targetRadius, animationSpec = SpringPhysics.PillSizeSpec, label = "r")

    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1.0f,
        animationSpec = SpringPhysics.PillFloatSpec,
        label = "press"
    )

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val smoothDragX by animateFloatAsState(targetValue = dragOffsetX, animationSpec = SpringPhysics.PillFloatSpec, label = "dx")
    val smoothDragY by animateFloatAsState(targetValue = dragOffsetY, animationSpec = SpringPhysics.PillFloatSpec, label = "dy")
    val swipeAlpha = (1f - (abs(smoothDragX) / 170f)).coerceIn(0.35f, 1f)

    val targetBorderTop = when (primary) {
        is LiveActivity.MediaPlayback -> Color(primary.dominantColor).copy(alpha = if (isExpanded) 0.70f else 0.45f)
        is LiveActivity.HardwarePopup -> Color(primary.accentColor).copy(alpha = 0.65f)
        is LiveActivity.ActiveCall -> Color(0xFF22C55E).copy(alpha = 0.65f)
        else -> Color.White.copy(alpha = 0.20f)
    }
    val animBorderTop by animateColorAsState(targetValue = targetBorderTop, animationSpec = SpringPhysics.ColorSpec, label = "borderTop")

    val targetSurfaceTint = when {
        isExpanded && primary is LiveActivity.MediaPlayback -> Color(primary.surfaceTintColor).copy(alpha = 0.58f)
        else -> Color(0xFF000000)
    }
    val animSurfaceTint by animateColorAsState(targetValue = targetSurfaceTint, animationSpec = SpringPhysics.ColorSpec, label = "tint")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 2.dp)
            .offset { IntOffset(smoothDragX.roundToInt(), smoothDragY.roundToInt()) }
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                scaleX = pressScale
                scaleY = pressScale
                alpha = swipeAlpha
            }
            .pointerInput(state.mode, primary.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        if (!isExpanded) {
                            IslandRepository.setExpanded(true)
                        }
                    },
                    onLongPress = {
                        IslandRepository.toggleExpanded()
                    }
                )
            }
            .pointerInput(state.mode, primary.id) {
                detectDragGestures(
                    onDragEnd = {
                        when {
                            abs(dragOffsetX) > 85f -> {
                                IslandNotificationListener.dismissNotification(primary.id)
                                IslandRepository.dismissPrimary()
                            }
                            dragOffsetY > 40f && !isExpanded -> {
                                IslandRepository.setExpanded(true)
                            }
                            dragOffsetY < -40f && isExpanded -> {
                                IslandRepository.setExpanded(false)
                            }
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
                        dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(-80f, 80f)
                    }
                )
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .width(animWidth)
                    .height(animHeight)
                    .clip(RoundedCornerShape(animRadius))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF000000), animSurfaceTint)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(animBorderTop, Color.White.copy(alpha = 0.06f))
                        ),
                        shape = RoundedCornerShape(animRadius)
                    )
                    .padding(horizontal = if (isExpanded) 18.dp else 10.dp, vertical = if (isExpanded) 14.dp else 4.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Pair(isExpanded, primary.id),
                    transitionSpec = {
                        fadeIn(tween(150, delayMillis = 40)) togetherWith fadeOut(tween(90))
                    },
                    label = "island_content"
                ) { (expanded, _) ->
                    if (expanded) {
                        ExpandedActivityView(activity = primary, animationsFrozen = state.animationsFrozen)
                    } else {
                        CompactWingedActivityView(
                            activity = primary,
                            cutoutGapDp = config.cutoutGapDp.dp,
                            animationsFrozen = state.animationsFrozen
                        )
                    }
                }
            }

            if (isSplit && state.secondaryActivity != null) {
                Spacer(modifier = Modifier.width(6.dp))
                SecondaryBubble(
                    activity = state.secondaryActivity,
                    sizeDp = config.compactHeightDp.dp,
                    onClick = { IslandRepository.setExpanded(true) }
                )
            }
        }

        if (!isExpanded) {
            Box(
                modifier = Modifier
                    .width(animWidth)
                    .height(10.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        IslandRepository.setExpanded(true)
                    }
            )
        }
    }
}

@Composable
private fun CompactWingedActivityView(
    activity: LiveActivity,
    cutoutGapDp: Dp,
    animationsFrozen: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            when (activity) {
                is LiveActivity.MediaPlayback -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        if (activity.albumArt != null) {
                            Image(
                                bitmap = activity.albumArt.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
                            )
                        } else {
                            Icon(Icons.Rounded.PlayArrow, null, tint = Color(activity.dominantColor), modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activity.title,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).basicMarquee()
                        )
                    }
                }
                is LiveActivity.ActiveCall -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingDot(color = Color(0xFF22C55E), frozen = animationsFrozen)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = activity.callerName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                is LiveActivity.Navigation -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(navigationIcon(activity.direction), null, tint = Color(0xFF38BDF8), modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activity.distanceText,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                is LiveActivity.TimerChronometer -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activity.title,
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                is LiveActivity.ProgressTask -> {
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is LiveActivity.HardwarePopup -> {
                    var shakeTarget by remember(activity.id) { mutableFloatStateOf(0f) }
                    LaunchedEffect(activity.id, activity.eventType) {
                        if (activity.eventType == SystemEventType.RINGER_SILENT ||
                            activity.eventType == SystemEventType.RINGER_VIBRATE
                        ) {
                            shakeTarget = 5f
                            delay(65L)
                            shakeTarget = -5f
                            delay(65L)
                            shakeTarget = 3f
                            delay(65L)
                            shakeTarget = 0f
                        }
                    }
                    val shakeOffset by animateFloatAsState(
                        targetValue = shakeTarget,
                        animationSpec = SpringPhysics.RingerShakeSpec,
                        label = "shake"
                    )
                    Icon(
                        imageVector = hardwareIcon(activity.eventType),
                        contentDescription = null,
                        tint = Color(activity.accentColor),
                        modifier = Modifier.size(17.dp).offset { IntOffset(shakeOffset.roundToInt(), 0) }
                    )
                }
                is LiveActivity.NotificationAlert -> {
                    if (activity.appIcon != null) {
                        Image(
                            bitmap = activity.appIcon.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp).clip(CircleShape)
                        )
                    } else {
                        Icon(Icons.Rounded.Notifications, null, tint = Color(activity.accentColor), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(cutoutGapDp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            when (activity) {
                is LiveActivity.MediaPlayback -> {
                    WaveformVisualizer(
                        isPlaying = activity.isPlaying,
                        animationsFrozen = animationsFrozen,
                        tintColor = Color(activity.dominantColor),
                        accentColor = Color(activity.accentColor),
                        width = 24.dp,
                        height = 16.dp
                    )
                }
                is LiveActivity.ActiveCall -> {
                    if (activity.startTimeElapsedMs != null) {
                        LiveChronometerText(
                            baseElapsedMs = activity.startTimeElapsedMs,
                            isCountDown = false,
                            isPaused = false,
                            color = Color(0xFF22C55E)
                        )
                    } else {
                        Icon(Icons.Rounded.Call, null, tint = Color(0xFF22C55E), modifier = Modifier.size(15.dp))
                    }
                }
                is LiveActivity.Navigation -> {
                    Text(
                        text = activity.etaText.ifEmpty { activity.appName },
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                is LiveActivity.TimerChronometer -> {
                    LiveChronometerText(
                        baseElapsedMs = activity.baseElapsedRealtimeMs,
                        isCountDown = activity.isCountDown,
                        isPaused = activity.isPaused,
                        color = Color(0xFFF59E0B)
                    )
                }
                is LiveActivity.ProgressTask -> {
                    if (activity.isIndeterminate) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF38BDF8))
                    } else {
                        val frac = (activity.progress.toFloat() / activity.maxProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
                        CircularProgressIndicator(progress = { frac }, modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF38BDF8))
                    }
                }
                is LiveActivity.HardwarePopup -> {
                    val rightLabel = activity.batteryPercent?.let { "$it%" } ?: activity.title
                    Text(
                        text = rightLabel,
                        color = Color(activity.accentColor),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        style = TabularStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }
                is LiveActivity.NotificationAlert -> {
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun PulsingDot(color: Color, frozen: Boolean) {
    val alpha = if (frozen) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "pulse")
        val anim by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
            label = "dot_alpha"
        )
        anim
    }
    Box(
        modifier = Modifier
            .size(8.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun SecondaryBubble(
    activity: LiveActivity,
    sizeDp: Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Color(0xFF000000))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (activity) {
            is LiveActivity.MediaPlayback -> {
                if (activity.albumArt != null) {
                    Image(
                        bitmap = activity.albumArt.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().padding(3.dp).clip(CircleShape)
                    )
                } else {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color(activity.dominantColor), modifier = Modifier.size(16.dp))
                }
            }
            is LiveActivity.TimerChronometer -> {
                Icon(Icons.Rounded.Timer, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
            }
            is LiveActivity.Navigation -> {
                Icon(navigationIcon(activity.direction), null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
            }
            is LiveActivity.ActiveCall -> {
                Icon(Icons.Rounded.Call, null, tint = Color(0xFF22C55E), modifier = Modifier.size(16.dp))
            }
            is LiveActivity.ProgressTask -> {
                val frac = (activity.progress.toFloat() / activity.maxProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
                CircularProgressIndicator(
                    progress = { frac },
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF38BDF8)
                )
            }
            else -> {
                Icon(Icons.Rounded.Notifications, null, tint = Color.White, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun ExpandedActivityView(activity: LiveActivity, animationsFrozen: Boolean) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    when (activity) {
        is LiveActivity.MediaPlayback -> {
            var isScrubbing by remember { mutableStateOf(false) }
            var livePosMs by remember(activity.positionMs, activity.lastPositionUpdateElapsedMs, activity.isPlaying) {
                mutableLongStateOf(activity.positionMs)
            }

            LaunchedEffect(activity.isPlaying, activity.positionMs, activity.lastPositionUpdateElapsedMs, activity.durationMs) {
                while (true) {
                    if (!isScrubbing) {
                        val elapsedSinceUpdate = if (activity.isPlaying) {
                            ((SystemClock.elapsedRealtime() - activity.lastPositionUpdateElapsedMs) * activity.playbackSpeed).toLong()
                        } else {
                            0L
                        }
                        livePosMs = (activity.positionMs + elapsedSinceUpdate)
                            .coerceIn(0L, activity.durationMs.coerceAtLeast(1L))
                    }
                    if (!activity.isPlaying || animationsFrozen) break
                    delay(450L)
                }
            }

            val sliderPos = if (activity.durationMs > 0L) {
                (livePosMs.toFloat() / activity.durationMs).coerceIn(0f, 1f)
            } else {
                0f
            }

            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable {
                        IslandNotificationListener.firePendingIntent(activity.contentIntent)
                        IslandRepository.setExpanded(false)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(activity.dominantColor).copy(alpha = 0.45f), Color(0xFF18181B))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (activity.albumArt != null) {
                            Image(
                                bitmap = activity.albumArt.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.PlayArrow, null, tint = Color(activity.dominantColor))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee()
                        )
                        Text(
                            text = activity.artist,
                            color = Color(0xFFD4D4D8),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activity.album.isNotEmpty()) {
                            Text(
                                text = activity.album,
                                color = Color(0xFFA1A1AA),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    WaveformVisualizer(
                        isPlaying = activity.isPlaying,
                        animationsFrozen = animationsFrozen,
                        tintColor = Color(activity.dominantColor),
                        accentColor = Color(activity.accentColor),
                        width = 28.dp,
                        height = 20.dp
                    )
                    IconButton(onClick = { IslandRepository.setExpanded(false) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                    }
                }

                if (activity.durationMs > 0L) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = sliderPos,
                            onValueChange = { frac ->
                                isScrubbing = true
                                livePosMs = (frac * activity.durationMs).toLong()
                            },
                            onValueChangeFinished = {
                                MediaSessionTracker.seekTo(livePosMs)
                                isScrubbing = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color(activity.accentColor),
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.height(22.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatDurationMs(livePosMs), color = Color(0xFFA1A1AA), fontSize = 10.sp, style = TabularStyle)
                            Text(formatDurationMs(activity.durationMs), color = Color(0xFFA1A1AA), fontSize = 10.sp, style = TabularStyle)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { MediaSessionTracker.skipToPrevious() }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White)
                    }
                    IconButton(onClick = { MediaSessionTracker.seekBy(-10_000L) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Replay10, "Back 10s", tint = Color(0xFFD4D4D8), modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = { MediaSessionTracker.togglePlayPause() },
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(activity.dominantColor).copy(alpha = 0.30f))
                    ) {
                        Icon(
                            if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            "Play/Pause",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { MediaSessionTracker.seekBy(10_000L) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Forward10, "Forward 10s", tint = Color(0xFFD4D4D8), modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { MediaSessionTracker.skipToNext() }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White)
                    }
                    if (activity.contentIntent != null) {
                        IconButton(
                            onClick = {
                                IslandNotificationListener.firePendingIntent(activity.contentIntent)
                                IslandRepository.setExpanded(false)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, "Open App", tint = Color(activity.accentColor), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        is LiveActivity.ActiveCall -> {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF22C55E).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Call, null, tint = Color(0xFF22C55E))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activity.callerName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(activity.statusText, color = Color(0xFFA1A1AA), fontSize = 12.sp, maxLines = 1)
                    }
                    if (activity.startTimeElapsedMs != null) {
                        LiveChronometerText(activity.startTimeElapsedMs, isCountDown = false, isPaused = false, color = Color(0xFF22C55E))
                    }
                    IconButton(onClick = { IslandRepository.setExpanded(false) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    if (activity.isIncoming) {
                        IconButton(
                            onClick = { IslandNotificationListener.firePendingIntent(activity.declineIntent) },
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFEF4444))
                        ) {
                            Icon(Icons.Rounded.CallEnd, "Decline", tint = Color.White)
                        }
                        IconButton(
                            onClick = { IslandNotificationListener.firePendingIntent(activity.acceptIntent) },
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF22C55E))
                        ) {
                            Icon(Icons.Rounded.Call, "Accept", tint = Color.White)
                        }
                    } else {
                        IconButton(onClick = { IslandNotificationListener.firePendingIntent(activity.muteIntent) }) {
                            Icon(Icons.Rounded.MicOff, "Mute", tint = Color.White)
                        }
                        IconButton(onClick = { IslandNotificationListener.firePendingIntent(activity.speakerIntent) }) {
                            Icon(Icons.Rounded.VolumeUp, "Speaker", tint = Color.White)
                        }
                        IconButton(
                            onClick = { IslandNotificationListener.firePendingIntent(activity.hangupIntent) },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFEF4444))
                        ) {
                            Icon(Icons.Rounded.CallEnd, "End Call", tint = Color.White)
                        }
                    }
                }
            }
        }

        is LiveActivity.Navigation -> {
            Row(
                modifier = Modifier.fillMaxSize().clickable {
                    IslandNotificationListener.firePendingIntent(activity.contentIntent)
                    IslandRepository.setExpanded(false)
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF38BDF8).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(navigationIcon(activity.direction), null, tint = Color(0xFF38BDF8), modifier = Modifier.size(30.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(activity.distanceText, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(activity.instruction, color = Color(0xFFD4D4D8), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (activity.etaText.isNotEmpty()) {
                        Text("ETA ${activity.etaText}", color = Color(0xFF38BDF8), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                IconButton(onClick = { IslandRepository.setExpanded(false) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }
        }

        is LiveActivity.TimerChronometer -> {
            Row(
                modifier = Modifier.fillMaxSize().clickable {
                    IslandNotificationListener.firePendingIntent(activity.contentIntent)
                    IslandRepository.setExpanded(false)
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Timer, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(activity.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        if (activity.subtitle.isNotEmpty()) {
                            Text(activity.subtitle, color = Color(0xFFA1A1AA), fontSize = 12.sp)
                        }
                    }
                }
                LiveChronometerText(
                    baseElapsedMs = activity.baseElapsedRealtimeMs,
                    isCountDown = activity.isCountDown,
                    isPaused = activity.isPaused,
                    color = Color(0xFFF59E0B),
                    fontSizeSp = 22
                )
            }
        }

        is LiveActivity.ProgressTask -> {
            val frac = (activity.progress.toFloat() / activity.maxProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                    if (activity.isIndeterminate) {
                        CircularProgressIndicator(color = Color(0xFF38BDF8), strokeWidth = 3.dp)
                    } else {
                        CircularProgressIndicator(progress = { frac }, color = Color(0xFF38BDF8), strokeWidth = 3.dp)
                        Text("${(frac * 100).toInt()}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, style = TabularStyle)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(activity.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(activity.subtitle.ifEmpty { "In progress" }, color = Color(0xFFA1A1AA), fontSize = 12.sp, maxLines = 2)
                }
                IconButton(onClick = { IslandRepository.setExpanded(false) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }
        }

        is LiveActivity.HardwarePopup -> {
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(Color(activity.accentColor).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(hardwareIcon(activity.eventType), null, tint = Color(activity.accentColor), modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(activity.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (activity.subtitle.isNotEmpty()) {
                        Text(activity.subtitle, color = Color(0xFFA1A1AA), fontSize = 12.sp)
                    }
                }
                IconButton(onClick = { IslandRepository.setExpanded(false) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }
        }

        is LiveActivity.NotificationAlert -> {
            var replyText by remember(activity.id) { mutableStateOf("") }
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        IslandNotificationListener.firePendingIntent(activity.contentIntent)
                        focusManager.clearFocus()
                        IslandRepository.setExpanded(false)
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activity.appIcon != null) {
                        Image(bitmap = activity.appIcon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(36.dp).clip(CircleShape))
                    } else {
                        Icon(Icons.Rounded.Notifications, null, tint = Color(activity.accentColor), modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activity.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(activity.text, color = Color(0xFFD4D4D8), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    if (activity.markReadIntent != null) {
                        IconButton(onClick = { IslandNotificationListener.firePendingIntent(activity.markReadIntent) }) {
                            Icon(Icons.Rounded.Check, "Mark Read", tint = Color(0xFF22C55E))
                        }
                    }
                    IconButton(
                        onClick = {
                            focusManager.clearFocus()
                            IslandRepository.setExpanded(false)
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Rounded.Close, "Collapse", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                    }
                }

                if (activity.directReply != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF18181B))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(Color(0xFF38BDF8)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    focusManager.clearFocus()
                                    IslandNotificationListener.sendDirectReply(context, activity, replyText)
                                }
                            ),
                            decorationBox = { inner ->
                                if (replyText.isEmpty()) {
                                    Text("Reply to ${activity.title}...", color = Color(0xFF71717A), fontSize = 13.sp)
                                }
                                inner()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    IslandRepository.setInlineReplyFocused(focusState.isFocused)
                                }
                        )
                        IconButton(
                            onClick = {
                                focusManager.clearFocus()
                                IslandNotificationListener.sendDirectReply(context, activity, replyText)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveChronometerText(
    baseElapsedMs: Long,
    isCountDown: Boolean,
    isPaused: Boolean,
    color: Color,
    fontSizeSp: Int = 12
) {
    var displayText by remember(baseElapsedMs, isCountDown, isPaused) {
        mutableStateOf(if (isPaused) "Paused" else "00:00")
    }

    LaunchedEffect(baseElapsedMs, isCountDown, isPaused) {
        if (isPaused) {
            displayText = "Paused"
            return@LaunchedEffect
        }
        while (true) {
            val now = SystemClock.elapsedRealtime()
            val diffMs = if (isCountDown) {
                (baseElapsedMs - now).coerceAtLeast(0L)
            } else {
                (now - baseElapsedMs).coerceAtLeast(0L)
            }
            val totalSec = diffMs / 1000L
            val mins = totalSec / 60L
            val secs = totalSec % 60L
            displayText = "%02d:%02d".format(mins, secs)
            delay(500L)
        }
    }

    Text(
        text = displayText,
        color = color,
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        style = TabularStyle
    )
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}

private fun navigationIcon(dir: NavigationDirection): ImageVector {
    return when (dir) {
        NavigationDirection.LEFT -> Icons.Rounded.TurnLeft
        NavigationDirection.RIGHT -> Icons.Rounded.TurnRight
        NavigationDirection.SLIGHT_LEFT -> Icons.Rounded.TurnSlightLeft
        NavigationDirection.SLIGHT_RIGHT -> Icons.Rounded.TurnSlightRight
        NavigationDirection.U_TURN -> Icons.Rounded.UTurnLeft
        NavigationDirection.ROUNDABOUT -> Icons.Rounded.Refresh
        NavigationDirection.DESTINATION -> Icons.Rounded.Place
        NavigationDirection.STRAIGHT -> Icons.Rounded.ArrowUpward
    }
}

private fun hardwareIcon(type: SystemEventType): ImageVector {
    return when (type) {
        SystemEventType.CHARGING_CONNECTED,
        SystemEventType.CHARGING_DISCONNECTED -> Icons.Rounded.BatteryChargingFull
        SystemEventType.BLUETOOTH_CONNECTED,
        SystemEventType.BLUETOOTH_DISCONNECTED -> Icons.Rounded.Headphones
        SystemEventType.RINGER_SILENT -> Icons.Rounded.NotificationsOff
        SystemEventType.RINGER_VIBRATE -> Icons.Rounded.Vibration
        SystemEventType.RINGER_NORMAL -> Icons.Rounded.Notifications
        SystemEventType.SCREEN_RECORDING -> Icons.Rounded.FiberManualRecord
        SystemEventType.HOTSPOT_ACTIVE -> Icons.Rounded.WifiTethering
    }
}
