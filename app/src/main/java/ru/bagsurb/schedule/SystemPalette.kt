package ru.bagsurb.schedule

import android.app.WallpaperManager
import android.os.Build

internal object SystemPalette {
    @JvmStatic fun dynamicPalettes(a: MainActivity, dark: Boolean): Array<MainActivity.PaletteOption> {
        val wpColors = a.readWallpaperSeeds()?.filter { it != 0 && a.colorSaturation(it) >= .14f } ?: emptyList()
        if (Build.VERSION.SDK_INT >= 31) {
            val a1 = a.systemColor(if (dark) "system_accent1_200" else "system_accent1_600", 0)
            val a2 = a.systemColor(if (dark) "system_accent2_200" else "system_accent2_600", 0)
            val a3 = a.systemColor(if (dark) "system_accent3_200" else "system_accent3_600", 0)
            val monetMuted = (a1 == 0 || a.colorSaturation(a1) < .14f) &&
                (a2 == 0 || a.colorSaturation(a2) < .14f) &&
                (a3 == 0 || a.colorSaturation(a3) < .14f)
            if (!monetMuted) {
                val p1 = if (a.colorSaturation(a1) >= .14f) a1 else if (wpColors.isNotEmpty())
                    a.adaptAccent(wpColors[0], dark) else if (dark) 0xffb5c5ff.toInt() else 0xff3659a7.toInt()
                val p2 = if (a.colorSaturation(a2) >= .16f) a2 else a.adaptAccent(a.shiftHue(p1, 35f), dark)
                val p3 = if (a.colorSaturation(a3) >= .14f) a3 else a.adaptAccent(a.shiftHue(p1, -48f), dark)
                val p4 = if (wpColors.isNotEmpty()) a.adaptAccent(wpColors[0], dark) else a.adaptAccent(a.shiftHue(p1, 130f), dark)
                val s1 = a.ensureDistinctSecondary(p1, p3, dark)
                val s2 = a.ensureDistinctSecondary(p2, p1, dark)
                val s3 = a.ensureDistinctSecondary(p3, p1, dark)
                val s4 = a.ensureDistinctSecondary(p4, if (wpColors.size > 1) wpColors[1] else a.shiftHue(p4, 52f), dark)
                val surface = if (dark) a.tone(a.systemColor("system_neutral1_800", 0xff22242c.toInt()), p1, .24f)
                    else a.tone(a.systemColor("system_neutral1_50", -1), p1, .14f)
                return arrayOf(
                    MainActivity.PaletteOption("Обои · Основной", "Основной", p1, s1, surface),
                    MainActivity.PaletteOption("Обои · Мягкий", "Мягкий", p2, s2, 0),
                    MainActivity.PaletteOption("Обои · Контраст", "Контраст", p3, s3, 0),
                    MainActivity.PaletteOption("Обои · Насыщенный", "Обои", p4, s4, 0)
                )
            }
        }
        if (wpColors.isNotEmpty()) {
            val base0 = wpColors[0]
            val base1 = if (wpColors.size > 1) wpColors[1] else a.shiftHue(base0, 45f)
            val base2 = if (wpColors.size > 2) wpColors[2] else a.shiftHue(base0, -52f)
            val p1 = a.adaptAccent(base0, dark)
            var p2 = a.adaptAccent(base1, dark)
            if (a.hueDistance(p1, p2) < 26f) p2 = a.adaptAccent(a.shiftHue(p1, 44f), dark)
            var p3 = a.adaptAccent(base2, dark)
            if (a.hueDistance(p1, p3) < 26f || a.hueDistance(p2, p3) < 20f) p3 = a.adaptAccent(a.shiftHue(p1, -55f), dark)
            val p4 = a.adaptAccent(a.shiftHue(base0, 150f), dark)
            return arrayOf(
                MainActivity.PaletteOption("Обои · Основной", "Основной", p1, a.ensureDistinctSecondary(p1, p2, dark), 0),
                MainActivity.PaletteOption("Обои · Второй тон", "Второй", p2, a.ensureDistinctSecondary(p2, p1, dark), 0),
                MainActivity.PaletteOption("Обои · Тёплый/Холод", "Третич.", p3, a.ensureDistinctSecondary(p3, p1, dark), 0),
                MainActivity.PaletteOption("Обои · Контраст", "Контраст", p4, a.ensureDistinctSecondary(p4, p1, dark), 0)
            )
        }
        return arrayOf(
            MainActivity.PaletteOption("Система · Основной", "Основной", if (dark) 0xffb5c5ff.toInt() else 0xff3659a7.toInt(), if (dark) 0xffffd477.toInt() else 0xff816000.toInt(), 0),
            MainActivity.PaletteOption("Система · Мягкий", "Мягкий", if (dark) 0xffb8c8e8.toInt() else 0xff4c5d7e.toInt(), if (dark) 0xff70d9c4.toInt() else 0xff006b5f.toInt(), 0),
            MainActivity.PaletteOption("Система · Контраст", "Контраст", if (dark) 0xffd0bcff.toInt() else 0xff6750a4.toInt(), if (dark) 0xffffb1c8.toInt() else 0xffa43f60.toInt(), 0),
            MainActivity.PaletteOption("Система · Свежий", "Свежий", if (dark) 0xff70d9c4.toInt() else 0xff006b5f.toInt(), if (dark) 0xffffb77b.toInt() else 0xff984c16.toInt(), 0)
        )
    }

    @JvmStatic fun systemColor(a: MainActivity, name: String, fallback: Int): Int {
        if (Build.VERSION.SDK_INT >= 31) {
            val id = when (name) {
                "system_neutral1_900" -> android.R.color.system_neutral1_900
                "system_neutral1_800" -> android.R.color.system_neutral1_800
                "system_neutral1_50" -> android.R.color.system_neutral1_50
                "system_neutral1_10" -> android.R.color.system_neutral1_10
                "system_neutral2_800" -> android.R.color.system_neutral2_800
                "system_neutral2_700" -> android.R.color.system_neutral2_700
                "system_neutral2_200" -> android.R.color.system_neutral2_200
                "system_neutral2_50" -> android.R.color.system_neutral2_50
                "system_accent1_100" -> android.R.color.system_accent1_100
                "system_accent1_200" -> android.R.color.system_accent1_200
                "system_accent1_600" -> android.R.color.system_accent1_600
                "system_accent1_700" -> android.R.color.system_accent1_700
                "system_accent2_100" -> android.R.color.system_accent2_100
                "system_accent2_200" -> android.R.color.system_accent2_200
                "system_accent2_600" -> android.R.color.system_accent2_600
                "system_accent2_700" -> android.R.color.system_accent2_700
                "system_accent3_100" -> android.R.color.system_accent3_100
                "system_accent3_200" -> android.R.color.system_accent3_200
                "system_accent3_600" -> android.R.color.system_accent3_600
                "system_accent3_700" -> android.R.color.system_accent3_700
                else -> 0
            }
            if (id != 0) {
                try { return a.resources.getColor(id, a.theme) } catch (_: Exception) {}
            }
        }
        return fallback
    }

    @JvmStatic fun readWallpaperSeeds(a: MainActivity): IntArray? {
        if (Build.VERSION.SDK_INT >= 27) {
            try {
                val manager = WallpaperManager.getInstance(a)
                val colors = manager?.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                if (colors != null) {
                    return intArrayOf(colors.primaryColor.toArgb(), colors.secondaryColor?.toArgb() ?: 0, colors.tertiaryColor?.toArgb() ?: 0)
                }
            } catch (_: Exception) {}
        }
        return null
    }

    @JvmStatic fun ensureDistinctSecondary(a: MainActivity, primary: Int, candidate: Int, dark: Boolean): Int {
        var secondary = a.adaptAccent(candidate, dark)
        if (a.colorSaturation(secondary) < .14f || a.hueDistance(primary, secondary) < 34f) {
            secondary = a.adaptAccent(a.shiftHue(primary, 48f), dark)
        }
        return secondary
    }
}
