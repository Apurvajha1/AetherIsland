package com.aetherisland.app.domain.repository

import com.aetherisland.app.domain.model.IslandConfig
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.model.IslandState
import com.aetherisland.app.domain.model.LiveActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object IslandRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val activitiesMap = MutableStateFlow<Map<String, LiveActivity>>(emptyMap())
    private val configFlow = MutableStateFlow(IslandConfig())
    private val userExpanded = MutableStateFlow(false)
    private val animationsFrozen = MutableStateFlow(false)
    private val inlineReplyFocused = MutableStateFlow(false)
    private val cutoutCenterXOffsetPx = MutableStateFlow(0)
    private val cutoutTopPx = MutableStateFlow(0)

    private data class CutoutAndPowerState(
        val expanded: Boolean,
        val frozen: Boolean,
        val replyFocused: Boolean,
        val cutoutX: Int,
        val cutoutTop: Int
    )

    private val uiFlagsFlow = combine(
        userExpanded,
        animationsFrozen,
        inlineReplyFocused,
        cutoutCenterXOffsetPx,
        cutoutTopPx
    ) { expanded, frozen, replyFocused, cutoutX, cutoutTop ->
        CutoutAndPowerState(expanded, frozen, replyFocused, cutoutX, cutoutTop)
    }

    val state: StateFlow<IslandState> = combine(
        activitiesMap,
        configFlow,
        uiFlagsFlow
    ) { map, config, flags ->
        if (!config.enabled) {
            return@combine IslandState(
                mode = IslandMode.HIDDEN,
                config = config,
                animationsFrozen = flags.frozen,
                cutoutCenterXOffsetPx = flags.cutoutX,
                cutoutTopPx = flags.cutoutTop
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
                compareByDescending<LiveActivity> { it.priority }
                    .thenByDescending { it.timestampMs }
            )

        val primary = sorted.firstOrNull()
        val secondary = if (config.splitDualPill && sorted.size >= 2) {
            sorted.drop(1).firstOrNull { it !is LiveActivity.HardwarePopup }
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
            cutoutTopPx = flags.cutoutTop
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = IslandState()
    )

    fun updateConfig(config: IslandConfig) {
        configFlow.value = config
    }

    fun upsertActivity(activity: LiveActivity) {
        activitiesMap.update { current ->
            current + (activity.id to activity)
        }
        if (activity is LiveActivity.HardwarePopup) {
            val ttl = (activity.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(500L)
            scope.launch {
                delay(ttl + 50L)
                removeActivity(activity.id)
            }
        }
    }

    fun removeActivity(id: String) {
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
        userExpanded.value = expanded
        if (!expanded) {
            inlineReplyFocused.value = false
        }
    }

    fun toggleExpanded() {
        setExpanded(!userExpanded.value)
    }

    fun setAnimationsFrozen(frozen: Boolean) {
        animationsFrozen.value = frozen
    }

    fun setInlineReplyFocused(focused: Boolean) {
        inlineReplyFocused.value = focused
    }

    fun updateCutoutGeometry(centerXOffsetPx: Int, topPx: Int) {
        cutoutCenterXOffsetPx.value = centerXOffsetPx
        cutoutTopPx.value = topPx
    }
}
