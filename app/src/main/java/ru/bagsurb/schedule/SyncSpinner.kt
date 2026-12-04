package ru.bagsurb.schedule

import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.view.animation.LinearInterpolator

internal class SyncSpinner(private val host: MainActivity) : View(host) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arc = RectF()
    private var angle = 0f
    private var anim: ValueAnimator? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (anim == null) {
            anim = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 850
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    angle = it.animatedValue as Float
                    invalidate()
                }
            }
        }
        if (anim?.isStarted == false) anim?.start()
    }

    override fun onDetachedFromWindow() {
        anim?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        val stroke = host.dp(2).toFloat()
        paint.strokeWidth = stroke
        val pad = stroke / 2f + host.dp(1)
        arc.set(pad, pad, w - pad, h - pad)
        if (arc.width() <= 0 || arc.height() <= 0) return
        paint.color = (host.accent and 0x00ffffff) or 0x33000000
        canvas.drawOval(arc, paint)
        paint.color = host.accent
        canvas.drawArc(arc, angle - 90f, 240f, false, paint)
    }
}
