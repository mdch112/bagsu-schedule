package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.widget.LinearLayout
import kotlin.math.cos
import kotlin.math.sin

internal object HeaderIcon {
    @JvmStatic fun create(a: MainActivity, gear: Boolean, click: Runnable): View {
        val v = object : View(a) {
            private val paint = Paint(3)
            private val path = Path()
            private val arrows = Path()
            override fun onDraw(c: Canvas) {
                c.save()
                c.translate(width / 2f, height / 2f)
                c.scale(a.dp(24) / 24f, a.dp(24) / 24f)
                paint.color = a.accent
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                paint.strokeJoin = Paint.Join.ROUND
                paint.strokeCap = Paint.Cap.ROUND
                if (gear) {
                    path.reset()
                    for (i in 0 until 8) for (j in 0 until 4) {
                        val angle = (i * 45 + j * 11.25 - 90) * Math.PI / 180
                        val r = if (j == 1 || j == 2) 10f else 7.8f
                        val x = cos(angle).toFloat() * r
                        val y = sin(angle).toFloat() * r
                        if (i == 0 && j == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    c.drawPath(path, paint)
                    c.drawCircle(0f, 0f, 3.2f, paint)
                } else {
                    arrows.reset()
                    arrows.moveTo(-8f, -3f)
                    arrows.cubicTo(-6f, -9f, 2f, -11f, 8f, -4f)
                    arrows.moveTo(8f, -10f)
                    arrows.lineTo(8f, -4f)
                    arrows.lineTo(2f, -4f)
                    arrows.moveTo(8f, 3f)
                    arrows.cubicTo(6f, 9f, -2f, 11f, -8f, 4f)
                    arrows.moveTo(-8f, 10f)
                    arrows.lineTo(-8f, 4f)
                    arrows.lineTo(-2f, 4f)
                    c.drawPath(arrows, paint)
                }
                if (gear && AppUpdate.available(a)) {
                    paint.style = Paint.Style.FILL
                    c.drawCircle(10f, -10f, 2.4f, paint)
                }
                c.restore()
            }
        }
        v.layoutParams = LinearLayout.LayoutParams(a.dp(48), a.dp(48))
        v.tag = "circle"
        v.contentDescription = if (gear) "Настройки" else "Обновить расписание"
        v.setOnClickListener { click.run() }
        return v
    }
}
