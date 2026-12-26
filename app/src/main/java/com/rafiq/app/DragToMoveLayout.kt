package com.rafiq.app

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import kotlin.math.abs

/**
 * The root of the floating window: a touch that travels moves the window, a touch that stays is a normal tap.
 *
 * Done here and not with a Compose drag gesture because the window moves under the finger. Positions relative to
 * the window then stop meaning anything; only the raw screen position does.
 */
@SuppressLint("ViewConstructor") // Only ever built in code, by FloatingCounterService.
class DragToMoveLayout(
    context: Context,
    private val onDragStart: () -> Unit,
    /** Distance from where the drag began, in pixels. */
    private val onDrag: (dx: Int, dy: Int) -> Unit,
) : FrameLayout(context) {
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var dragging = false

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                dragging = false
            }
            MotionEvent.ACTION_MOVE -> if (!dragging && travelled(event)) {
                // From here on the children get a cancel, so a drag is never counted as a tap.
                dragging = true
                onDragStart()
            }
        }
        return dragging
    }

    @SuppressLint("ClickableViewAccessibility") // A drag only; the taps belong to the children.
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!dragging && event.actionMasked == MotionEvent.ACTION_MOVE && travelled(event)) {
            dragging = true
            onDragStart()
        }
        if (dragging && event.actionMasked == MotionEvent.ACTION_MOVE) {
            onDrag((event.rawX - downX).toInt(), (event.rawY - downY).toInt())
        }
        return true
    }

    private fun travelled(event: MotionEvent) = abs(event.rawX - downX) > slop || abs(event.rawY - downY) > slop
}
