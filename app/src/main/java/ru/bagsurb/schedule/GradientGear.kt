package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

internal class GradientGear(private val host: MainActivity) : View(host) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        c.save()
        c.translate(w / 2f, h / 2f)
        val scale = minOf(w, h) / 24f
        c.scale(scale, scale)
        paint.color = host.accent
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.9f
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeCap = Paint.Cap.ROUND
        path.reset()
        for (i in 0 until 8) {
            for (j in 0 until 4) {
                val angle = (i * 45 + j * 11.25 - 90) * Math.PI / 180.0
                val radius = if (j == 1 || j == 2) 10f else 7.6f
                val x = cos(angle).toFloat() * radius
                val y = sin(angle).toFloat() * radius
                if (i == 0 && j == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }
        path.close()
        c.drawPath(path, paint)
        c.drawCircle(0f, 0f, 3.1f, paint)
        c.restore()
    }
}
