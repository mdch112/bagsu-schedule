package ru.bagsurb.schedule

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.PathInterpolator
import android.widget.FrameLayout

internal object WindowPages {
    @JvmStatic fun setContent(a: MainActivity, content: View) {
        a.ensureWindowHost()
        a.applyPressFeedback(content)
        a.glassSource = if (a.style() != 1) null else a.backdropView
        content.setBackgroundColor(Color.TRANSPARENT)
        if (a.style() == 1) a.bindGlass(content)
        var outgoing: View? = null
        for (i in a.pageHost.childCount - 1 downTo 0) {
            val child = a.pageHost.getChildAt(i)
            if (child === content) continue
            if (outgoing == null && child.visibility == View.VISIBLE) outgoing = child
            else {
                child.animate().cancel()
                a.pageHost.removeViewAt(i)
            }
        }
        if (content.parent !== a.pageHost) {
            (content.parent as? ViewGroup)?.removeView(content)
            a.pageHost.addView(content, FrameLayout.LayoutParams(-1, -1))
        }
        val dir = a.pendingPageAnim
        a.pendingPageAnim = 0
        val modeAnim = a.animateModeChange
        a.animateModeChange = false
        if (outgoing != null && dir != 0) {
            val outView = outgoing
            outView.animate().cancel()
            content.animate().cancel()
            val w = maxOf(1f, (if (a.pageHost.width > 0) a.pageHost.width else a.resources.displayMetrics.widthPixels).toFloat())
            val ease = PathInterpolator(.22f, 1f, .36f, 1f)
            if (dir > 0) {
                outView.animate().translationX(-w * .24f).alpha(0f).setDuration(240).setInterpolator(ease)
                    .withEndAction {
                        outView.translationX = 0f
                        outView.alpha = 1f
                        a.pageHost.removeView(outView)
                    }.start()
                content.translationX = w * .32f
                content.alpha = 0f
                content.animate().translationX(0f).alpha(1f).setDuration(280).setInterpolator(ease).start()
            } else {
                outView.bringToFront()
                outView.animate().translationX(w * .32f).alpha(0f).setDuration(220).setInterpolator(ease)
                    .withEndAction {
                        outView.translationX = 0f
                        outView.alpha = 1f
                        a.pageHost.removeView(outView)
                    }.start()
                content.translationX = -w * .24f
                content.alpha = 0f
                content.animate().translationX(0f).alpha(1f).setDuration(260).setInterpolator(ease).start()
            }
        } else {
            if (outgoing != null) {
                outgoing.animate().cancel()
                a.pageHost.removeView(outgoing)
            }
            content.translationX = 0f
            content.alpha = 1f
            if (modeAnim) {
                content.alpha = 0f
                content.translationY = a.dp(8).toFloat()
                content.animate().alpha(1f).translationY(0f).setDuration(180).setInterpolator(DecelerateInterpolator()).start()
            }
        }
    }
}
