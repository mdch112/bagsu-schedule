package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.content.res.Configuration
import org.json.JSONArray

internal object ThemePreferences {
    @JvmStatic fun themeMode(p: SharedPreferences): Int {
        val mode = p.getInt("themeMode", -1)
        if (mode == -1) {
            if (p.contains("themeDark")) return if (p.getBoolean("themeDark", false)) MainActivity.THEME_DARK else MainActivity.THEME_LIGHT
            return MainActivity.THEME_SYSTEM
        }
        return mode.coerceIn(MainActivity.THEME_SYSTEM, MainActivity.THEME_DARK)
    }

    @JvmStatic fun isDarkTheme(a: android.content.Context, p: SharedPreferences): Boolean {
        return when (themeMode(p)) {
            MainActivity.THEME_LIGHT -> false
            MainActivity.THEME_DARK -> true
            else -> a.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        }
    }

    fun referencePalette(context: android.content.Context, p: SharedPreferences) =
        if (p.getBoolean("juiceReferenceColors", true)) BagsuDesign.referencePalette(isDarkTheme(context, p)) else null

    @JvmStatic fun bgStyle(p: SharedPreferences): Int =
        p.getInt("bgStyle", MainActivity.BG_TONAL).coerceIn(MainActivity.BG_TONAL, MainActivity.BG_PURE)

    @JvmStatic fun paletteMode(p: SharedPreferences): Int {
        val mode = p.getInt("paletteMode", -1)
        if (mode == -1) return if (p.contains("paletteChoice")) MainActivity.PALETTE_PRESET else MainActivity.PALETTE_DYNAMIC
        return mode.coerceIn(MainActivity.PALETTE_DYNAMIC, MainActivity.PALETTE_CUSTOM)
    }

    @JvmStatic fun loadGradientStops(p: SharedPreferences): IntArray? {
        val raw = p.getString("gradientStops", "")!!
        if (raw.isEmpty()) return null
        return try {
            val a = JSONArray(raw)
            if (a.length() < 2) null else IntArray(a.length()) { a.getInt(it) }
        } catch (_: Exception) { null }
    }

    @JvmStatic fun saveGradientStops(p: SharedPreferences, stops: IntArray?) {
        if (stops == null || stops.size < 2) {
            p.edit().remove("gradientStops").apply()
            return
        }
        val a = JSONArray()
        for (c in stops) a.put(c)
        p.edit().putString("gradientStops", a.toString()).apply()
    }
}
