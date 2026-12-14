package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView

internal object FrostedScrollScreen {
    @JvmStatic fun build(a: MainActivity, scroll: ScrollView, header: View, trackAppearanceRefs: Boolean): FrameLayout {
        val screen = FrameLayout(a)
        screen.setBackgroundColor(Color.TRANSPARENT)
        if (trackAppearanceRefs) a.appearanceRoot = screen
        screen.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        val topH = a.insetTop + a.dp(82)
        val blurHelper = if (Build.VERSION.SDK_INT >= 31) BlurHelper() else null
        val blurOverlay = object : View(a) {
            private val tintPaint = Paint()
            private val maskPaint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
            private var inBlurDraw = false
            override fun onDraw(c: Canvas) {
                val w = width
                val h = height
                if (w <= 0 || h <= 0) return
                if (Build.VERSION.SDK_INT >= 31 && blurHelper != null && c.isHardwareAccelerated && !inBlurDraw) {
                    inBlurDraw = true
                    try {
                        val save = c.saveLayer(0f, 0f, w.toFloat(), h.toFloat(), null)
                        blurHelper.drawBlurredScrollTop(c, w, h, a.dp(14).toFloat(), a.backdrop(), scroll, screen.height)
                        val high = (a.bg and 0x00ffffff) or 0x84000000.toInt()
                        val middle = (a.bg and 0x00ffffff) or 0x3c000000
                        val zero = a.bg and 0x00ffffff
                        tintPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(high, middle, zero), floatArrayOf(0f, .62f, 1f), Shader.TileMode.CLAMP)
                        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), tintPaint)
                        maskPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(Color.BLACK, Color.BLACK, Color.TRANSPARENT), floatArrayOf(0f, .62f, 1f), Shader.TileMode.CLAMP)
                        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), maskPaint)
                        c.restoreToCount(save)
                    } finally {
                        inBlurDraw = false
                    }
                } else {
                    val top = (a.bg and 0x00ffffff) or 0xd8000000.toInt()
                    val middle = (a.bg and 0x00ffffff) or 0x84000000.toInt()
                    val zero = a.bg and 0x00ffffff
                    tintPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(top, middle, zero), floatArrayOf(0f, .64f, 1f), Shader.TileMode.CLAMP)
                    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), tintPaint)
                }
            }
        }
        if (trackAppearanceRefs) a.appearanceBlurHeader = blurOverlay
        screen.addView(blurOverlay, FrameLayout.LayoutParams(-1, topH, Gravity.TOP))
        val bottomFade = object : View(a) {
            private val paint = Paint()
            private var lastHeight = 0
            private var lastColor = 0
            private fun updateFade(h: Int, background: Int) {
                if (lastHeight == h && lastColor == background) return
                lastHeight = h
                lastColor = background
                val rgb = background and 0x00ffffff
                paint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), rgb, rgb or 0x48000000, Shader.TileMode.CLAMP)
            }
            override fun onDraw(c: Canvas) {
                val w = width
                val h = height
                if (w <= 0 || h <= 0) return
                updateFade(h, a.bg2)
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
            }
        }
        if (trackAppearanceRefs) a.appearanceBottomFade = bottomFade
        screen.addView(bottomFade, FrameLayout.LayoutParams(-1, a.insetBottom + a.dp(20), Gravity.BOTTOM))
        screen.addView(header, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
        scroll.viewTreeObserver.addOnScrollChangedListener { blurOverlay.invalidate() }
        return screen
    }
}
