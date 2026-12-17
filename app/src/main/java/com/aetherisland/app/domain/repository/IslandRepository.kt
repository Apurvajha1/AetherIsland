package com.aetherisland.app.domain.repository

import com.aetherisland.app.domain.model.IslandConfig
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.model.IslandState
import com.aetherisland.app.domain.model.LiveActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

object IslandRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val popupJobs = ConcurrentHashMap<String, Job>()

    private val activitiesMap = MutableStateFlow<Map<String, LiveActivity>>(emptyMap())
    private val configFlow = MutableStateFlow(IslandConfig())
    private val userExpanded = MutableStateFlow(false)
    private val pinnedPrimaryId = MutableStateFlow<String?>(null)
    private val animationsFrozen = MutableStateFlow(false)
    private val inlineReplyFocused = MutableStateFlow(false)
    private val cutoutCenterXOffsetPx = MutableStateFlow(0)
    private val cutoutTopPx = MutableStateFlow(0)
    private val safeCompactMaxWidthDp = MutableStateFlow(152f)

    private data class CutoutAndPowerState(
        val expanded: Boolean,
        val frozen: Boolean,
        val replyFocused: Boolean,
        val cutoutX: Int,
        val cutoutTop: Int,
        val safeMaxWidthDp: Float
    )

    private val uiFlagsFlow = combine(
        userExpanded,
        animationsFrozen,
        inlineReplyFocused,
        cutoutCenterXOffsetPx,
        cutoutTopPx,
        safeCompactMaxWidthDp
    ) { values ->
        CutoutAndPowerState(
            expanded = values[0] as Boolean,
            frozen = values[1] as Boolean,
            replyFocused = values[2] as Boolean,
            cutoutX = values[3] as Int,
            cutoutTop = values[4] as Int,
            safeMaxWidthDp = values[5] as Float
        )
    }

    /**
     * Effective priority arbitration:
     * Calls (100) ALWAYS stay on top.
     * Hardware popups (92) and Navigation (88) sit below calls.
     * Actively playing Music (82) beats timers (76), messages (68), and downloads (55).
     * Paused Music drops to (45) so incoming alerts & timers naturally rise above it.
     */
    private fun effectivePriority(activity: LiveActivity): Int {
        return when (activity) {
            is LiveActivity.MediaPlayback -> if (activity.isPlaying) 82 else 45
            else -> activity.priority
        }
    }

    val state: StateFlow<IslandState> = combine(
        activitiesMap,
        configFlow,
        uiFlagsFlow,
        pinnedPrimaryId
    ) { map, config, flags, pinnedId ->
        if (!config.enabled) {
            return@combine IslandState(
                mode = IslandMode.HIDDEN,
                config = config,
                animationsFrozen = flags.frozen,
                cutoutCenterXOffsetPx = flags.cutoutX,
                cutoutTopPx = flags.cutoutTop,
                safeCompactMaxWidthDp = flags.safeMaxWidthDp
            )
        }

        val now = System.currentTimeMillis()
        val sorted = map.values
            .filter { activity ->
                when (activity) {
                    is LiveActivity.HardwarePopup -> activity.expiresAtMs > now
                    else -> activity.packageName !in config.blockedPackages
                }
            }
            .sortedWith(
                compareByDescending<LiveActivity> { effectivePriority(it) }
                    .thenByDescending { it.timestampMs }
            )

        val pinned = if (pinnedId != null) sorted.firstOrNull { it.id == pinnedId } else null
        val ordered = if (pinned != null && sorted.firstOrNull()?.id != pinned.id &&
            sorted.firstOrNull() !is LiveActivity.ActiveCall
        ) {
            listOf(pinned) + sorted.filter { it.id != pinned.id }
        } else {
            sorted
        }

        val primary = ordered.firstOrNull()
        val secondary = if (config.splitDualPill && ordered.size >= 2) {
            ordered.drop(1).firstOrNull { it !is LiveActivity.HardwarePopup }
        } else {
            null
        }

        val mode = when {
            primary == null -> IslandMode.HIDDEN
            flags.expanded -> IslandMode.EXPANDED_CARD
            secondary != null -> IslandMode.SPLIT_DUAL_PILL
            else -> IslandMode.COMPACT_PILL
        }

        IslandState(
            mode = mode,
            primaryActivity = primary,
            secondaryActivity = secondary,
            allActivities = sorted,
            config = config,
            animationsFrozen = flags.frozen || !config.animationsEnabled,
            isInlineReplyFocused = flags.replyFocused,
            cutoutCenterXOffsetPx = flags.cutoutX,
            cutoutTopPx = flags.cutoutTop,
            safeCompactMaxWidthDp = flags.safeMaxWidthDp
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = IslandState()
    )

    fun updateConfig(config: IslandConfig) {
        if (configFlow.value != config) {
            configFlow.value = config
        }
    }

    fun upsertActivity(activity: LiveActivity) {
        activitiesMap.update { current ->
            current + (activity.id to activity)
        }
        if (activity is LiveActivity.HardwarePopup) {
            popupJobs.remove(activity.id)?.cancel()
            val ttl = (activity.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(500L)
            popupJobs[activity.id] = scope.launch {
                delay(ttl + 50L)
                popupJobs.remove(activity.id)
                removeActivity(activity.id)
            }
        }
    }

    fun removeActivity(id: String) {
        popupJobs.remove(id)?.cancel()
        if (pinnedPrimaryId.value == id) pinnedPrimaryId.value = null
        activitiesMap.update { current ->
            if (current.containsKey(id)) {
                val updated = current - id
                if (updated.isEmpty()) {
                    userExpanded.value = false
                    inlineReplyFocused.value = false
                }
                updated
            } else {
                current
            }
        }
    }

    fun dismissPrimary() {
        val primary = state.value.primaryActivity ?: return
        userExpanded.value = false
        inlineReplyFocused.value = false
        removeActivity(primary.id)
    }

    fun syncActiveNotificationKeys(activeKeys: Set<String>) {
        activitiesMap.update { current ->
            val filtered = current.filter { (key, value) ->
                when (value) {
                    is LiveActivity.MediaPlayback,
                    is LiveActivity.HardwarePopup -> true
                    else -> key in activeKeys
                }
            }
            if (filtered.isEmpty()) {
                userExpanded.value = false
                inlineReplyFocused.value = false
            }
            filtered
        }
    }

    fun setExpanded(expanded: Boolean) {
        if (state.value.primaryActivity == null && expanded) return
        if (userExpanded.value == expanded) return
        userExpanded.value = expanded
        if (!expanded) {
            inlineReplyFocused.value = false
        }
    }

    fun toggleExpanded() {
        setExpanded(!userExpanded.value)
    }

    fun promoteAndExpand(id: String) {
        if (activitiesMap.value.containsKey(id)) {
            pinnedPrimaryId.value = id
            userExpanded.value = true
        }
    }

    fun setAnimationsFrozen(frozen: Boolean) {
        if (animationsFrozen.value != frozen) {
            animationsFrozen.value = frozen
        }
    }

    fun setInlineReplyFocused(focused: Boolean) {
        if (inlineReplyFocused.value != focused) {
            inlineReplyFocused.value = focused
        }
    }

    fun updateCutoutGeometry(centerXOffsetPx: Int, topPx: Int, safeMaxWidthDp: Float) {
        if (cutoutCenterXOffsetPx.value != centerXOffsetPx) cutoutCenterXOffsetPx.value = centerXOffsetPx
        if (cutoutTopPx.value != topPx) cutoutTopPx.value = topPx
        if (safeCompactMaxWidthDp.value != safeMaxWidthDp) safeCompactMaxWidthDp.value = safeMaxWidthDp
    }
}
