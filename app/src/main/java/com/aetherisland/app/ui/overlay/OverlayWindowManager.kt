package com.aetherisland.app.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.aetherisland.app.domain.model.IslandMode
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.service.ServiceLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

class OverlayWindowManager(
    private val context: Context,
    private val lifecycleOwner: ServiceLifecycleOwner
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var rootView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lastFocusableState: Boolean? = null
    private var lastWatchOutsideState: Boolean? = null
    private var lastExpandedBounds: Boolean? = null
    private var cutoutMeasured = false

    private fun dpToPx(dp: Float): Int =
        (dp * context.resources.displayMetrics.density).roundToInt()

    @SuppressLint("ClickableViewAccessibility")
    fun attach() {
        if (rootView != null) return

        val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        // Keep width fixed at 372dp forever so WindowManager never re-centers or jumps horizontally
        val params = WindowManager.LayoutParams(
            dpToPx(372f),
            dpToPx(50f),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            baseFlags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = 0
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val composeView = ComposeView(context).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)

            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    if (IslandRepository.state.value.mode == IslandMode.EXPANDED_CARD) {
                        IslandRepository.setExpanded(false)
                    }
                    true
                } else {
                    false
                }
            }

            setOnApplyWindowInsetsListener { _, insets ->
                if (!cutoutMeasured) {
                    measureCutoutOnce(insets)
                }
                insets
            }

            setContent {
                val islandState by IslandRepository.state.collectAsState()
                val visible = islandState.mode != IslandMode.HIDDEN && islandState.primaryActivity != null
                val isExpanded = islandState.mode == IslandMode.EXPANDED_CARD

                LaunchedEffect(
                    visible,
                    isExpanded,
                    islandState.isInlineReplyFocused,
                    islandState.config.offsetX,
                    islandState.config.offsetY,
                    islandState.config.compactHeightDp,
                    islandState.config.autoCenterCutout,
                    islandState.cutoutCenterXOffsetPx
                ) {
                    val targetVis = if (visible) View.VISIBLE else View.GONE
                    if (visibility != targetVis) {
                        visibility = targetVis
                    }

                    if (!isExpanded && lastExpandedBounds == true) {
                        // Wait until the collapse spring finishes completely before shrinking window height
                        delay(520L)
                    }

                    updateWindowLayout(
                        isExpanded = isExpanded,
                        wantsKeyboardFocus = islandState.isInlineReplyFocused,
                        watchOutside = isExpanded,
                        configOffsetX = islandState.config.offsetX,
                        configOffsetY = islandState.config.offsetY,
                        compactHeightDp = islandState.config.compactHeightDp,
                        autoCenter = islandState.config.autoCenterCutout,
                        cutoutOffsetX = islandState.cutoutCenterXOffsetPx
                    )
                }

                DynamicIslandRoot(state = islandState)
            }
        }

        layoutParams = params
        rootView = composeView
        windowManager.addView(composeView, params)
    }

    fun detach() {
        val view = rootView ?: return
        try {
            windowManager.removeViewImmediate(view)
        } catch (_: Exception) {
        }
        rootView = null
        layoutParams = null
        lastFocusableState = null
        lastWatchOutsideState = null
        lastExpandedBounds = null
        cutoutMeasured = false
    }

    private fun measureCutoutOnce(insets: WindowInsets) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            cutoutMeasured = true
            return
        }
        val cutout = insets.displayCutout ?: return
        val rects = cutout.boundingRects
        if (rects.isEmpty()) return

        val metrics = context.resources.displayMetrics
        val screenWidthPx = metrics.widthPixels
        val screenWidthDp = screenWidthPx / metrics.density
        val primaryRect = rects.first()
        val cutoutCenterX = primaryRect.centerX()
        val deltaFromScreenCenter = cutoutCenterX - (screenWidthPx / 2)
        val clampedDeltaX = if (abs(deltaFromScreenCenter) <= 6) 0 else deltaFromScreenCenter
        val cutoutWidthDp = primaryRect.width() / metrics.density

        val safeBarrierWidthDp = (screenWidthDp * 0.40f)
            .coerceIn((cutoutWidthDp + 68f).coerceAtMost(156f), 156f)

        cutoutMeasured = true
        IslandRepository.updateCutoutGeometry(
            centerXOffsetPx = clampedDeltaX,
            topPx = primaryRect.top.coerceAtLeast(0),
            safeMaxWidthDp = safeBarrierWidthDp
        )
    }

    private fun updateWindowLayout(
        isExpanded: Boolean,
        wantsKeyboardFocus: Boolean,
        watchOutside: Boolean,
        configOffsetX: Int,
        configOffsetY: Int,
        compactHeightDp: Float,
        autoCenter: Boolean,
        cutoutOffsetX: Int
    ) {
        val view = rootView ?: return
        val params = layoutParams ?: return

        val targetHeightPx = if (isExpanded) dpToPx(248f) else dpToPx(compactHeightDp + 18f)
        val targetX = (if (autoCenter) cutoutOffsetX else 0) + configOffsetX
        val targetY = configOffsetY

        val heightChanged = params.height != targetHeightPx
        val flagsChanged = lastFocusableState != wantsKeyboardFocus ||
            lastWatchOutsideState != watchOutside
        val posChanged = params.x != targetX || params.y != targetY

        if (!heightChanged && !flagsChanged && !posChanged) return

        lastExpandedBounds = isExpanded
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

        params.height = targetHeightPx
        params.flags = flags
        params.x = targetX
        params.y = targetY

        if (view.isAttachedToWindow) {
            try {
                windowManager.updateViewLayout(view, params)
            } catch (_: Exception) {
            }
        }
    }
}
