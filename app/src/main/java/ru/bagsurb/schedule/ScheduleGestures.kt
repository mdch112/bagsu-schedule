package ru.bagsurb.schedule

import android.view.MotionEvent
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.roundToInt

internal object ScheduleGestures {
    @JvmStatic fun handle(a: MainActivity, e: MotionEvent): Boolean? {
        if (a.useCompose() || a.editing || a.changesPage) return null
        val action = e.actionMasked
        if (action == MotionEvent.ACTION_DOWN) {
            a.x = e.x
            a.y = e.y
            a.draggingSchedule = false
            a.dragBaseX = 0f
            a.pullTop = a.scheduleScroll == null || !a.scheduleScroll.canScrollVertically(-1)
        } else if (action == MotionEvent.ACTION_MOVE) {
            val dx = e.x - a.x
            val dy = e.y - a.y
            if (!a.draggingSchedule && a.schedulePage != null && a.scheduleStage != null &&
                abs(dx) > a.dp(20) && abs(dx) > abs(dy) * 1.4f) {
                a.draggingSchedule = true
                a.schedulePage.animate().cancel()
                a.dragBaseX = a.schedulePage.translationX
                a.clearDragNeighbors(null)
                for (i in a.scheduleStage.childCount - 1 downTo 0) {
                    val child = a.scheduleStage.getChildAt(i)
                    if (child !== a.schedulePage) {
                        child.animate().cancel()
                        a.scheduleStage.removeViewAt(i)
                    }
                }
                val cancel = MotionEvent.obtain(e)
                cancel.action = MotionEvent.ACTION_CANCEL
                a.dispatchOriginal(cancel)
                cancel.recycle()
            }
            if (a.draggingSchedule && a.schedulePage != null && a.scheduleStage != null) {
                val width = maxOf(1f, (if (a.scheduleStage.width > 0) a.scheduleStage.width else a.resources.displayMetrics.widthPixels).toFloat())
                val totalDx = (a.dragBaseX + dx).coerceIn(-width, width)
                a.schedulePage.animate().cancel()
                a.schedulePage.translationX = totalDx
                a.schedulePage.alpha = 1f
                val dir = if (totalDx < -1f) 1 else if (totalDx > 1f) -1 else 0
                if (dir != 0) {
                    var neighbor = if (dir > 0) a.dragNextPage else a.dragPrevPage
                    val other = if (dir > 0) a.dragPrevPage else a.dragNextPage
                    other?.visibility = View.GONE
                    if (neighbor == null) {
                        neighbor = a.buildSchedulePage(MainActivity.shiftDay(a.day, a.week, dir))
                        a.applyPressFeedback(neighbor)
                        a.scheduleStage.addView(neighbor, FrameLayout.LayoutParams(-1, -1))
                        if (dir > 0) a.dragNextPage = neighbor else a.dragPrevPage = neighbor
                    }
                    neighbor.animate().cancel()
                    neighbor.visibility = View.VISIBLE
                    neighbor.translationX = totalDx + dir * width
                    neighbor.alpha = 1f
                } else {
                    a.dragPrevPage?.visibility = View.GONE
                    a.dragNextPage?.visibility = View.GONE
                }
                return true
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            val dx = e.x - a.x
            val dy = e.y - a.y
            if (a.draggingSchedule) {
                a.draggingSchedule = false
                val width = maxOf(1f, (if (a.scheduleStage != null && a.scheduleStage.width > 0) a.scheduleStage.width else a.resources.displayMetrics.widthPixels).toFloat())
                val totalDx = (a.dragBaseX + dx).coerceIn(-width, width)
                val dir = if (totalDx < 0) 1 else -1
                var neighbor = if (dir > 0) a.dragNextPage else a.dragPrevPage
                val ease = PathInterpolator(.22f, 1f, .36f, 1f)
                if (action == MotionEvent.ACTION_UP && abs(totalDx) > a.dp(65) && a.schedulePage != null && a.scheduleStage != null) {
                    if (neighbor == null) {
                        neighbor = a.buildSchedulePage(MainActivity.shiftDay(a.day, a.week, dir))
                        a.applyPressFeedback(neighbor)
                        a.scheduleStage.addView(neighbor, FrameLayout.LayoutParams(-1, -1))
                        neighbor.translationX = totalDx + dir * width
                    }
                    a.clearDragNeighbors(neighbor)
                    a.dragPrevPage = null
                    a.dragNextPage = null
                    val outgoing = a.schedulePage
                    val incoming = neighbor
                    a.day = MainActivity.shiftDay(a.day, a.week, dir)
                    a.schedulePage = incoming
                    a.scheduleScroll = incoming
                    val outTarget = -dir * width
                    val remainFrac = (abs(outTarget - totalDx) / width).coerceIn(.25f, 1f)
                    val duration = maxOf(140L, (280 * remainFrac).roundToInt().toLong())
                    outgoing.animate().cancel()
                    outgoing.animate().translationX(outTarget).alpha(1f).setDuration(duration).setInterpolator(ease)
                        .withEndAction { a.scheduleStage.removeView(outgoing) }.start()
                    incoming.animate().cancel()
                    incoming.visibility = View.VISIBLE
                    incoming.alpha = 1f
                    incoming.animate().translationX(0f).alpha(1f).setDuration(duration).setInterpolator(ease).start()
                } else {
                    if (a.schedulePage != null) {
                        a.schedulePage.animate().cancel()
                        a.schedulePage.animate().translationX(0f).alpha(1f).setDuration(240).setInterpolator(ease).start()
                    }
                    if (neighbor != null && a.scheduleStage != null) {
                        val cancelNeighbor = neighbor
                        a.clearDragNeighbors(cancelNeighbor)
                        a.dragPrevPage = null
                        a.dragNextPage = null
                        cancelNeighbor.animate().cancel()
                        cancelNeighbor.animate().translationX(dir * width).setDuration(240).setInterpolator(ease)
                            .withEndAction { a.scheduleStage.removeView(cancelNeighbor) }.start()
                    } else a.clearDragNeighbors(null)
                }
                return true
            }
            if (action == MotionEvent.ACTION_UP) {
                if (abs(dx) > a.dp(70) && abs(dx) > abs(dy) * 1.5) {
                    val dir = if (dx < 0) 1 else -1
                    a.pendingScheduleDir = dir
                    a.day = MainActivity.shiftDay(a.day, a.week, dir)
                    a.show()
                    return true
                }
                if (dy > a.dp(75) && abs(dy) > abs(dx) * 2 && a.pullTop) {
                    a.sync()
                    return true
                }
            }
        }
        return null
    }
}
