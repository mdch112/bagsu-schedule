package ru.bagsurb.schedule

import android.content.res.Configuration

internal object ThemeActions {
    @JvmStatic fun selectThemeMode(a: MainActivity, mode: Int) {
        val p = a.getPreferences(0)
        val nextDark = mode == MainActivity.THEME_DARK || (mode == MainActivity.THEME_SYSTEM &&
            a.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        val ed = p.edit().putInt("themeMode", mode).putBoolean("themeDark", nextDark)
            .putInt("style", 0).putBoolean("glass", false)
        // Keep the user's original colors so that switching themes is reversible.
        // ThemeLoader adapts the displayed colors without overwriting the sources.
        ed.apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectBgStyle(a: MainActivity, bgStyle: Int) {
        val p = a.getPreferences(0)
        val previousStyle = a.getBgStyle(p)
        if (bgStyle == previousStyle) return
        val ed = p.edit().putInt("bgStyle", bgStyle).putInt("style", 0).putBoolean("glass", false)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM) {
            val primary = p.getInt("customBase_accent", a.accent)
            val secondary = p.getInt("customBase_secondaryAccent", a.secondaryAccent)
            val colors = a.computeSchemeColors(primary, secondary, 0, false, a.isDarkTheme(p), bgStyle)
            // Keep each style's original colors, independent of brightness and contrast.
            ed.putInt("styleBackground_$previousStyle", p.getInt("customBase_background", colors[0]))
                .putInt("styleBackground2_$previousStyle", p.getInt("customBase_background2", colors[1]))
                .putInt("customBase_background", p.getInt("styleBackground_$bgStyle", colors[0]))
                .putInt("customBase_background2", p.getInt("styleBackground2_$bgStyle", colors[1]))
        }
        ed.apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectDynamicPalette(a: MainActivity, index: Int) {
        val p = a.getPreferences(0)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_DYNAMIC && p.getInt("dynamicIndex", 0) == index) return
        p.edit().putInt("style", 0).putBoolean("glass", false)
            .putInt("paletteMode", MainActivity.PALETTE_DYNAMIC).putInt("dynamicIndex", index)
            .remove("gradientStops").apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun selectPresetPalette(a: MainActivity, index: Int) {
        val p = a.getPreferences(0)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_PRESET && p.getInt("paletteChoice", 0) == index) return
        p.edit().putInt("style", 0).putBoolean("glass", false)
            .putInt("paletteMode", MainActivity.PALETTE_PRESET).putInt("paletteChoice", index)
            .remove("gradientStops").apply()
        a.loadTheme()
        Widget.refresh(a)
    }

    @JvmStatic fun enterCustomPaletteMode(a: MainActivity) {
        val p = a.getPreferences(0)
        if (a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM) return
        a.loadTheme()
        val editor = p.edit()
        for (style in MainActivity.BG_TONAL..MainActivity.BG_PURE) {
            editor.remove("styleBackground_$style").remove("styleBackground2_$style")
        }
        editor.putInt("customBase_background", p.getInt("source_background", a.bg))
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
