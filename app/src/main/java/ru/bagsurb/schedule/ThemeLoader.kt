package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import kotlin.math.abs

internal object ThemeLoader {
    @JvmStatic fun persistResolvedColors(a: MainActivity, p: SharedPreferences) {
        if (p.getInt("background", 0) != a.bg || p.getInt("background2", 0) != a.bg2 ||
            p.getInt("surface", 0) != a.card || p.getInt("accent", 0) != a.accent ||
            p.getInt("secondaryAccent", 0) != a.secondaryAccent || p.getInt("ink", 0) != a.ink ||
            p.getInt("muted", 0) != a.muted) {
            p.edit().putInt("background", a.bg).putInt("background2", a.bg2)
                .putInt("surface", a.card).putInt("accent", a.accent)
                .putInt("secondaryAccent", a.secondaryAccent).putInt("ink", a.ink)
                .putInt("muted", a.muted).apply()
        }
    }

    @JvmStatic fun applyBrightnessToColor(a: MainActivity, color: Int, brightness: Int): Int {
        val b = (brightness - 50) / 50f
        if (abs(b) < .01f) return color
        return if (b < 0) a.tone(color, Color.BLACK, -b * .72f) else a.tone(color, Color.WHITE, b * .72f)
    }

    @JvmStatic fun load(a: MainActivity) {
        val p = a.getPreferences(0)
        val dark = a.isDarkTheme(p)
        val bgStyle = a.getBgStyle(p)
        val paletteMode = a.getPaletteMode(p)
        if (paletteMode == MainActivity.PALETTE_CUSTOM) {
            // Keep source colors separate from resolved widget/display colors.
            if (!p.contains("customBase_background")) {
                val editor = p.edit()
                for (key in arrayOf("background", "background2", "surface", "accent", "secondaryAccent")) {
                    if (p.contains(key)) editor.putInt("customBase_$key", p.getInt(key, 0))
                }
                editor.apply()
            }
            a.bg = p.getInt("customBase_background", if (dark) 0xff15171e.toInt() else 0xfff5f5f5.toInt())
            a.bg2 = p.getInt("customBase_background2", a.bg)
            a.card = p.getInt("customBase_surface", if (dark) 0xff252833.toInt() else -1)
            a.accent = p.getInt("customBase_accent", if (dark) 0xffb9c5ff.toInt() else 0xff5036aa.toInt())
            a.secondaryAccent = p.getInt("customBase_secondaryAccent", a.accent)
        } else {
            val colors = if (paletteMode == MainActivity.PALETTE_DYNAMIC) {
                val dyn = a.dynamicPalettes(dark)
                val opt = dyn[p.getInt("dynamicIndex", 0).coerceIn(0, dyn.size - 1)]
                a.computeSchemeColors(opt.primary, opt.secondary, opt.surface, false, dark, bgStyle)
            } else {
                val idx = p.getInt("paletteChoice", 0).coerceIn(0, a.paletteNames.size - 1)
                val pair = (if (dark) a.PALETTE_DARK else a.PALETTE_LIGHT)[idx]
                a.computeSchemeColors(pair[0], pair[1], 0, idx == MainActivity.BAGSU_INDEX, dark, bgStyle)
            }
            a.bg = colors[0]
            a.bg2 = colors[1]
            a.card = colors[2]
            a.accent = colors[3]
            a.secondaryAccent = colors[4]
        }
        p.edit().putInt("source_background", a.bg).putInt("source_background2", a.bg2)
            .putInt("source_surface", a.card).putInt("source_accent", a.accent)
            .putInt("source_secondaryAccent", a.secondaryAccent).apply()
        val colors = scheduleBackgroundColors(a)
        a.bgGradientColors = colors
        a.bg = colors.first()
        a.bg2 = colors.last()
        val cardDark = a.contrast(a.card) == -1
        a.ink = a.tone(if (cardDark) 0xfffafafa.toInt() else 0xff151515.toInt(), a.accent, .08f)
        a.ink = UiPreferences.readable(a.ink, a.card, 4.5)
        a.muted = UiPreferences.readable(if (cardDark) 0xffc7c9d4.toInt() else 0xff555555.toInt(), a.card, 4.5)
        a.persistResolvedColors(p)
        applySystemBars(a)
        a.window.decorView.background = a.backdrop()
        a.backdropView?.background = a.backdrop()
    }

    fun applySystemBars(a: MainActivity) {
        val dark = a.isDarkTheme(a.getPreferences(0))
        val w = a.window
        w.statusBarColor = Color.TRANSPARENT
        w.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            w.isNavigationBarContrastEnforced = false
            w.isStatusBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= 28) w.navigationBarDividerColor = Color.TRANSPARENT
        val settingsLight = a.editing && !dark
        val lightTop = settingsLight || (!a.editing && a.contrast(a.bg) != -1)
        val lightBottom = settingsLight || (!a.editing && a.contrast(a.bg2) != -1)
        if (Build.VERSION.SDK_INT >= 30) {
            val controller = w.insetsController
            if (controller != null) {
                val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                val value = (if (lightTop) WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS else 0) or
                    (if (lightBottom) WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS else 0)
                controller.setSystemBarsAppearance(value, mask)
            }
        } else {
            var flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            if (lightTop) flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (lightBottom) flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            w.decorView.systemUiVisibility = flags
        }
    }
}
