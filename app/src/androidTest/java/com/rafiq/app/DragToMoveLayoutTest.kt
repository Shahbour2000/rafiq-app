package com.rafiq.app

import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** A touch that travels moves the window, and one that stays is a tap for what is inside. */
@RunWith(AndroidJUnit4::class)
class DragToMoveLayoutTest {

    private class Child(context: Context) : View(context) {
        val received = mutableListOf<Int>()

        override fun onTouchEvent(event: MotionEvent): Boolean {
            received += event.actionMasked
            return true
        }
    }

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var starts = 0
    private val moves = mutableListOf<Pair<Int, Int>>()

    private fun layout(child: View?): DragToMoveLayout {
        val layout = DragToMoveLayout(context, { starts++ }, { dx, dy -> moves += dx to dy })
        child?.let { layout.addView(it, FrameLayout.LayoutParams(SIZE, SIZE)) }
        val exactly = View.MeasureSpec.makeMeasureSpec(SIZE, View.MeasureSpec.EXACTLY)
        layout.measure(exactly, exactly)
        layout.layout(0, 0, SIZE, SIZE)
        return layout
    }

    private fun DragToMoveLayout.touch(action: Int, x: Int, y: Int) {
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, action, x.toFloat(), y.toFloat(), 0)
        dispatchTouchEvent(event)
        event.recycle()
    }

    @Test
    fun aTouchThatStaysReachesTheChildAndMovesNothing() = onMainThread {
        val child = Child(context)
        val layout = layout(child)

        layout.touch(MotionEvent.ACTION_DOWN, START, START)
        layout.touch(MotionEvent.ACTION_MOVE, START + slop, START)
        layout.touch(MotionEvent.ACTION_UP, START + slop, START)

        assertEquals(
            listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP), child.received,
        )
        assertEquals(0, starts)
        assertEquals(emptyList<Pair<Int, Int>>(), moves)
    }

    @Test
    fun aTouchThatTravelsIsTakenFromTheChildAndReportsTheDistance() = onMainThread {
        val child = Child(context)
        val layout = layout(child)
        val far = slop + 10

        layout.touch(MotionEvent.ACTION_DOWN, START, START)
        layout.touch(MotionEvent.ACTION_MOVE, START + far, START)
        layout.touch(MotionEvent.ACTION_MOVE, START + far, START + 7)
        layout.touch(MotionEvent.ACTION_UP, START + far, START + 7)

        // A cancel, never an up: the drag is not a tap.
        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL), child.received)
        assertEquals(1, starts)
        assertEquals(listOf(far to 7), moves)
    }

    @Test
    fun aDragThatStartsOutsideTheChildMovesToo() = onMainThread {
        val layout = layout(null)
        val far = slop + 10

        layout.touch(MotionEvent.ACTION_DOWN, START, START)
        layout.touch(MotionEvent.ACTION_MOVE, START, START - far)

        assertEquals(1, starts)
        assertEquals(listOf(0 to -far), moves)
    }

    private companion object {
        const val SIZE = 400
        const val START = 100
    }
}
