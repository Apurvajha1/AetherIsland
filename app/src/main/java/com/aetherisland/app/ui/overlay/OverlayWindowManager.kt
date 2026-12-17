package com.aetherisland.app.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.service.ServiceLifecycleOwner
import com.aetherisland.app.ui.theme.AetherIslandTheme
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Manages the TYPE_ACCESSIBILITY_OVERLAY window using a rock-solid two-phase gate:
 * - Separate LaunchedEffect(visible, targetExpanded) so unrelated state ticks (music progress,
 *   isSplit, config changes) can NEVER cancel the collapse delay or snap the window mid-animation.
 * - Uses Gravity.TOP | Gravity.START + MATCH_PARENT while wide so Compose TopCenter is exact.
 */
class OverlayWindowManager(
    private val context: Context,
    private val lifecycleOwner: ServiceLifecycleOwner
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var rootView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lastFocusableState: Boolean? = null
    private var lastWatchOutsideState: Boolean? = null
    private var lastWideCanvas: Boolean? = null
    private var lastExpandTimestampMs: Long = 0L
    private var cutoutMeasured = false
    private val isUpdatingLayout = AtomicBoolean(false)

    private fun dpToPx(dp: Float): Int =
        (dp * context.resources.displayMetrics.density).roundToInt()

    private fun screenHeightDp(): Float {
        val metrics = context.resources.displayMetrics
        return metrics.heightPixels / metrics.density
    }

    @SuppressLint("ClickableViewAccessibility")
    fun attach() {
        if (rootView != null) return

        val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        val params = WindowManager.LayoutParams(
            dpToPx(160f),
            dpToPx(46f),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            baseFlags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = 10
            windowAnimations = 0
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val composeView = ComposeView(context).apply {
            setLayerType(View.LAYER_TYPE_NONE, null)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)

            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    val elapsedSinceExpand = SystemClock.elapsedRealtime() - lastExpandTimestampMs
                    if (elapsedSinceExpand > 400L && IslandRepository.state.value.mode == IslandMode.EXPANDED_CARD) {
                        IslandRepository.setExpanded(false)
                    }
                    true
                } else {
                    false
                }
            }

            setOnApplyWindowInsetsListener { _, insets ->
                measureCutoutIfNeeded(insets)
                insets
            }

            setContent {
                val islandState by IslandRepository.state.collectAsState()
                val visible = islandState.mode != IslandMode.HIDDEN && islandState.primaryActivity != null
                val targetExpanded = islandState.mode == IslandMode.EXPANDED_CARD
                val isSplit = islandState.mode == IslandMode.SPLIT_DUAL_PILL && islandState.secondaryActivity != null

                var visualExpanded by remember { mutableStateOf(false) }
                var windowIsWide by remember { mutableStateOf(false) }

                val safeWidth = if (islandState.config.autoCenterCutout) {
                    minOf(islandState.config.compactWidthDp, islandState.safeCompactMaxWidthDp)
                } else {
                    islandState.config.compactWidthDp
                }

                // Always keep fresh snapshot so the transition effect never gets cancelled by ticks
                val latestState by rememberUpdatedState(islandState)
                val latestSplit by rememberUpdatedState(isSplit)
                val latestSafeWidth by rememberUpdatedState(safeWidth)

                // Transition gate: keyed ONLY on visible & targetExpanded!
                LaunchedEffect(visible, targetExpanded) {
                    val targetVis = if (visible) View.VISIBLE else View.GONE
                    if (visibility != targetVis) {
                        visibility = targetVis
                    }

                    if (!visible) {
                        visualExpanded = false
                        windowIsWide = false
                        return@LaunchedEffect
                    }

                    if (targetExpanded) {
                        lastExpandTimestampMs = SystemClock.elapsedRealtime()
                        if (!windowIsWide) {
                            windowIsWide = true
                            val st = latestState
                            updateWindowLayout(
                                wideCanvas = true,
                                isSplit = latestSplit,
                                wantsKeyboardFocus = st.isInlineReplyFocused,
                                watchOutside = true,
                                configOffsetX = st.config.offsetX,
                                configOffsetY = st.config.offsetY,
                                compactWidthDp = latestSafeWidth,
                                compactHeightDp = st.config.compactHeightDp,
                                autoCenter = st.config.autoCenterCutout,
                                cutoutOffsetX = st.cutoutCenterXOffsetPx
                            )
                            // Wait 2 frames for SurfaceFlinger to lock the stationary MATCH_PARENT buffer
                            withFrameNanos { }
                            withFrameNanos { }
                        }
                        visualExpanded = true
                    } else {
                        // Phase 1: complete the entire collapse spring inside the stationary wide canvas
                        visualExpanded = false
                        if (windowIsWide) {
                            delay(540L)
                            windowIsWide = false
                        }
                        val st = latestState
                        updateWindowLayout(
                            wideCanvas = false,
                            isSplit = latestSplit,
                            wantsKeyboardFocus = false,
                            watchOutside = false,
                            configOffsetX = st.config.offsetX,
                            configOffsetY = st.config.offsetY,
                            compactWidthDp = latestSafeWidth,
                            compactHeightDp = st.config.compactHeightDp,
                            autoCenter = st.config.autoCenterCutout,
                            cutoutOffsetX = st.cutoutCenterXOffsetPx
                        )
                    }
                }

                // Separate layout sync for calibration sliders, split mode, and inline reply focus
                LaunchedEffect(
                    visible,
                    windowIsWide,
                    isSplit,
                    islandState.isInlineReplyFocused,
                    islandState.config.offsetX,
                    islandState.config.offsetY,
                    safeWidth,
                    islandState.config.compactHeightDp,
                    islandState.config.autoCenterCutout,
                    islandState.cutoutCenterXOffsetPx
                ) {
                    if (!visible) return@LaunchedEffect
                    // Never shrink prematurely while the collapse animation is still running
                    if (!targetExpanded && windowIsWide) return@LaunchedEffect

                    updateWindowLayout(
                        wideCanvas = windowIsWide,
                        isSplit = isSplit,
                        wantsKeyboardFocus = islandState.isInlineReplyFocused && windowIsWide,
                        watchOutside = windowIsWide,
                        configOffsetX = islandState.config.offsetX,
                        configOffsetY = islandState.config.offsetY,
                        compactWidthDp = safeWidth,
                        compactHeightDp = islandState.config.compactHeightDp,
                        autoCenter = islandState.config.autoCenterCutout,
                        cutoutOffsetX = islandState.cutoutCenterXOffsetPx
                    )
                }

                AetherIslandTheme(themeId = islandState.config.appTheme) {
                    DynamicIslandRoot(
                        state = islandState,
                        visualExpanded = visualExpanded,
                        windowIsWide = windowIsWide
                    )
                }
            }
        }

        layoutParams = params
        rootView = composeView
        windowManager.addView(composeView, params)
    }

    fun detach() {
        val view = rootView ?: return
        view.setOnTouchListener(null)
        view.setOnApplyWindowInsetsListener(null)
        try {
            windowManager.removeViewImmediate(view)
        } catch (_: Exception) {
        }
        rootView = null
        layoutParams = null
        lastFocusableState = null
        lastWatchOutsideState = null
        lastWideCanvas = null
        cutoutMeasured = false
    }

    private fun measureCutoutIfNeeded(insets: WindowInsets) {
        if (cutoutMeasured) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            cutoutMeasured = true
            return
        }
        val cutout = insets.displayCutout ?: return
        val rects = cutout.boundingRects
        if (rects.isEmpty()) return

        val metrics = context.resources.displayMetrics
        val screenWidthPx = metrics.widthPixels
        val screenW = screenWidthPx / metrics.density
        val primaryRect = rects.first()
        val cutoutCenterX = primaryRect.centerX()
        val deltaFromScreenCenter = cutoutCenterX - (screenWidthPx / 2)
        val clampedDeltaX = if (abs(deltaFromScreenCenter) <= 6) 0 else deltaFromScreenCenter
        val cutoutWidthDp = primaryRect.width() / metrics.density

        val safeBarrierWidthDp = (screenW * 0.46f)
            .coerceIn((cutoutWidthDp + 80f).coerceAtMost(176f), 176f)

        cutoutMeasured = true
        IslandRepository.updateCutoutGeometry(
            centerXOffsetPx = clampedDeltaX,
            topPx = primaryRect.top.coerceAtLeast(0),
            safeMaxWidthDp = safeBarrierWidthDp
        )
    }

    private fun updateWindowLayout(
        wideCanvas: Boolean,
        isSplit: Boolean,
        wantsKeyboardFocus: Boolean,
        watchOutside: Boolean,
        configOffsetX: Int,
        configOffsetY: Int,
        compactWidthDp: Float,
        compactHeightDp: Float,
        autoCenter: Boolean,
        cutoutOffsetX: Int
    ) {
        if (!isUpdatingLayout.compareAndSet(false, true)) return
        try {
            val view = rootView ?: return
            val params = layoutParams ?: return
            if (!view.isAttachedToWindow) return

            val screenH = screenHeightDp()
            val expandedCanvasH = (screenH * 0.30f).coerceIn(228f, 272f)

            // Reserve symmetrical space for the detached satellite bubble on the right without
            // shifting the centered main pill when compact.
            val compactWindowW = if (isSplit) {
                compactWidthDp + (compactHeightDp * 2f) + 28f
            } else {
                compactWidthDp + 16f
            }
            val targetWidthPx = if (wideCanvas) WindowManager.LayoutParams.MATCH_PARENT else dpToPx(compactWindowW)
            val targetHeightPx = if (wideCanvas) dpToPx(expandedCanvasH) else dpToPx(compactHeightDp + 12f)
            val targetGravity = if (wideCanvas) (Gravity.TOP or Gravity.START) else (Gravity.TOP or Gravity.CENTER_HORIZONTAL)

            val targetX = if (wideCanvas) 0 else (if (autoCenter) cutoutOffsetX else 0) + configOffsetX
            val targetY = configOffsetY.coerceAtLeast(10)

            val boundsChanged = params.width != targetWidthPx || params.height != targetHeightPx
            val flagsChanged = lastFocusableState != wantsKeyboardFocus ||
                lastWatchOutsideState != watchOutside
            val posChanged = params.x != targetX || params.y != targetY || params.gravity != targetGravity
            val wideChanged = lastWideCanvas != wideCanvas

            if (!boundsChanged && !flagsChanged && !posChanged && !wideChanged) return

            lastWideCanvas = wideCanvas
            lastFocusableState = wantsKeyboardFocus
            lastWatchOutsideState = watchOutside

            var flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

            if (!wantsKeyboardFocus) {
                flags = flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            }
            if (watchOutside) {
                flags = flags or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
            }

            params.gravity = targetGravity
            params.width = targetWidthPx
            params.height = targetHeightPx
            params.flags = flags
            params.x = targetX
            params.y = targetY
            params.windowAnimations = 0

            try {
                windowManager.updateViewLayout(view, params)
            } catch (_: Exception) {
            }
        } finally {
            isUpdatingLayout.set(false)
        }
    }
}
