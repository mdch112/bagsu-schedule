package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView

internal object LessonSettings {
    @JvmStatic fun add(a: MainActivity, panel: LinearLayout, scroll: ScrollView, p: SharedPreferences) {
        a.add(panel, a.txt("Выделение пар", 18, -1))
        a.add(panel, a.txt("Раздельные цвета и настройки для практик и зачётов.", 13, a.muted))
        val hlPractice = p.getBoolean("highlightPractice", true)
        val hlCredit = p.getBoolean("highlightCredit", true)
        val toggles = LinearLayout(a)
        val practiceToggle = a.checkAction("Практика", hlPractice) {
            a.savedAppearanceScrollY = scroll.scrollY
            p.edit().putBoolean("highlightPractice", !hlPractice).apply()
            a.appearance()
        }
        val creditToggle = a.checkAction("Зачёты", hlCredit) {
            a.savedAppearanceScrollY = scroll.scrollY
            p.edit().putBoolean("highlightCredit", !hlCredit).apply()
            a.appearance()
        }
        fun params(margin: Int): LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply {
            setMargins(a.dp(margin), 0, a.dp(margin), 0)
        }
        toggles.addView(practiceToggle, params(3))
        toggles.addView(creditToggle, params(3))
        a.add(panel, toggles)

        if (hlPractice || hlCredit) {
            val styleRow = LinearLayout(a)
            val curStyle = p.getInt("highlightStyle", MainActivity.HL_BORDER_FILL).coerceIn(MainActivity.HL_BORDER_FILL, MainActivity.HL_FILL)
            val labels = arrayOf("Рамка + фон", "Рамка", "Заливка")
            for (i in labels.indices) {
                val selected = curStyle == i
                val btn = a.txt(labels[i], 13, if (selected) a.contrast(a.accent) else a.ink)
                btn.setTextColor(if (selected) a.contrast(a.accent) else a.ink)
                btn.isSelected = selected
                btn.gravity = Gravity.CENTER
                btn.setSingleLine(true)
                btn.setPadding(a.dp(4), a.dp(11), a.dp(4), a.dp(11))
                btn.background = a.shape(if (selected) a.accent else a.card, 14)
                styleRow.addView(btn, params(3))
                btn.setOnClickListener {
                    a.savedAppearanceScrollY = scroll.scrollY
                    p.edit().putInt("highlightStyle", i).apply()
                    a.appearance()
                }
            }
            a.add(panel, styleRow)
            a.add(panel, a.sliderRow("Интенсивность выделения", p.getInt("highlightStrength", 55),
                { p.edit().putInt("highlightStrength", it).apply() }, null))

            val colorRow = LinearLayout(a)
            val practiceColor = a.resolvedPracticeAccent()
            val creditColor = a.resolvedCreditAccent()
            val practiceChip = a.colorChip("Цвет практики", practiceColor) {
                a.savedAppearanceScrollY = scroll.scrollY
                val reset: Runnable? = if (p.getInt("practiceColorCustom", 0) != 0) Runnable {
                    p.edit().remove("practiceColorCustom").apply()
                    a.appearance()
                } else null
                a.openColorPicker("Цвет практики", practiceColor,
                    { p.edit().putInt("practiceColorCustom", it).apply() }, { a.appearance() }, reset)
            }
            val creditChip = a.colorChip("Цвет зачёта", creditColor) {
                a.savedAppearanceScrollY = scroll.scrollY
                val reset: Runnable? = if (p.getInt("creditColorCustom", 0) != 0) Runnable {
                    p.edit().remove("creditColorCustom").apply()
                    a.appearance()
                } else null
                a.openColorPicker("Цвет зачёта", creditColor,
                    { p.edit().putInt("creditColorCustom", it).apply() }, { a.appearance() }, reset)
            }
            colorRow.addView(practiceChip, params(3))
            colorRow.addView(creditChip, params(3))
            a.add(panel, colorRow)
            if (p.getInt("practiceColorCustom", 0) != 0 || p.getInt("creditColorCustom", 0) != 0) {
                a.add(panel, a.action("Сбросить цвета выделения") {
                    a.savedAppearanceScrollY = scroll.scrollY
                    p.edit().remove("practiceColorCustom").remove("creditColorCustom").apply()
                    a.appearance()
                })
            }
        }

        a.add(panel, a.txt("Начертание текста", 18, -1))
        val fontOptions = LinearLayout(a)
        val clear = p.getBoolean("fontClear", false)
        for (i in 0 until 2) {
            val choice = i == 1
            val selected = clear == choice
            val label = if (choice) "Чёткое" else "Мягкое"
            val option = a.txt(label, 15, if (selected) a.contrast(a.accent) else a.ink)
            option.setTextColor(if (selected) a.contrast(a.accent) else a.ink)
            option.isSelected = selected
            option.gravity = Gravity.CENTER
            option.setPadding(a.dp(8), a.dp(14), a.dp(8), a.dp(14))
            option.typeface = Typeface.create(if (choice) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
            option.background = a.shape(if (selected) a.accent else a.card, 16)
            fontOptions.addView(option, params(4))
            option.contentDescription = label + if (selected) ", выбрано" else ""
            option.setOnClickListener {
                a.savedAppearanceScrollY = scroll.scrollY
                p.edit().putBoolean("fontClear", choice).apply()
                a.appearance()
            }
        }
        a.add(panel, fontOptions)
    }
}
