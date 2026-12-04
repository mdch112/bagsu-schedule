package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView

internal object ThemeSettings {
    @JvmStatic fun add(a: MainActivity, panel: LinearLayout, scroll: ScrollView, p: SharedPreferences, dark: Boolean) {
        val themeMode = a.getThemeMode(p)
        val paletteMode = a.getPaletteMode(p)
        val dynamicIdx = p.getInt("dynamicIndex", 0)
        val chosenPreset = p.getInt("paletteChoice", 0).coerceIn(0, a.paletteNames.size - 1)
        a.add(panel, a.txt("Тема", 18, -1))
        val themes = LinearLayout(a)
        val themeLabels = arrayOf("Система", "Белая", "Чёрная")
        for (i in themeLabels.indices) {
            val sel = themeMode == i
            val v = a.txt(themeLabels[i], 14, if (sel) a.contrast(a.accent) else a.ink)
            v.setTextColor(if (sel) a.contrast(a.accent) else a.ink)
            v.isSelected = sel
            v.gravity = Gravity.CENTER
            v.setSingleLine(true)
            v.setPadding(a.dp(6), a.dp(12), a.dp(6), a.dp(12))
            v.background = a.shape(if (sel) a.accent else a.card, 16)
            val lp = LinearLayout.LayoutParams(0, -2, 1f)
            lp.setMargins(a.dp(3), 0, a.dp(3), 0)
            themes.addView(v, lp)
            v.contentDescription = themeLabels[i] + if (sel) ", выбрана" else ""
            v.setOnClickListener {
                a.savedAppearanceScrollY = scroll.scrollY
                a.selectThemeMode(i)
                a.appearance()
            }
        }
        a.add(panel, themes)
        a.add(panel, a.txt("Из системы и обоев", 18, -1))
        a.add(panel, a.txt("Подбирается автоматически под ваши обои и палитру Android.", 13, a.muted))
        val dyn = a.dynamicPalettes(dark)
        val dynStrip = HorizontalScrollView(a)
        dynStrip.isHorizontalScrollBarEnabled = false
        val dynChoices = LinearLayout(a)
        dynStrip.addView(dynChoices)
        for (i in dyn.indices) {
            val opt = dyn[i]
            val sel = paletteMode == MainActivity.PALETTE_DYNAMIC && dynamicIdx == i
            val item = a.paletteItem(opt.shortName, opt.primary, opt.secondary, a.circleInnerTint(dark, opt.primary), sel,
                opt.name + if (sel) ", выбран" else "") {
                a.savedAppearanceScrollY = scroll.scrollY
                a.selectDynamicPalette(i)
                a.appearance()
            }
            dynChoices.addView(item)
            if (sel) dynStrip.post { dynStrip.smoothScrollTo(item.left - dynStrip.width / 2 + item.width / 2, 0) }
        }
        a.add(panel, dynStrip)
        a.add(panel, a.txt("Готовые темы", 18, -1))
        a.add(panel, a.checkAction("Фирменная тема БАГСУ", paletteMode == MainActivity.PALETTE_PRESET && chosenPreset == MainActivity.BAGSU_INDEX) {
            a.savedAppearanceScrollY = scroll.scrollY
            a.selectPresetPalette(MainActivity.BAGSU_INDEX)
            a.appearance()
        })
        a.add(panel, a.txt("Цвет меняется и для белой, и для чёрной темы.", 13, a.muted))
        val strip = HorizontalScrollView(a)
        strip.isHorizontalScrollBarEnabled = false
        val choices = LinearLayout(a)
        strip.addView(choices)
        for (i in a.paletteNames.indices) {
            val pair = (if (dark) a.PALETTE_DARK else a.PALETTE_LIGHT)[i]
            val sel = paletteMode == MainActivity.PALETTE_PRESET && chosenPreset == i
            val item = a.paletteItem(a.paletteShortNames[i], pair[0], pair[1], a.circleInnerTint(dark, pair[0]), sel,
                a.paletteNames[i] + if (sel) ", выбран" else "") {
                a.savedAppearanceScrollY = scroll.scrollY
                a.selectPresetPalette(i)
                a.appearance()
            }
            choices.addView(item)
            if (sel) strip.post { strip.smoothScrollTo(item.left - strip.width / 2 + item.width / 2, 0) }
        }
        a.add(panel, strip)
        a.add(panel, a.txt("Свои цвета", 18, -1))
        a.add(panel, a.txt("Нажмите на элемент, чтобы выбрать точный цвет вручную.", 13, a.muted))
        fun customRow(keys: Array<String>, labels: Array<String>, values: IntArray, backgroundRow: Boolean) {
            val row = LinearLayout(a)
            for (i in keys.indices) {
                val key = keys[i]
                val label = labels[i]
                val value = values[i]
                val chip = a.colorChip(label, value) {
                    a.savedAppearanceScrollY = scroll.scrollY
                    a.enterCustomPaletteMode()
                    a.openColorPicker(label, value, { color ->
                        val ed = p.edit().putInt(key, color)
                        if (backgroundRow && key == "background" && a.getBgStyle(p) != MainActivity.BG_GRADIENT) ed.putInt("background2", color)
                        ed.apply()
                    }, {
                        Widget.refresh(a)
                        a.appearance()
                    }, null)
                }
                val lp = LinearLayout.LayoutParams(0, -2, 1f)
                lp.setMargins(a.dp(3), 0, a.dp(3), 0)
                row.addView(chip, lp)
            }
            a.add(panel, row)
        }
        customRow(arrayOf("background", "surface"), arrayOf("Фон", "Карточка"), intArrayOf(a.bg, a.card), true)
        customRow(arrayOf("accent", "secondaryAccent"), arrayOf("Акцент", "Аудитории"), intArrayOf(a.accent, a.secondaryAccent), false)
    }
}
