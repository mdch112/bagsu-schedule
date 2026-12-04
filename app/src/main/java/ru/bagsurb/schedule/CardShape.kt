package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build

internal object CardShape {
    @JvmStatic fun create(a: MainActivity, color: Int, r: Int): Drawable {
        if (color != a.card || a.style() == 0) {
            return GradientDrawable().apply {
                setColor(color)
                cornerRadius = a.dp(r).toFloat()
                if (color == a.card && a.getPreferences(0).getInt("themeContrast", 50) >= 65)
                    setStroke(a.dp(1), (a.accent and 0x00ffffff) or 0x33000000)
            }
        }
        if (a.style() == 1 && Build.VERSION.SDK_INT >= 33)
            return GlassDrawable(a, a.dp(r).toFloat(), a.bg, a.bg2, a.accent, color, a.getPreferences(0))
        if (a.style() == 1) {
            return GradientDrawable().apply {
                setColor((color and 0xffffff) or 0x55000000)
                cornerRadius = a.dp(r).toFloat()
                setStroke(a.dp(1), if (a.contrast(a.bg) == -1) 0x55ffffff else 0x33000000)
            }
        }
        val mode = a.style()
        val prefs = a.getPreferences(0)
        return object : Drawable() {
            private val paint = Paint(3)
            private val b = RectF()
            override fun draw(c: Canvas) {
                b.set(bounds)
                b.inset(a.dp(1).toFloat(), a.dp(1).toFloat())
                val rad = a.dp(r).toFloat()
                val matte = prefs.getInt("matte", 25)
                val shine = prefs.getInt("shine", 65)
                val opacity = prefs.getInt("opacity", 70)
                val edge = prefs.getInt("stroke", 65)
                val light = a.contrast(a.bg) != -1
                val tint = color and 0xffffff
                val alpha = ((if (mode == 1) 25 + matte * .65 else 65 + matte * 1.6) * opacity / 100).toInt().coerceIn(0, 255)
                paint.color = (alpha shl 24) or tint
                c.drawRoundRect(b, rad, rad, paint)
                if (b.width() <= 0 || b.height() <= 0) return
                val highlight = (minOf(255, shine * 2) shl 24) or 0xffffff
                val shade = (minOf(100, edge) shl 24) or if (light) 0x555577 else 0
                paint.shader = LinearGradient(b.left, b.top, b.right, b.bottom,
                    intArrayOf(highlight, 0x00ffffff, 0x00ffffff, shade), floatArrayOf(0f, .22f, .72f, 1f), Shader.TileMode.CLAMP)
                c.drawRoundRect(b, rad, rad, paint)
                paint.shader = null
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = a.dp(if (mode == 1) 2 else 1).toFloat()
                paint.shader = LinearGradient(b.left, b.top, b.right, b.bottom,
                    intArrayOf((minOf(255, edge * 2) shl 24) or if (light) 0x777799 else 0xffffff,
                        (edge / 3 shl 24) or 0x777799, (edge shl 24) or if (light) 0x777799 else 0xffffff),
                    null, Shader.TileMode.CLAMP)
                c.drawRoundRect(b, rad, rad, paint)
                paint.shader = null
                if (mode == 1) {
                    b.inset(a.dp(3).toFloat(), a.dp(3).toFloat())
                    if (b.width() > 0 && b.height() > 0) {
                        paint.strokeWidth = a.dp(1).toFloat()
                        paint.color = if (light) 0xccffffff.toInt() else 0x55ffffff
                        c.drawRoundRect(b, maxOf(0f, rad - a.dp(3)), maxOf(0f, rad - a.dp(3)), paint)
                    }
                }
                paint.style = Paint.Style.FILL
            }
            override fun setAlpha(alpha: Int) {}
            override fun setColorFilter(filter: ColorFilter?) {}
            @Deprecated("Deprecated in Android")
            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }
}
