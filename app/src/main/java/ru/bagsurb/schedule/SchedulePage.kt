package ru.bagsurb.schedule

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object SchedulePage {
    @JvmStatic
    fun renderInto(a: MainActivity, container: LinearLayout, day: LocalDate) {
        val prefs = a.getPreferences(0)
        val hlPractice = prefs.getBoolean("highlightPractice", true)
        val hlCredit = prefs.getBoolean("highlightCredit", true)
        a.add(container, a.txt(Data.date(day), 22, -1))
        val rows = Data.rows(a, day)
        if (rows == null || rows.length() == 0) {
            a.add(container, a.txt(if (rows == null) "Нет подтверждённых данных" else "Нет занятий", 16, 0xffaeb4c3.toInt()))
            return
        }
        for (i in 0 until rows.length()) {
            val item = rows.optJSONObject(i) ?: continue
            val pair = item.optInt("pair")
            val card = LinearLayout(a)
            card.orientation = LinearLayout.VERTICAL
            val pad = 6 + prefs.getInt("spacing", 50) / 5
            card.setPadding(a.dp(pad), a.dp(pad), a.dp(pad), a.dp(pad))
            val lessonType = Data.lessonType(item.optString("type"), item.optString("title"))
            val isPractice = lessonType == "Практическое занятие"
            val isCredit = lessonType == "Зачёт" || lessonType == "Дифференцированный зачёт"
            val highlighted = (isPractice && hlPractice) || (isCredit && hlCredit)
            var headColor = a.accent
            if (highlighted) {
                headColor = if (isCredit) a.resolvedCreditAccent() else a.resolvedPracticeAccent()
                card.background = a.highlightShape(headColor, isPractice && a.bagsu() && prefs.getInt("practiceColorCustom", 0) == 0)
            } else {
                card.background = a.shape(a.card, prefs.getInt("radius", 22))
            }
            val time = if (pair in 1..Data.TIMES.size) Data.TIMES[pair - 1] else ""
            val header = "$pair пара  •  $time" + if (lessonType.isEmpty()) "" else "  $lessonType"
            a.add(card, a.txt(header, 13, headColor))
            a.add(card, a.txt(item.optString("title"), 19, -1))
            val teacher = Data.teacherLabel(item.optString("teacher"))
            if (teacher.isNotEmpty()) a.add(card, a.txt(teacher, 14, 0xffc7c9d4.toInt()))
            if (item.optString("room").isNotEmpty()) a.add(card, a.txt("Аудитория " + item.optString("room"), 14, a.secondaryAccent))
            a.add(container, card)
        }
    }

    @JvmStatic
    fun build(a: MainActivity, targetDay: LocalDate): MainActivity.FancyScrollView {
        val curDay = MainActivity.studyDay(targetDay)
        val container = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(20) + a.insetLeft, a.dp(4), a.dp(20) + a.insetRight, a.insetBottom + a.dp(20))
        }
        val sc = a.FancyScrollView(a).apply {
            barTopPad = a.dp(8)
            barBotPad = maxOf(a.dp(12), a.insetBottom + a.dp(12))
            isFillViewport = true
            clipToPadding = false
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(a.dp(18))
            addView(container)
        }
        val start = curDay.minusDays((curDay.dayOfWeek.value - 1).toLong())
        if (a.week) {
            val range = LinearLayout(a).apply { gravity = Gravity.CENTER_VERTICAL }
            val prev = a.chevronButton(false, "Предыдущая неделя") {
                a.pendingScheduleDir = -1
                a.day = MainActivity.shiftDay(a.day, true, -1)
                a.show()
            }
            val next = a.chevronButton(true, "Следующая неделя") {
                a.pendingScheduleDir = 1
                a.day = MainActivity.shiftDay(a.day, true, 1)
                a.show()
            }
            range.addView(prev, LinearLayout.LayoutParams(a.dp(40), a.dp(40)))
            val fmt = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"))
            val dates = a.txt(start.format(fmt) + " — " + start.plusDays(5).format(fmt), 14, a.ink)
            dates.gravity = Gravity.CENTER
            range.addView(dates, LinearLayout.LayoutParams(0, -2, 1f))
            range.addView(next, LinearLayout.LayoutParams(a.dp(40), a.dp(40)))
            a.add(container, range)

            val nav = LinearLayout(a)
            val dayBtns = arrayOfNulls<TextView>(6)
            val dayHeaderIndex = IntArray(6)
            val shortDays = arrayOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
            for (i in 0 until 6) {
                val d = start.plusDays(i.toLong())
                val t = a.txt(shortDays[i] + "\n" + d.dayOfMonth, 15, if (d == curDay) a.contrast(a.accent) else a.ink)
                t.setTextColor(if (d == curDay) a.contrast(a.accent) else a.ink)
                t.isSelected = d == curDay
                t.gravity = Gravity.CENTER
                t.setPadding(0, a.dp(9), 0, a.dp(9))
                t.background = a.shape(if (d == curDay) a.accent else a.card, 14)
                val params = LinearLayout.LayoutParams(0, -2, 1f)
                params.setMargins(2, 0, 2, 0)
                nav.addView(t, params)
                dayBtns[i] = t
                t.setOnClickListener {
                    a.day = d
                    for (j in 0 until 6) {
                        val sel = j == i
                        dayBtns[j]!!.isSelected = sel
                        dayBtns[j]!!.setTextColor(if (sel) a.contrast(a.accent) else a.ink)
                        dayBtns[j]!!.background = a.shape(if (sel) a.accent else a.card, 14)
                    }
                    val targetIdx = dayHeaderIndex[i]
                    if (targetIdx >= 0 && targetIdx < container.childCount) {
                        val target: View = container.getChildAt(targetIdx)
                        sc.smoothScrollTo(0, maxOf(0, target.top - a.dp(4)))
                    }
                }
            }
            a.add(container, nav)
            for (i in 0 until 6) {
                dayHeaderIndex[i] = container.childCount
                a.renderInto(container, start.plusDays(i.toLong()))
            }
        } else {
            a.renderInto(container, curDay)
        }
        a.add(container, a.txt(if (a.busy) "Обновление…" else Data.prefs(a).getString("status", "Нет загруженного расписания"), 12, 0xffaeb4c3.toInt()))
        return sc
    }
}
