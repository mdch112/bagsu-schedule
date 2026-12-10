package ru.bagsurb.schedule

import android.graphics.drawable.GradientDrawable

internal object LessonHighlight {
    @JvmStatic fun bagsu(a: MainActivity): Boolean {
        val p = a.getPreferences(0)
        return a.getPaletteMode(p) == MainActivity.PALETTE_PRESET && p.getInt("paletteChoice", 0) == MainActivity.BAGSU_INDEX
    }

    @JvmStatic fun practiceAccent(a: MainActivity): Int {
        val custom = a.getPreferences(0).getInt("practiceColorCustom", 0)
        if (custom != 0) return custom
        val dark = a.contrast(a.card) == -1
        return if (bagsu(a)) {
            if (dark) 0xffffc247.toInt() else 0xff9a6200.toInt()
        } else a.accent
    }

    @JvmStatic fun creditAccent(a: MainActivity): Int {
        val custom = a.getPreferences(0).getInt("creditColorCustom", 0)
        if (custom != 0) return custom
        val dark = a.contrast(a.card) == -1
        if (bagsu(a)) return if (dark) 0xff6ee79c.toInt() else 0xff167942.toInt()
        val practice = practiceAccent(a)
        if (a.hueDistance(a.secondaryAccent, practice) >= 42f && a.colorSaturation(a.secondaryAccent) >= .14f) return a.secondaryAccent
        return a.adaptAccent(a.shiftHue(practice, 138f), dark)
    }

    @JvmStatic fun shape(a: MainActivity, color: Int, bagsuWarm: Boolean): GradientDrawable {
        val p = a.getPreferences(0)
        val style = p.getInt("highlightStyle", MainActivity.HL_BORDER_FILL).coerceIn(MainActivity.HL_BORDER_FILL, MainActivity.HL_FILL)
        val strength = p.getInt("highlightStrength", 55).coerceIn(0, 100)
        val dark = a.contrast(a.card) == -1
        val fillAmount = (if (dark) .08f else .05f) + (strength / 100f) * (if (dark) .28f else .18f)
        val strokeDp = if (strength < 25) 1 else if (strength > 78) 3 else 2
        val drawable = GradientDrawable()
        drawable.cornerRadius = a.dp(p.getInt("radius", 22)).toFloat()
        if (style == MainActivity.HL_BORDER) {
            drawable.setColor(a.card)
        } else if (bagsuWarm) {
            val warmFill = if (dark) 0xff39290f.toInt() else 0xfffff2d5.toInt()
            drawable.setColor(a.tone(a.card, warmFill, minOf(1f, .45f + strength / 160f)))
        } else {
            val amount = if (style == MainActivity.HL_FILL) minOf(.42f, fillAmount * 1.35f) else fillAmount
            drawable.setColor(a.tone(a.card, color, amount))
        }
        if (style != MainActivity.HL_FILL) {
            val stroke = if (bagsuWarm) {
                if (dark) 0xffffc247.toInt() else 0xffc18416.toInt()
            } else color
            drawable.setStroke(a.dp(strokeDp), stroke)
        }
        return drawable
    }
}
