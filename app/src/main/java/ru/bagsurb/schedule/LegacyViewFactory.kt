package ru.bagsurb.schedule

import android.graphics.Typeface
import android.widget.TextView

internal object LegacyViewFactory {
    @JvmStatic
    fun applyPressFeedback(a: MainActivity, view: android.view.View) {
        if (view.isClickable && view.foreground == null) {
            val tag = view.tag
            val mask = android.graphics.drawable.GradientDrawable()
            mask.setColor(0xffffffff.toInt())
            when {
                tag == "circle" -> mask.shape = android.graphics.drawable.GradientDrawable.OVAL
                tag is Int -> mask.cornerRadius = tag.toFloat()
                view.background is android.graphics.drawable.GradientDrawable ->
                    mask.cornerRadius = (view.background as android.graphics.drawable.GradientDrawable).cornerRadius
                else -> mask.cornerRadius = a.dp(16).toFloat()
            }
            val rippleColor = if (tag != "circle" && view.isSelected) {
                if (a.contrast(a.accent) == -1) 0x22ffffff else 0x14000000
            } else {
                (a.accent and 0x00ffffff) or if (a.contrast(a.bg) == -1) 0x24000000 else 0x16000000
            }
            view.foreground = android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(rippleColor), null, mask)
        }
        if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) applyPressFeedback(a, view.getChildAt(i))
        }
    }

    @JvmStatic
    fun chevronButton(a: MainActivity, right: Boolean, desc: String, click: Runnable): android.view.View {
        val view = object : android.view.View(a) {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            private val path = android.graphics.Path()
            override fun onDraw(canvas: android.graphics.Canvas) {
                val cx = width / 2f
                val cy = height / 2f
                val dx = a.dp(3) * if (right) 1 else -1
                val dy = a.dp(5)
                paint.color = a.accent
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = a.dp(2).toFloat()
                paint.strokeCap = android.graphics.Paint.Cap.ROUND
                paint.strokeJoin = android.graphics.Paint.Join.ROUND
                path.reset()
                path.moveTo(cx - dx, cy - dy)
                path.lineTo(cx + dx, cy)
                path.lineTo(cx - dx, cy + dy)
                canvas.drawPath(path, paint)
            }
        }
        view.tag = "circle"
        view.contentDescription = desc
        view.setOnClickListener { click.run() }
        return view
    }

    @JvmStatic
    fun text(activity: MainActivity, value: String, size: Int, color: Int): TextView {
        val preferences = activity.getPreferences(0)
        return TextView(activity).apply {
            text = value
            textSize = size * preferences.getInt("font", 100) / 100f
            setTextColor(when (color) {
                -1 -> activity.ink
                0xffaeb4c3.toInt(), 0xffc7c9d4.toInt() -> activity.muted
                else -> color
            })
            if (size >= 18) {
                typeface = Typeface.create(
                    if (preferences.getBoolean("fontClear", false)) "sans-serif-medium" else "sans-serif",
                    Typeface.NORMAL
                )
            }
        }
    }
}
