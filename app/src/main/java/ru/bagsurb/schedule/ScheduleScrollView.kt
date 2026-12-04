package ru.bagsurb.schedule

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.animation.DecelerateInterpolator
import android.widget.ScrollView
import kotlin.math.roundToInt

internal open class ScheduleScrollView(private val host: MainActivity, context: Context) : ScrollView(context) {
    @JvmField var barTopPad = host.dp(8)
    @JvmField var barBotPad = host.dp(12)
    private var thumbAlpha = 0f
    private var fadeAnim: ValueAnimator? = null
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val hideRun = Runnable { animateThumb(0f, 320) }

    init {
        isVerticalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_ALWAYS
    }

    private fun animateThumb(target: Float, durationMs: Long) {
        fadeAnim?.cancel()
        fadeAnim = ValueAnimator.ofFloat(thumbAlpha, target).apply {
            duration = durationMs
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                thumbAlpha = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun canScrollNow() = childCount > 0 && getChildAt(0).height > height + host.dp(6)

    fun wakeThumb() {
        if (!canScrollNow()) {
            if (thumbAlpha > 0f) {
                thumbAlpha = 0f
                invalidate()
            }
            return
        }
        removeCallbacks(hideRun)
        if (thumbAlpha < .98f) animateThumb(1f, 110)
        postDelayed(hideRun, 900)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(hideRun)
        fadeAnim?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        if (t != oldt) wakeThumb()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN || ev.actionMasked == MotionEvent.ACTION_MOVE) wakeThumb()
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchDraw(c: Canvas) {
        super.dispatchDraw(c)
        if (thumbAlpha <= .01f || childCount == 0) return
        val contentH = getChildAt(0).height
        val viewH = height
        val maxScroll = contentH - viewH
        if (maxScroll <= host.dp(6)) return
        val trackTop = (scrollY + barTopPad).toFloat()
        val trackBot = (scrollY + viewH - barBotPad).toFloat()
        val trackH = trackBot - trackTop
        if (trackH <= host.dp(24)) return
        val barW = host.dp(4).toFloat()
        val right = (scrollX + width - host.dp(5)).toFloat()
        val left = right - barW
        val radius = barW / 2f
        val trackAlpha = (0x28 * thumbAlpha).roundToInt()
        trackPaint.color = (host.ink and 0x00ffffff) or (trackAlpha shl 24)
        rect.set(left, trackTop, right, trackBot)
        c.drawRoundRect(rect, radius, radius, trackPaint)
        val thumbH = maxOf(host.dp(32).toFloat(), minOf(trackH, trackH * (viewH.toFloat() / contentH)))
        val ratio = (scrollY.toFloat() / maxScroll).coerceIn(0f, 1f)
        val thumbTop = trackTop + (trackH - thumbH) * ratio
        val alpha = (0xd8 * thumbAlpha).roundToInt()
        thumbPaint.color = (host.accent and 0x00ffffff) or (alpha shl 24)
        rect.set(left, thumbTop, right, thumbTop + thumbH)
        c.drawRoundRect(rect, radius, radius, thumbPaint)
    }
}
