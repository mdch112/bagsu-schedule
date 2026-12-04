package ru.bagsurb.schedule

import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout

internal object ScheduleHeader {
    @JvmStatic fun modeSwitch(a: MainActivity): android.view.View {
        val bar = LinearLayout(a)
        bar.gravity = Gravity.CENTER
        bar.setPadding(a.dp(4), a.dp(4), a.dp(4), a.dp(4))
        bar.background = android.graphics.drawable.GradientDrawable().apply {
            setColor(a.tone(a.card, a.accent, if (a.contrast(a.card) == -1) .12f else .08f))
            cornerRadius = a.dp(28).toFloat()
        }
        for (i in 0 until 2) {
            val weekly = i == 1
            val selected = a.week == weekly
            val tab = a.txt(if (weekly) "Неделя" else "Сегодня", 15, if (selected) a.contrast(a.accent) else a.ink)
            tab.setTextColor(if (selected) a.contrast(a.accent) else a.ink)
            tab.gravity = Gravity.CENTER
            tab.minHeight = a.dp(48)
            tab.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            if (selected) {
                tab.background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(a.accent)
                    cornerRadius = a.dp(24).toFloat()
                }
            }
            tab.tag = a.dp(24)
            tab.isSelected = selected
            tab.contentDescription = (if (weekly) "Неделя" else "Сегодня") + if (selected) ", выбрано" else ""
            bar.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
            tab.setOnClickListener {
                if (a.week != weekly) {
                    a.week = weekly
                    if (!weekly) a.day = MainActivity.studyDay(Data.today())
                    a.animateModeChange = true
                    a.show()
                }
            }
        }
        return bar
    }

    @JvmStatic fun build(a: MainActivity, reuseShell: Boolean) {
        a.scheduleShell.setBackgroundColor(Color.TRANSPARENT)
        a.scheduleTopBox.removeAllViews()
        a.scheduleTopBox.setPadding(a.dp(20) + a.insetLeft, a.insetTop + a.dp(10), a.dp(20) + a.insetRight, a.dp(4))

        val groupRow = FrameLayout(a)
        groupRow.minimumHeight = a.dp(32)
        val group = a.txt("ОГБ-21-3", 22, a.accent)
        group.gravity = Gravity.CENTER
        group.setTypeface(null, Typeface.BOLD)
        groupRow.addView(group, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))

        if (a.busy) {
            val state = LinearLayout(a).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(a.dp(8), a.dp(4), a.dp(9), a.dp(4))
                background = a.shape(a.tone(a.card, a.accent, .14f), 14)
            }
            val spinnerParams = LinearLayout.LayoutParams(a.dp(16), a.dp(16))
            spinnerParams.rightMargin = a.dp(5)
            state.addView(SyncSpinner(a), spinnerParams)
            val label = a.txt("Обновление", 11, a.ink)
            label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
            label.setSingleLine(true)
            state.addView(label)
            groupRow.addView(state, FrameLayout.LayoutParams(-2, -2, Gravity.END or Gravity.CENTER_VERTICAL))
        }
        a.add(a.scheduleTopBox, groupRow)
        val head = LinearLayout(a).apply { gravity = Gravity.CENTER_VERTICAL }
        val heading = a.txt("Расписание", 30, -1)
        head.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        head.addView(a.navIcon("history", "Изменения", {
            a.changesPage = true
            a.pendingPageAnim = 1
            a.showChanges()
        }, Data.prefs(a).getInt("unread", 0)))
        head.addView(a.headerIcon(false) { a.sync() })
        head.addView(a.headerIcon(true) {
            a.savedAppearanceScrollY = 0
            a.pendingPageAnim = 1
            a.appearance()
        })
        a.add(a.scheduleTopBox, head)
        a.add(a.scheduleTopBox, a.modeSwitch())
        if (reuseShell) a.applyPressFeedback(a.scheduleTopBox)
    }
}
