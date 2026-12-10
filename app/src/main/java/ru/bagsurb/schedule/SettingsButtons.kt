package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

internal object SettingsButtons {
    @JvmStatic fun action(a: MainActivity, label: String, run: Runnable): TextView =
        a.txt(label, 15, a.accent).apply {
            gravity = Gravity.CENTER
            setPadding(a.dp(12), a.dp(14), a.dp(12), a.dp(14))
            background = a.shape(a.card, 18)
            setOnClickListener { run.run() }
        }

    @JvmStatic fun backPill(a: MainActivity, label: String, run: Runnable?): View {
        val pill = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(a.dp(12), a.dp(10), a.dp(16), a.dp(10))
            background = a.shape(a.card, 20)
            contentDescription = "Назад к " + label
        }
        val chevron = object : View(a) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            private val path = Path()
            override fun onDraw(c: Canvas) {
                val w = width.toFloat()
                val h = height.toFloat()
                paint.color = a.accent
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = a.dp(2).toFloat()
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeJoin = Paint.Join.ROUND
                path.reset()
                path.moveTo(w * .62f, h * .22f)
                path.lineTo(w * .32f, h * .5f)
                path.lineTo(w * .62f, h * .78f)
                c.drawPath(path, paint)
            }
        }
        pill.addView(chevron, LinearLayout.LayoutParams(a.dp(16), a.dp(16)))
        val text = a.txt(label, 14, a.accent)
        text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val params = LinearLayout.LayoutParams(-2, -2)
        params.leftMargin = a.dp(4)
        pill.addView(text, params)
        pill.setOnClickListener { run?.run() }
        return pill
    }

    @JvmStatic fun checkAction(a: MainActivity, label: String, selected: Boolean, run: Runnable?): View {
        val btn = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(a.dp(12), a.dp(12), a.dp(12), a.dp(12))
            background = a.shape(a.card, 16)
            contentDescription = label + if (selected) ", выбрана" else ""
        }
        if (selected) {
            val badge = object : View(a) {
                private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                private val check = Path()
                override fun onDraw(c: Canvas) {
                    val s = minOf(width, height) / 24f
                    c.save()
                    c.translate((width - 24f * s) / 2f, (height - 24f * s) / 2f)
                    c.scale(s, s)
                    paint.style = Paint.Style.FILL
                    paint.color = a.accent
                    c.drawCircle(12f, 12f, 10.5f, paint)
                    paint.style = Paint.Style.STROKE
                    paint.color = a.contrast(a.accent)
                    paint.strokeWidth = 2.3f
                    paint.strokeCap = Paint.Cap.ROUND
                    paint.strokeJoin = Paint.Join.ROUND
                    check.reset()
                    check.moveTo(7.4f, 12.4f)
                    check.lineTo(10.5f, 15.5f)
                    check.lineTo(16.8f, 9.1f)
                    c.drawPath(check, paint)
                    c.restore()
                }
            }
            val params = LinearLayout.LayoutParams(a.dp(18), a.dp(18))
            params.rightMargin = a.dp(7)
            btn.addView(badge, params)
        }
        val text = a.txt(label, 14, if (selected) a.accent else a.muted)
        text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        text.setSingleLine(true)
        btn.addView(text, LinearLayout.LayoutParams(-2, -2))
        btn.setOnClickListener { run?.run() }
        return btn
    }
}
