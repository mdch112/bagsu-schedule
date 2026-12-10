package ru.bagsurb.schedule

import android.animation.ArgbEvaluator
import android.graphics.Color
import kotlin.math.abs

internal object ThemeColors {
    @JvmStatic fun computeSchemeColors(primary: Int, secondary: Int, surfaceOverride: Int, isBagsu: Boolean, dark: Boolean, bgStyle: Int): IntArray {
        val card = when {
            isBagsu && (bgStyle == MainActivity.BG_TONAL || bgStyle == MainActivity.BG_GRADIENT) ->
                if (dark) 0xff291d45.toInt() else 0xfffaf7ff.toInt()
            isBagsu -> if (dark) 0xff271c40.toInt() else 0xffede5ff.toInt()
            surfaceOverride != 0 && (bgStyle == MainActivity.BG_SOFT || bgStyle == MainActivity.BG_PURE) -> surfaceOverride
            bgStyle == MainActivity.BG_TONAL || bgStyle == MainActivity.BG_GRADIENT ->
                if (dark) tone(0xff161820.toInt(), primary, .28f) else tone(-1, primary, .04f)
            bgStyle == MainActivity.BG_SOFT ->
                if (dark) tone(0xff1b1d24.toInt(), primary, .18f) else tone(-1, primary, .15f)
            else -> if (dark) tone(0xff14151a.toInt(), primary, .22f) else tone(-1, primary, .13f)
        }
        val bg: Int
        val bg2: Int
        when (bgStyle) {
            MainActivity.BG_GRADIENT -> {
                bg = if (isBagsu) {
                    if (dark) 0xff19102e.toInt() else 0xffe8ddff.toInt()
                } else if (dark) tone(0xff0a0b10.toInt(), primary, .26f) else tone(-1, primary, .24f)
                bg2 = if (isBagsu) {
                    if (dark) 0xff142112.toInt() else 0xffe4f0d8.toInt()
                } else if (dark) tone(0xff0a0b10.toInt(), secondary, .24f) else tone(-1, secondary, .22f)
            }
            MainActivity.BG_SOFT -> {
                bg = if (isBagsu) {
                    if (dark) 0xff12101a.toInt() else 0xfffaf8ff.toInt()
                } else if (dark) tone(0xff101116.toInt(), primary, .08f) else tone(0xfffafafa.toInt(), primary, .06f)
                bg2 = bg
            }
            MainActivity.BG_PURE -> {
                bg = if (dark) 0xff000000.toInt() else -1
                bg2 = bg
            }
            else -> {
                bg = if (isBagsu) {
                    if (dark) 0xff140e24.toInt() else 0xffebe2ff.toInt()
                } else if (dark) tone(0xff0b0c10.toInt(), primary, .18f) else tone(-1, primary, .20f)
                bg2 = bg
            }
        }
        val ink = tone(if (dark) 0xfffafafa.toInt() else 0xff151515.toInt(), primary, .10f)
        val muted = if (dark) 0xffc7c9d4.toInt() else 0xff555555.toInt()
        return intArrayOf(bg, bg2, card, primary, secondary, ink, muted)
    }

    @JvmStatic fun adaptAccent(color: Int, dark: Boolean): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        if (dark) {
            if (hsv[1] > .64f) hsv[1] = .54f
            else if (hsv[1] > .08f && hsv[1] < .28f) hsv[1] = .36f
            hsv[2] = maxOf(.86f, hsv[2])
            for (i in 0 until 12) {
                if (luminance(Color.HSVToColor(hsv)) >= 168) break
                hsv[2] = minOf(1f, hsv[2] + .04f)
                hsv[1] = maxOf(.15f, hsv[1] - .05f)
            }
        } else {
            if (hsv[1] > .08f) hsv[1] = maxOf(.45f, minOf(.86f, hsv[1]))
            hsv[2] = minOf(.68f, maxOf(.36f, hsv[2]))
            for (i in 0 until 12) {
                if (luminance(Color.HSVToColor(hsv)) <= 112) break
                hsv[2] = maxOf(.24f, hsv[2] - .05f)
            }
        }
        return Color.HSVToColor(hsv)
    }

    @JvmStatic fun adaptBackground(color: Int, dark: Boolean): Int {
        if ((luminance(color) <= 145) == dark) return color
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        if (dark) {
            hsv[1] = minOf(.55f, hsv[1])
            hsv[2] = .12f
        } else {
            hsv[1] = minOf(.24f, hsv[1])
            hsv[2] = .96f
        }
        return Color.HSVToColor(hsv)
    }

    @JvmStatic fun adaptSurface(color: Int, dark: Boolean): Int {
        if ((luminance(color) <= 145) == dark) return color
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        if (dark) {
            hsv[1] = minOf(.45f, hsv[1])
            hsv[2] = .20f
        } else {
            hsv[1] = minOf(.16f, hsv[1])
            hsv[2] = .99f
        }
        return Color.HSVToColor(hsv)
    }

    @JvmStatic fun luminance(c: Int): Int =
        (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000

    @JvmStatic fun contrast(c: Int): Int =
        if (luminance(c) > 145) 0xff171717.toInt() else 0xffffffff.toInt()

    @JvmStatic fun tone(base: Int, tint: Int, amount: Float): Int =
        ArgbEvaluator().evaluate(amount.coerceIn(0f, 1f), base, tint) as Int

    @JvmStatic fun colorSaturation(color: Int): Float {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        return hsv[1]
    }

    @JvmStatic fun shiftHue(color: Int, deg: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + deg + 360f) % 360f
        if (hsv[1] < .34f) hsv[1] = .50f
        return Color.HSVToColor(hsv)
    }

    @JvmStatic fun hueDistance(c1: Int, c2: Int): Float {
        val h1 = FloatArray(3)
        val h2 = FloatArray(3)
        Color.colorToHSV(c1, h1)
        Color.colorToHSV(c2, h2)
        if (h1[1] < .1f || h2[1] < .1f) return 180f
        val diff = abs(h1[0] - h2[0])
        return minOf(diff, 360f - diff)
    }
}
