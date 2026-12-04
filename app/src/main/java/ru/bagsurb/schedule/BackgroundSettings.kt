package ru.bagsurb.schedule

import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView

internal object BackgroundSettings {
    @JvmStatic fun addStyleChoices(a: MainActivity, panel: LinearLayout, scroll: ScrollView, bgStyle: Int) {
        a.add(panel, a.txt("Стиль фона", 18, -1))
        val row = LinearLayout(a)
        val labels = arrayOf("В тон", "Градиент", "Мягкий", "Чистый")
        for (i in labels.indices) {
            val sel = bgStyle == i
            val v = a.txt(labels[i], 13, if (sel) a.contrast(a.accent) else a.ink)
            v.setTextColor(if (sel) a.contrast(a.accent) else a.ink)
            v.isSelected = sel
            v.gravity = Gravity.CENTER
            v.setSingleLine(true)
            v.setPadding(a.dp(4), a.dp(11), a.dp(4), a.dp(11))
            v.background = a.shape(if (sel) a.accent else a.card, 14)
            val lp = LinearLayout.LayoutParams(0, -2, 1f)
            lp.setMargins(a.dp(3), 0, a.dp(3), 0)
            row.addView(v, lp)
            v.contentDescription = "Фон: " + labels[i] + if (sel) ", выбран" else ""
            v.setOnClickListener {
                a.savedAppearanceScrollY = scroll.scrollY
                if (i == MainActivity.BG_GRADIENT) {
                    a.animateGradientGear = if (bgStyle != MainActivity.BG_GRADIENT) 1 else 2
                }
                a.selectBgStyle(i)
                a.appearance()
            }
        }
        a.add(panel, row)
    }
}
