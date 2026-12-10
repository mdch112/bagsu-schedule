package ru.bagsurb.schedule

import android.content.res.Configuration

internal object ThemeActions {
    @JvmStatic fun selectThemeMode(a: MainActivity, mode: Int) {
        val p = a.getPreferences(0)
        val nextDark = mode == MainActivity.THEME_DARK || (mode == MainActivity.THEME_SYSTEM &&
            a.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        p.edit().putInt("themeMode", mode).putBoolean("themeDark", nextDark)
            .putInt("style", 0).putBoolean("glass", false).apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectBgStyle(a: MainActivity, bgStyle: Int) {
        val p = a.getPreferences(0)
        val ed = p.edit().putInt("bgStyle", bgStyle).putInt("style", 0).putBoolean("glass", false)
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
