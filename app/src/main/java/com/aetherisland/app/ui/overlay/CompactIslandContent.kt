package com.aetherisland.app.ui.overlay

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.SystemEventType
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun CompactPillContent(
    activity: LiveActivity,
    cutoutGapDp: Dp,
    animationsFrozen: Boolean
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (activity) {
            is LiveActivity.ActiveCall -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = activity.callerName,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    WaveformVisualizer(
                        isPlaying = true,
                        animationsFrozen = animationsFrozen,
                        tintColor = Color(0xFF22C55E),
                        accentColor = Color(0xFF86EFAC),
                        width = 18.dp,
                        height = 12.dp
                    )
                }
            }

            is LiveActivity.MediaPlayback -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val art = activity.albumArt
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(21.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(21.dp)
                                .clip(CircleShape)
                                .background(Color(activity.dominantColor).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = Color(activity.dominantColor),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    WaveformVisualizer(
                        isPlaying = activity.isPlaying,
                        animationsFrozen = animationsFrozen,
                        tintColor = Color(activity.dominantColor),
                        accentColor = Color(activity.accentColor),
                        width = 20.dp,
                        height = 13.dp
                    )
                }
            }

            is LiveActivity.Navigation -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        imageVector = directionIcon(activity.direction),
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = activity.distanceText,
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }

            is LiveActivity.TimerChronometer -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    CompactTimerText(activity)
                }
            }

            is LiveActivity.ProgressTask -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val fraction = if (activity.maxProgress > 0) {
                        (activity.progress.toFloat() / activity.maxProgress.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    CircularProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF38BDF8),
                        trackColor = Color.White.copy(alpha = 0.20f)
                    )
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    val pct = if (activity.maxProgress > 0) (activity.progress * 100 / activity.maxProgress) else 0
                    Text(
                        text = "$pct%",
                        style = TabularStyle,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            is LiveActivity.HardwarePopup -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        imageVector = hardwareIcon(activity.eventType),
                        contentDescription = null,
                        tint = Color(activity.accentColor),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = activity.batteryPercent?.let { "$it%" } ?: activity.title.take(6),
                        style = TabularStyle,
                        color = Color(activity.accentColor),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            is LiveActivity.NotificationAlert -> {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val iconBmp = activity.appIcon
                    if (iconBmp != null) {
                        Image(
                            bitmap = iconBmp.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = Color(activity.accentColor),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(cutoutGapDp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SplitDualPillContent(
    primary: LiveActivity,
    secondary: LiveActivity,
    cutoutGapDp: Dp,
    animationsFrozen: Boolean
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            MiniBadge(primary, animationsFrozen)
        }
        Spacer(modifier = Modifier.width(cutoutGapDp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            MiniBadge(secondary, animationsFrozen)
        }
    }
}

@Composable
private fun MiniBadge(activity: LiveActivity, animationsFrozen: Boolean) {
    when (activity) {
        is LiveActivity.MediaPlayback -> WaveformVisualizer(
            isPlaying = activity.isPlaying,
            animationsFrozen = animationsFrozen,
            tintColor = Color(activity.dominantColor),
            accentColor = Color(activity.accentColor),
            width = 18.dp,
            height = 12.dp
        )
        is LiveActivity.ActiveCall -> Icon(Icons.Rounded.Call, null, tint = Color(0xFF22C55E), modifier = Modifier.size(14.dp))
        is LiveActivity.TimerChronometer -> Icon(Icons.Rounded.Timer, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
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
internal fun CompactTimerText(timer: LiveActivity.TimerChronometer) {
    if (timer.isPaused) {
        Text(
            text = "Paused",
            style = TabularStyle,
            color = Color(0xFFFBBF24),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        return
    }
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(timer.id, timer.isPaused, timer.baseElapsedRealtimeMs) {
        while (true) {
            nowMs = SystemClock.elapsedRealtime()
            delay(500L)
        }
    }
    val deltaMs = if (timer.isCountDown) (timer.baseElapsedRealtimeMs - nowMs).coerceAtLeast(0L)
    else abs(nowMs - timer.baseElapsedRealtimeMs)
    val totalSec = deltaMs / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    Text(
        text = "%02d:%02d".format(mins, secs),
        style = TabularStyle,
        color = Color(0xFFFBBF24),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1
    )
}

internal fun hardwareIcon(type: SystemEventType) = when (type) {
    SystemEventType.CHARGING_CONNECTED, SystemEventType.CHARGING_DISCONNECTED -> Icons.Rounded.BatteryChargingFull
    SystemEventType.BLUETOOTH_CONNECTED, SystemEventType.BLUETOOTH_DISCONNECTED -> Icons.Rounded.Headphones
    SystemEventType.RINGER_SILENT -> Icons.Rounded.NotificationsOff
    SystemEventType.RINGER_VIBRATE -> Icons.Rounded.Vibration
    SystemEventType.RINGER_NORMAL -> Icons.Rounded.VolumeUp
    SystemEventType.SCREEN_RECORDING -> Icons.Rounded.FiberManualRecord
    SystemEventType.HOTSPOT_ACTIVE -> Icons.Rounded.WifiTethering
}
