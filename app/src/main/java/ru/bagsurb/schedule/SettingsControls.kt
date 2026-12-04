package ru.bagsurb.schedule

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import java.util.function.IntConsumer

internal object SettingsControls {
    @JvmStatic fun addLayoutAndAppControls(a: MainActivity, panel: LinearLayout, prefs: android.content.SharedPreferences) {
        a.add(panel, a.txt("Вид настроек", 18, -1))
        val layoutMode = a.getSettingsLayout(prefs)
        val modeRow = LinearLayout(a)
        val labels = arrayOf("Один экран", "2 вкладки")
        for (i in labels.indices) {
            val selected = layoutMode == i
            val btn = a.txt(labels[i], 14, if (selected) a.contrast(a.accent) else a.ink)
            btn.setTextColor(if (selected) a.contrast(a.accent) else a.ink)
            btn.isSelected = selected
            btn.gravity = Gravity.CENTER
            btn.setSingleLine(true)
            btn.setPadding(a.dp(8), a.dp(13), a.dp(8), a.dp(13))
            btn.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            btn.background = a.shape(if (selected) a.accent else a.card, 16)
            val params = LinearLayout.LayoutParams(0, -2, 1f)
            params.setMargins(a.dp(3), 0, a.dp(3), 0)
            modeRow.addView(btn, params)
            btn.contentDescription = "Вид настроек: " + labels[i] + if (selected) ", выбран" else ""
            btn.setOnClickListener {
                if (layoutMode != i) {
                    a.savedAppearanceScrollY = 0
                    a.activeSettingsTab = 0
                    a.pendingSettingsTabDir = 0
                    a.animateModeChange = true
                    prefs.edit().putInt("settingsLayout", i).apply()
                    a.appearance()
                }
            }
        }
        a.add(panel, modeRow)
        a.add(panel, a.txt("Приложение", 18, -1))
        a.add(panel, a.action(AppUpdate.label(a)) { AppUpdate.action(a) })
        a.add(panel, a.txt(AppUpdate.info(a), 13, a.muted))
    }

    @JvmStatic fun sliderRow(a: MainActivity, title: String, value: Int, onLiveChange: IntConsumer, onDone: Runnable?): View {
        val box = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(10))
            background = a.shape(a.card, 18)
        }
        val top = LinearLayout(a).apply { gravity = Gravity.CENTER_VERTICAL }
        val label = a.txt(title, 14, -1)
        top.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
        val valText = a.txt("$value%", 13, a.accent)
        valText.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        top.addView(valText)
        box.addView(top)
        val sb = SeekBar(a)
        sb.max = 100
        sb.progress = value.coerceIn(0, 100)
        sb.progressTintList = ColorStateList.valueOf(a.accent)
        sb.thumbTintList = ColorStateList.valueOf(a.accent)
        sb.progressBackgroundTintList = ColorStateList.valueOf(a.tone(a.card, a.ink, .25f))
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                valText.text = "$progress%"
                onLiveChange.accept(progress)
                a.refreshPreview()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) { onDone?.run() }
        })
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = a.dp(6)
        box.addView(sb, params)
        return box
    }

    @JvmStatic fun settingsHeader(a: MainActivity, titleText: String, onBack: Runnable): LinearLayout {
        val header = LinearLayout(a).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(a.dp(20) + a.insetLeft, a.insetTop + a.dp(10), a.dp(20) + a.insetRight, a.dp(6))
        }
        val back = a.chevronButton(false, "Назад", onBack)
        back.background = a.shape(a.card, 20)
        val backParams = LinearLayout.LayoutParams(a.dp(40), a.dp(40))
        backParams.rightMargin = a.dp(12)
        header.addView(back, backParams)
        val title = a.txt(titleText, 24, -1)
        title.setTypeface(null, Typeface.BOLD)
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val hasUpdate = AppUpdate.available(a)
        val update = a.txt(if (hasUpdate) "Обновить" else "Версия", 12, if (hasUpdate) a.contrast(a.accent) else a.accent)
        update.setTextColor(if (hasUpdate) a.contrast(a.accent) else a.accent)
        update.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        update.setPadding(a.dp(12), a.dp(8), a.dp(12), a.dp(8))
        update.background = a.shape(if (hasUpdate) a.accent else a.card, 16)
        update.tag = a.dp(16)
        update.setOnClickListener { AppUpdate.action(a) }
        header.addView(update, LinearLayout.LayoutParams(-2, -2))
        return header
    }

    @JvmStatic fun settingsTabsBar(a: MainActivity): View {
        val bar = LinearLayout(a)
        bar.gravity = Gravity.CENTER
        bar.setPadding(a.dp(4), a.dp(4), a.dp(4), a.dp(4))
        bar.background = GradientDrawable().apply {
            setColor(a.tone(a.card, a.accent, if (a.contrast(a.card) == -1) .12f else .08f))
            cornerRadius = a.dp(22).toFloat()
        }
        val labels = arrayOf("Цвета и фон", "Пары и ещё")
        for (i in labels.indices) {
            val sel = a.activeSettingsTab == i
            val tab = a.txt(labels[i], 13, if (sel) a.contrast(a.accent) else a.ink)
            tab.setTextColor(if (sel) a.contrast(a.accent) else a.ink)
            tab.gravity = Gravity.CENTER
            tab.setSingleLine(true)
            tab.setPadding(a.dp(8), a.dp(10), a.dp(8), a.dp(10))
            tab.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            if (sel) tab.background = GradientDrawable().apply {
                setColor(a.accent)
                cornerRadius = a.dp(18).toFloat()
            }
            tab.tag = a.dp(18)
            tab.isSelected = sel
            tab.contentDescription = labels[i] + if (sel) ", выбрана" else ""
            bar.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
            tab.setOnClickListener {
                if (a.activeSettingsTab != i) {
                    a.pendingSettingsTabDir = if (i > a.activeSettingsTab) 1 else -1
                    a.activeSettingsTab = i
                    a.savedAppearanceScrollY = 0
                    a.appearance()
                }
            }
        }
        return bar
    }
}
