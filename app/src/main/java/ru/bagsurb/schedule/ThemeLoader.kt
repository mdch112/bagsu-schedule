package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.core.graphics.ColorUtils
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

    @JvmStatic fun applyBrightnessToColor(a: MainActivity, color: Int, brightness: Int): Int =
        backgroundTone(color, brightness, a.isDarkTheme(a.getPreferences(0)))

    // Shift lightness within the selected theme. Blending with white in linear RGB
    // turned even a modest positive adjustment into an almost grey background.
    private fun backgroundTone(color: Int, brightness: Int, dark: Boolean): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        val amount = (brightness.coerceIn(0, 100) - 50) / 50f
        val base = if (dark) hsl[2].coerceAtMost(.14f) else hsl[2].coerceAtLeast(.86f)
        val limit = if (amount < 0) {
            if (dark) 0f else .80f
        } else {
            if (dark) .19f else 1f
        }
        hsl[2] = base + (limit - base) * abs(amount) * .78f
        return ColorUtils.HSLToColor(hsl)
    }

    private fun surfaceTone(color: Int, dark: Boolean): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        hsl[2] = if (dark) hsl[2].coerceAtMost(.23f) else hsl[2].coerceAtLeast(.80f)
        return ColorUtils.HSLToColor(hsl)
    }

    class ResolvedColors(
        val stops: IntArray, val surface: Int, val accent: Int, val secondary: Int,
        val ink: Int, val muted: Int
    )

    fun sourceStops(a: MainActivity, p: SharedPreferences): IntArray {
        if (a.getBgStyle(p) == MainActivity.BG_GRADIENT) {
            a.loadGradientStops(p)?.let { return it }
        }
        return intArrayOf(p.getInt("source_background", a.bg), p.getInt("source_background2", a.bg2))
    }

    // Always transform the original colors once, both during a gesture and after saving.
    fun resolve(a: MainActivity, p: SharedPreferences, draft: Pair<String, Int>? = null): ResolvedColors {
        fun value(key: String, fallback: Int) =
            if (draft?.first == key) draft.second else p.getInt(key, fallback)
        val dark = a.isDarkTheme(p)
        val bgStyle = a.getBgStyle(p)
        val stops = sourceStops(a, p)
        if (draft != null) {
            when {
                draft.first == "background" && bgStyle == MainActivity.BG_GRADIENT -> stops[0] = draft.second
                draft.first == "background" -> stops.fill(draft.second)
                draft.first.startsWith("gradientStop:") -> draft.first.substringAfter(':').toIntOrNull()?.let {
                    if (it in stops.indices) stops[it] = draft.second
                }
            }
        }
        fun source(key: String, fallback: Int) =
            if (draft?.first == key) draft.second else p.getInt("source_$key", fallback)
        var card = source("surface", a.card)
        var accent = source("accent", a.accent)
        var secondary = source("secondaryAccent", a.secondaryAccent)
        val brightness = value("bgBrightness", 50).coerceIn(0, 100)
        if (bgStyle == MainActivity.BG_PURE && draft?.first != "background") {
            stops.fill(if (dark) Color.BLACK else Color.WHITE)
        } else {
            for (i in stops.indices) stops[i] = backgroundTone(stops[i], brightness, dark)
        }
        card = surfaceTone(card, dark)
        val contrast = value("themeContrast", 50).coerceIn(0, 100)
        val ct = (contrast - 50) / 50f
        if (ct > .01f) {
            if (bgStyle != MainActivity.BG_PURE || draft?.first == "background") {
                val pushBg = if (dark) Color.BLACK else Color.WHITE
                for (i in stops.indices) stops[i] = ColorUtils.blendARGB(stops[i], pushBg, ct * .55f)
            }
            card = ColorUtils.blendARGB(card, if (dark) Color.WHITE else accent, ct * if (dark) .08f else .06f)
            accent = a.adaptAccent(accent, dark)
        } else if (ct < -.01f) {
            val soft = -ct
            card = a.tone(card, stops[0], soft * .34f)
            accent = a.tone(accent, card, soft * .18f)
            secondary = a.tone(secondary, card, soft * .18f)
        }
        val ink = UiPreferences.readable(if (dark) 0xfff6f5fc.toInt() else 0xff171721.toInt(), card, 4.5)
        val muted = UiPreferences.readable(if (dark) 0xffc7c9d4.toInt() else 0xff555563.toInt(), card, 4.5)
        accent = UiPreferences.readable(accent, card, 4.5)
        secondary = UiPreferences.readable(secondary, card, 4.5)
        return ResolvedColors(stops, card, accent, secondary, ink, muted)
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
        val colors = resolve(a, p)
        a.bgGradientColors = colors.stops
        a.bg = colors.stops.first()
        a.bg2 = colors.stops.last()
        a.card = colors.surface
        a.accent = colors.accent
        a.secondaryAccent = colors.secondary
        a.ink = colors.ink
        a.muted = colors.muted
        a.persistResolvedColors(p)
        val w = a.window
        w.statusBarColor = Color.TRANSPARENT
        w.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            w.isNavigationBarContrastEnforced = false
            w.isStatusBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= 28) w.navigationBarDividerColor = Color.TRANSPARENT
        val useReference = p.getBoolean("juiceReferenceColors", true)
        val lightTop = if (useReference) !dark else androidx.core.graphics.ColorUtils.calculateLuminance(a.bg) > .179
        val lightBottom = if (useReference) !dark else androidx.core.graphics.ColorUtils.calculateLuminance(a.bg2) > .179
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
        w.decorView.background = a.backdrop()
        a.backdropView?.background = a.backdrop()
    }
}
