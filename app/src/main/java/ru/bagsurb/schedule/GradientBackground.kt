package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object GradientBackground {
    @JvmStatic fun getDegrees(p: SharedPreferences): Int {
        if (p.contains("gradientDegrees")) {
            val d = p.getInt("gradientDegrees", 135)
            return ((d % 360) + 360) % 360
        }
        return when (p.getInt("gradientAngle", 0).coerceIn(0, 3)) {
            1 -> 180
            2 -> 90
            3 -> 225
            else -> 135
        }
    }

    @JvmStatic fun setDegrees(p: SharedPreferences, deg: Int) {
        val norm = ((deg % 360) + 360) % 360
        val ed = p.edit().putInt("gradientDegrees", norm)
        when (norm) {
            135 -> ed.putInt("gradientAngle", 0)
            180 -> ed.putInt("gradientAngle", 1)
            90 -> ed.putInt("gradientAngle", 2)
            225 -> ed.putInt("gradientAngle", 3)
        }
        ed.apply()
    }

    @JvmStatic fun drawable(a: MainActivity, cols: IntArray?, deg: Int, cornerPx: Float): Drawable {
        val colors = if (cols != null && cols.size >= 2) cols.clone() else intArrayOf(a.bg, a.bg2)
        val angle = ((deg % 360) + 360) % 360
        return object : Drawable() {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
            private val rect = RectF()
            private var shader: LinearGradient? = null
            private var lastL = Int.MIN_VALUE
            private var lastT = Int.MIN_VALUE
            private var lastW = -1
            private var lastH = -1
            override fun draw(c: Canvas) {
                val b = bounds
                val w = b.width()
                val h = b.height()
                if (w <= 0 || h <= 0) return
                if (shader == null || b.left != lastL || b.top != lastT || w != lastW || h != lastH) {
                    lastL = b.left
                    lastT = b.top
                    lastW = w
                    lastH = h
                    val rad = Math.toRadians(angle.toDouble())
                    val ux = sin(rad).toFloat()
                    val uy = -cos(rad).toFloat()
                    val halfLen = (abs(ux) * w + abs(uy) * h) * .5f
                    val cx = b.left + w * .5f
                    val cy = b.top + h * .5f
                    shader = LinearGradient(cx - ux * halfLen, cy - uy * halfLen,
                        cx + ux * halfLen, cy + uy * halfLen, colors, null, Shader.TileMode.CLAMP)
                    paint.shader = shader
                }
                if (cornerPx > 0) {
                    rect.set(b)
                    c.drawRoundRect(rect, cornerPx, cornerPx, paint)
                } else c.drawRect(b, paint)
            }
            override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
            override fun setColorFilter(filter: ColorFilter?) { paint.colorFilter = filter; invalidateSelf() }
            @Deprecated("Deprecated in Android")
            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }
}
