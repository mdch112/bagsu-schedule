package ru.bagsurb.schedule

import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import kotlin.math.abs
import kotlin.math.roundToInt

internal object ScheduleTransition {
    @JvmStatic fun show(a: MainActivity, reuseShell: Boolean) {
        a.day = MainActivity.studyDay(a.day)
        val sc = a.buildSchedulePage(a.day)
        a.root = sc.getChildAt(0) as LinearLayout
        a.scheduleScroll = sc
        val outgoing = a.schedulePage
        val dir = a.pendingScheduleDir
        a.pendingScheduleDir = 0
        val fadeMode = a.animateModeChange
        a.animateModeChange = false
        for (i in a.scheduleStage.childCount - 1 downTo 0) {
            val child = a.scheduleStage.getChildAt(i)
            if (child !== outgoing) {
                child.animate().cancel()
                a.scheduleStage.removeViewAt(i)
            }
        }
        a.scheduleStage.addView(sc, FrameLayout.LayoutParams(-1, -1))
        a.schedulePage = sc
        if (reuseShell) a.applyPressFeedback(sc)
        if (reuseShell && outgoing != null && outgoing !== sc && (dir != 0 || fadeMode)) {
            outgoing.animate().cancel()
            val ease = PathInterpolator(.22f, 1f, .36f, 1f)
            if (dir != 0) {
                val w = maxOf(1f, (if (a.scheduleStage.width > 0) a.scheduleStage.width else a.resources.displayMetrics.widthPixels).toFloat())
                var curX = outgoing.translationX
                if (dir > 0 && curX < -w) curX = -w
                if (dir < 0 && curX > w) curX = w
                val outTarget = -dir * w
                val inStart = curX + dir * w
                val remainFrac = (abs(outTarget - curX) / w).coerceIn(.35f, 1f)
                val dur = maxOf(160L, (290 * remainFrac).roundToInt().toLong())
                outgoing.animate().translationX(outTarget).alpha(.9f).setDuration(dur).setInterpolator(ease)
                    .withEndAction { a.scheduleStage.removeView(outgoing) }.start()
                sc.translationX = inStart
                sc.alpha = 1f
                sc.animate().translationX(0f).alpha(1f).setDuration(dur).setInterpolator(ease).start()
            } else {
                outgoing.animate().alpha(0f).translationY(-a.dp(8).toFloat()).setDuration(180).setInterpolator(ease)
                    .withEndAction { a.scheduleStage.removeView(outgoing) }.start()
                sc.alpha = 0f
                sc.translationY = a.dp(14).toFloat()
                sc.animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(ease).start()
            }
        } else if (outgoing != null && outgoing !== sc) {
            outgoing.animate().cancel()
            a.scheduleStage.removeView(outgoing)
        }
        if (!reuseShell) a.setContentView(a.scheduleShell)
    }
}
