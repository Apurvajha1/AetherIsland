package com.aetherisland.app.ui.overlay

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.TurnSlightLeft
import androidx.compose.material.icons.rounded.TurnSlightRight
import androidx.compose.material.icons.rounded.UTurnLeft
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.NavigationDirection
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.service.IslandNotificationListener

@Composable
fun ExpandedCallContent(call: LiveActivity.ActiveCall, onClose: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(call.callerName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(call.statusText, color = Color(0xFF86EFAC), fontSize = 12.sp, maxLines = 1)
            }
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (call.isIncoming && call.acceptIntent != null) {
                ActionCircle(Icons.Rounded.Call, Color(0xFF22C55E)) {
                    try { call.acceptIntent.send() } catch (_: Exception) {}
                }
            }
            if (call.muteIntent != null) {
                ActionCircle(Icons.Rounded.MicOff, if (call.isMuted) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.16f)) {
                    try { call.muteIntent.send() } catch (_: Exception) {}
                }
            }
            if (call.speakerIntent != null) {
                ActionCircle(Icons.Rounded.VolumeUp, if (call.isSpeaker) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.16f)) {
                    try { call.speakerIntent.send() } catch (_: Exception) {}
                }
            }
            val endIntent = call.declineIntent ?: call.hangupIntent
            ActionCircle(Icons.Rounded.CallEnd, Color(0xFFEF4444)) {
                try { endIntent?.send() } catch (_: Exception) {}
                IslandRepository.dismissActivity(call.id)
            }
        }
    }
}

@Composable
fun ExpandedNotificationContent(alert: LiveActivity.NotificationAlert, onClose: () -> Unit) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var replyText by remember(alert.id) { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            val bmp = alert.appIcon
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = alert.appName,
                    modifier = Modifier.size(38.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(alert.accentColor).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Notifications, null, tint = Color(alert.accentColor), modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(alert.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(alert.text, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (alert.markReadIntent != null) {
                IconButton(
                    onClick = {
                        try { alert.markReadIntent.send() } catch (_: Exception) {}
                        IslandRepository.dismissActivity(alert.id)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = "Mark read", tint = Color(0xFF22C55E), modifier = Modifier.size(16.dp))
                }
            }
            if (alert.contentIntent != null) {
                IconButton(
                    onClick = {
                        try { alert.contentIntent.send() } catch (_: Exception) {}
                        onClose()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
        }

        val replyAction = alert.directReply
        if (replyAction != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (replyText.isNotBlank()) {
                            IslandNotificationListener.sendDirectReply(context, replyAction, replyText.trim())
                            replyText = ""
                            focusManager.clearFocus()
                            IslandRepository.setInlineReplyFocused(false)
                            IslandRepository.dismissActivity(alert.id)
                        }
                    }),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            IslandRepository.setInlineReplyFocused(focusState.isFocused)
                        },
                    decorationBox = { inner ->
                        if (replyText.isEmpty()) {
                            Text("Quick reply...", color = Color.White.copy(alpha = 0.48f), fontSize = 13.sp)
                        }
                        inner()
                    }
                )
                IconButton(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            IslandNotificationListener.sendDirectReply(context, replyAction, replyText.trim())
                            replyText = ""
                            focusManager.clearFocus()
                            IslandRepository.setInlineReplyFocused(false)
                            IslandRepository.dismissActivity(alert.id)
                        }
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun ExpandedNavigationContent(nav: LiveActivity.Navigation, onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF38BDF8).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(directionIcon(nav.direction), null, tint = Color(0xFF38BDF8), modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nav.distanceText, color = Color(0xFF38BDF8), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(nav.instruction, color = Color.White, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(nav.appName, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            Text(nav.etaText, color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ExpandedTimerContent(timer: LiveActivity.TimerChronometer, onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Timer, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(timer.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (timer.subtitle.isNotBlank()) {
                    Text(timer.subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1)
                }
            }
            CompactTimerText(timer)
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                text = "Open Clock",
                color = Color(0xFFFBBF24),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    try { timer.contentIntent?.send() } catch (_: Exception) {}
                    onClose()
                }
            )
        }
    }
}

@Composable
fun ExpandedProgressContent(task: LiveActivity.ProgressTask, onClose: () -> Unit) {
    val fraction = if (task.maxProgress > 0) (task.progress.toFloat() / task.maxProgress.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (task.subtitle.isNotBlank()) {
                    Text(task.subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1)
                }
            }
            Text("${(fraction * 100).toInt()}%", style = TabularStyle, color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = Color(0xFF38BDF8),
            trackColor = Color.White.copy(alpha = 0.16f)
        )
    }
}

@Composable
fun ExpandedHardwareContent(popup: LiveActivity.HardwarePopup, onClose: () -> Unit) {
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(popup.accentColor).copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(hardwareIcon(popup.eventType), null, tint = Color(popup.accentColor), modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(popup.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (popup.subtitle.isNotBlank()) {
                Text(popup.subtitle, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
            }
        }
        if (popup.batteryPercent != null) {
            Text("${popup.batteryPercent}%", style = TabularStyle, color = Color(popup.accentColor), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Collapse", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ActionCircle(icon: ImageVector, bgColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

internal fun directionIcon(direction: NavigationDirection) = when (direction) {
    NavigationDirection.STRAIGHT -> Icons.Rounded.ArrowUpward
    NavigationDirection.LEFT -> Icons.Rounded.TurnLeft
    NavigationDirection.RIGHT -> Icons.Rounded.TurnRight
    NavigationDirection.SLIGHT_LEFT -> Icons.Rounded.TurnSlightLeft
    NavigationDirection.SLIGHT_RIGHT -> Icons.Rounded.TurnSlightRight
    NavigationDirection.U_TURN -> Icons.Rounded.UTurnLeft
    NavigationDirection.ROUNDABOUT, NavigationDirection.DESTINATION -> Icons.Rounded.Place
}
