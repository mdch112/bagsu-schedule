package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

internal object NavIcon {
    @JvmStatic fun create(a: MainActivity, kind: String, label: String, click: Runnable, count: Int): View {
        val item = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            tag = "circle"
            layoutParams = LinearLayout.LayoutParams(a.dp(48), a.dp(48))
            contentDescription = label + if (count > 0) " $count" else ""
        }
        val glyph = object : View(a) {
            private val p = Paint(3)
            private val path = Path()
            override fun onDraw(c: Canvas) {
                super.onDraw(c)
                c.save()
                c.translate((width - a.dp(24)) / 2f, (height - a.dp(24)) / 2f)
                c.scale(a.dp(24) / 24f, a.dp(24) / 24f)
                p.color = a.accent
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.8f
                p.strokeCap = Paint.Cap.ROUND
                p.strokeJoin = Paint.Join.ROUND
                if (kind == "today" || kind == "week") {
                    c.drawRoundRect(3f, 5f, 21f, 21f, 3f, 3f, p)
                    c.drawLine(3f, 10f, 21f, 10f, p)
                    c.drawLine(7f, 3f, 7f, 7f, p)
                    c.drawLine(17f, 3f, 17f, 7f, p)
                    if (kind == "week") {
                        for (j in 7..17 step 5) c.drawLine(j.toFloat(), 14f, j.toFloat(), 17f, p)
                    } else {
                        p.style = Paint.Style.FILL
                        c.drawCircle(12f, 15f, 2f, p)
                    }
                } else if (kind == "pdf") {
                    c.drawRoundRect(5f, 2f, 19f, 22f, 2f, 2f, p)
                    c.drawLine(8f, 9f, 16f, 9f, p)
                    c.drawLine(8f, 13f, 16f, 13f, p)
                    c.drawLine(8f, 17f, 14f, 17f, p)
                } else {
                    p.style = Paint.Style.FILL
                    path.reset()
                    if (kind == "history") {
                        path.moveTo(13f, 3f)
                        path.cubicTo(8.03f, 3f, 4f, 7.03f, 4f, 12f)
                        path.lineTo(1f, 12f); path.lineTo(4.89f, 15.89f); path.lineTo(5f, 16f)
                        path.lineTo(9f, 12f); path.lineTo(6f, 12f)
                        path.cubicTo(6f, 8.13f, 9.13f, 5f, 13f, 5f)
                        path.cubicTo(16.87f, 5f, 20f, 8.13f, 20f, 12f)
                        path.cubicTo(20f, 15.87f, 16.87f, 19f, 13f, 19f)
                        path.cubicTo(11.07f, 19f, 9.32f, 18.21f, 8.06f, 16.94f)
                        path.lineTo(6.64f, 18.36f)
                        path.cubicTo(8.27f, 20f, 10.51f, 21f, 13f, 21f)
                        path.cubicTo(17.97f, 21f, 22f, 16.97f, 22f, 12f)
                        path.cubicTo(22f, 7.03f, 17.97f, 3f, 13f, 3f)
                        path.close()
                        path.moveTo(12f, 7f); path.lineTo(12f, 13f); path.lineTo(17f, 16f)
                        path.lineTo(18f, 14.5f); path.lineTo(14f, 12f); path.lineTo(14f, 7f); path.close()
                    } else {
                        path.moveTo(17.65f, 6.35f)
                        path.cubicTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
                        path.cubicTo(7.58f, 4f, 4f, 7.58f, 4f, 12f)
                        path.cubicTo(4f, 16.42f, 7.58f, 20f, 12f, 20f)
                        path.cubicTo(15.73f, 20f, 18.84f, 17.45f, 19.73f, 14f)
                        path.lineTo(17.65f, 14f)
                        path.cubicTo(16.83f, 16.33f, 14.61f, 18f, 12f, 18f)
                        path.cubicTo(8.69f, 18f, 6f, 15.31f, 6f, 12f)
                        path.cubicTo(6f, 8.69f, 8.69f, 6f, 12f, 6f)
                        path.cubicTo(13.66f, 6f, 15.14f, 6.69f, 16.22f, 7.78f)
                        path.lineTo(13f, 11f); path.lineTo(20f, 11f); path.lineTo(20f, 4f); path.close()
                    }
                    c.drawPath(path, p)
                }
                if (count > 0) {
                    p.style = Paint.Style.FILL
                    p.color = a.accent
                    c.drawCircle(21f, 3f, 6f, p)
                    p.color = a.contrast(a.accent)
                    p.textSize = 8f
                    p.textAlign = Paint.Align.CENTER
                    c.drawText(if (count > 9) "9+" else count.toString(), 21f, 6f, p)
                }
                c.restore()
            }
        }
        item.addView(glyph, LinearLayout.LayoutParams(a.dp(40), a.dp(32)))
        if (kind != "history") {
            val caption = a.txt(label, 11, a.muted)
            caption.gravity = Gravity.CENTER
            caption.setSingleLine(true)
            item.addView(caption, LinearLayout.LayoutParams(-1, -2))
        }
        item.setOnClickListener { click.run() }
        return item
    }
}
