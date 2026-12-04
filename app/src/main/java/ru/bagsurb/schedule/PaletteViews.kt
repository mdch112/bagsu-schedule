package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

internal object PaletteViews {
    @JvmStatic fun circle(a: MainActivity, primary: Int, secondary: Int, innerTint: Int, selected: Boolean): View =
        object : View(a) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: Canvas) {
                val cx = width / 2f
                val cy = height / 2f
                val r = a.dp(18).toFloat()
                paint.style = Paint.Style.FILL
                paint.color = primary
                canvas.drawCircle(cx, cy, r, paint)
                paint.color = secondary
                canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 0f, 90f, true, paint)
                paint.color = innerTint
                canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 90f, 90f, true, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = a.dp(1).toFloat()
                paint.color = if (a.contrast(a.bg) == -1) 0x33ffffff else 0x22000000
                canvas.drawCircle(cx, cy, r, paint)
                if (selected) {
                    paint.strokeWidth = a.dp(2).toFloat()
                    paint.color = primary
                    canvas.drawCircle(cx, cy, r + a.dp(4), paint)
                }
            }
        }

    @JvmStatic fun item(a: MainActivity, shortLabel: String, primary: Int, secondary: Int, innerTint: Int, selected: Boolean, contentDesc: String, click: Runnable): View {
        val col = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(a.dp(4), a.dp(2), a.dp(4), a.dp(2))
        }
        val sample = circle(a, primary, secondary, innerTint, selected)
        sample.tag = "circle"
        sample.contentDescription = contentDesc
        sample.isSelected = selected
        sample.isFocusable = true
        sample.setOnClickListener { click.run() }
        col.addView(sample, LinearLayout.LayoutParams(a.dp(54), a.dp(54)))
        val cap = a.txt(shortLabel, 11, if (selected) a.accent else a.muted)
        cap.gravity = Gravity.CENTER
        cap.setSingleLine(true)
        cap.ellipsize = TextUtils.TruncateAt.END
        if (selected) cap.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        col.addView(cap, LinearLayout.LayoutParams(a.dp(62), -2))
        return col
    }

    @JvmStatic fun colorChip(a: MainActivity, label: String, colorValue: Int, click: Runnable): View {
        val chip = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(a.dp(10), a.dp(11), a.dp(10), a.dp(11))
            background = a.shape(a.card, 16)
            tag = a.dp(16)
        }
        val dot = object : View(a) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(c: Canvas) {
                val cx = width / 2f
                val cy = height / 2f
                val r = minOf(cx, cy) - a.dp(1)
                paint.style = Paint.Style.FILL
                paint.color = colorValue
                c.drawCircle(cx, cy, r, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = a.dp(1).toFloat()
                paint.color = if (a.contrast(a.card) == -1) 0x55ffffff else 0x33000000
                c.drawCircle(cx, cy, r, paint)
            }
        }
        val params = LinearLayout.LayoutParams(a.dp(16), a.dp(16))
        params.rightMargin = a.dp(6)
        chip.addView(dot, params)
        val t = a.txt(label, 13, -1)
        t.setSingleLine(true)
        chip.addView(t, LinearLayout.LayoutParams(-2, -2))
        chip.setOnClickListener { click.run() }
        return chip
    }
}
