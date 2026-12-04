package ru.bagsurb.schedule

import android.content.SharedPreferences
import android.graphics.Typeface
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView

internal object GradientSettings {
    @JvmStatic fun add(a: MainActivity, panel: LinearLayout, scroll: ScrollView, p: SharedPreferences, dark: Boolean) {
        val gearAnim = a.animateGradientGear
        a.animateGradientGear = 0
        val currentStops = a.loadGradientStops(p)
        val activeStops = if (currentStops != null && currentStops.size >= 2) currentStops else a.bgGradientColors
        val curDeg = a.getGradientDegrees(p)
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(a.txt("Цвета градиента", 16, -1), LinearLayout.LayoutParams(0, -2, 1f))
        val angleButton = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(a.dp(9), a.dp(5), a.dp(9), a.dp(5))
            background = a.shape(a.card, 14)
            tag = a.dp(14)
        }
        val gear = GradientGear(a)
        angleButton.addView(gear, LinearLayout.LayoutParams(a.dp(15), a.dp(15)))
        val angleLabel = a.txt("$curDeg°", 12, a.accent)
        angleLabel.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        angleLabel.setSingleLine(true)
        val labelParams = LinearLayout.LayoutParams(-2, -2)
        labelParams.leftMargin = a.dp(4)
        angleButton.addView(angleLabel, labelParams)
        angleButton.contentDescription = "Направление и угол градиента: $curDeg°"
        angleButton.setOnClickListener {
            gear.animate().rotationBy(90f).setDuration(260).setInterpolator(PathInterpolator(.22f, 1f, .36f, 1f)).start()
            a.openGradientAngleDialog(activeStops, { deg ->
                angleLabel.text = "$deg°"
                angleButton.contentDescription = "Направление и угол градиента: $deg°"
            }, { Widget.refresh(a) })
        }
        header.addView(angleButton, LinearLayout.LayoutParams(-2, -2))
        a.add(panel, header)

        val strip = HorizontalScrollView(a)
        strip.isHorizontalScrollBarEnabled = false
        val row = LinearLayout(a)
        strip.addView(row)
        for (i in activeStops.indices) {
            val onDel: Runnable? = if (activeStops.size > 2) Runnable {
                val next = activeStops.filterIndexed { index, _ -> index != i }.toIntArray()
                a.saveGradientStops(p, next)
                Widget.refresh(a)
                a.appearance()
            } else null
            val chip = a.colorChip("Цвет " + (i + 1), activeStops[i]) {
                a.savedAppearanceScrollY = scroll.scrollY
                val working = activeStops.clone()
                a.openColorPicker("Цвет градиента " + (i + 1), working[i], { color ->
                    working[i] = color
                    a.saveGradientStops(p, working)
                }, {
                    Widget.refresh(a)
                    a.appearance()
                }, onDel)
            }
            val lp = LinearLayout.LayoutParams(-2, -2)
            lp.rightMargin = a.dp(6)
            row.addView(chip, lp)
        }
        if (activeStops.size < 5) {
            val addStop = a.txt("+ Цвет", 13, a.accent)
            addStop.gravity = Gravity.CENTER
            addStop.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11))
            addStop.background = a.shape(a.card, 16)
            addStop.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            addStop.setOnClickListener {
                a.savedAppearanceScrollY = scroll.scrollY
                val nextColor = a.adaptBackground(a.shiftHue(activeStops.last(), 42f), dark)
                val next = activeStops.copyOf(activeStops.size + 1)
                next[next.lastIndex] = nextColor
                a.saveGradientStops(p, next)
                Widget.refresh(a)
                a.appearance()
            }
            val lp = LinearLayout.LayoutParams(-2, -2)
            lp.rightMargin = a.dp(6)
            row.addView(addStop, lp)
        }
        if (currentStops != null) {
            val reset = a.txt("Сброс", 13, a.muted)
            reset.gravity = Gravity.CENTER
            reset.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11))
            reset.background = a.shape(a.card, 16)
            reset.setOnClickListener {
                a.savedAppearanceScrollY = scroll.scrollY
                a.saveGradientStops(p, null)
                Widget.refresh(a)
                a.appearance()
            }
            row.addView(reset)
        }
        a.add(panel, strip)
        if (gearAnim == 1) {
            val ease = PathInterpolator(.22f, 1f, .36f, 1f)
            header.alpha = 0f
            header.translationY = a.dp(8).toFloat()
            header.animate().alpha(1f).translationY(0f).setDuration(240).setInterpolator(ease).start()
            strip.alpha = 0f
            strip.translationY = a.dp(10).toFloat()
            strip.animate().alpha(1f).translationY(0f).setDuration(270).setInterpolator(ease).start()
            gear.rotation = -150f
            gear.scaleX = .6f
            gear.scaleY = .6f
            gear.animate().rotation(0f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(OvershootInterpolator(1.3f)).start()
        } else if (gearAnim == 2) {
            gear.animate().rotationBy(180f).setDuration(380).setInterpolator(PathInterpolator(.22f, 1f, .36f, 1f)).start()
        }
    }
}
