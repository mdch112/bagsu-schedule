package ru.bagsurb.schedule

import android.content.res.Configuration
import org.json.JSONArray

internal object ThemeActions {
    @JvmStatic fun selectThemeMode(a: MainActivity, mode: Int) {
        val p = a.getPreferences(0)
        val prevMode = a.getThemeMode(p)
        val nextDark = mode == MainActivity.THEME_DARK || (mode == MainActivity.THEME_SYSTEM &&
            a.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        val ed = p.edit().putInt("themeMode", mode).putBoolean("themeDark", nextDark)
            .putInt("style", 0).putBoolean("glass", false)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM && prevMode != mode) {
            ed.putInt("background", a.adaptBackground(a.bg, nextDark))
                .putInt("background2", a.adaptBackground(a.bg2, nextDark))
                .putInt("surface", a.adaptSurface(a.card, nextDark))
                .putInt("accent", a.adaptAccent(a.accent, nextDark))
                .putInt("secondaryAccent", a.adaptAccent(a.secondaryAccent, nextDark))
                .putInt("customBase_background", a.adaptBackground(p.getInt("customBase_background", a.bg), nextDark))
                .putInt("customBase_background2", a.adaptBackground(p.getInt("customBase_background2", a.bg2), nextDark))
                .putInt("customBase_surface", a.adaptSurface(p.getInt("customBase_surface", a.card), nextDark))
                .putInt("customBase_accent", a.adaptAccent(p.getInt("customBase_accent", a.accent), nextDark))
                .putInt("customBase_secondaryAccent", a.adaptAccent(p.getInt("customBase_secondaryAccent", a.secondaryAccent), nextDark))
        }
        val grad = a.loadGradientStops(p)
        if (grad != null && prevMode != mode) {
            val array = JSONArray()
            for (color in grad) array.put(a.adaptBackground(color, nextDark))
            ed.putString("gradientStops", array.toString())
        }
        ed.apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectBgStyle(a: MainActivity, bgStyle: Int) {
        val p = a.getPreferences(0)
        val ed = p.edit().putInt("bgStyle", bgStyle).putInt("style", 0).putBoolean("glass", false)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM) {
            val colors = a.computeSchemeColors(a.accent, a.secondaryAccent, 0, false, a.isDarkTheme(p), bgStyle)
            ed.putInt("background", colors[0]).putInt("background2", colors[1]).putInt("surface", colors[2])
                .putInt("customBase_background", colors[0]).putInt("customBase_background2", colors[1])
                .putInt("customBase_surface", colors[2])
        }
        ed.apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectDynamicPalette(a: MainActivity, index: Int) {
        a.getPreferences(0).edit().putInt("style", 0).putBoolean("glass", false)
            .putInt("paletteMode", MainActivity.PALETTE_DYNAMIC).putInt("dynamicIndex", index)
            .remove("gradientStops").apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectPresetPalette(a: MainActivity, index: Int) {
        a.getPreferences(0).edit().putInt("style", 0).putBoolean("glass", false)
            .putInt("paletteMode", MainActivity.PALETTE_PRESET).putInt("paletteChoice", index)
            .remove("gradientStops").apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun enterCustomPaletteMode(a: MainActivity) {
        val p = a.getPreferences(0)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM) return
        a.loadTheme()
        p.edit().putInt("customBase_background", p.getInt("source_background", a.bg))
            .putInt("customBase_background2", p.getInt("source_background2", a.bg2))
            .putInt("customBase_surface", p.getInt("source_surface", a.card))
            .putInt("customBase_accent", p.getInt("source_accent", a.accent))
            .putInt("customBase_secondaryAccent", p.getInt("source_secondaryAccent", a.secondaryAccent))
            .putInt("paletteMode", MainActivity.PALETTE_CUSTOM)
            .putInt("background", a.bg).putInt("background2", a.bg2)
            .putInt("surface", a.card).putInt("accent", a.accent)
            .putInt("secondaryAccent", a.secondaryAccent).putInt("ink", a.ink)
            .putInt("muted", a.muted).apply()
    }
}
