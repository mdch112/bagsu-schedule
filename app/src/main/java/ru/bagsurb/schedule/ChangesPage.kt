package ru.bagsurb.schedule

import android.view.Gravity
import android.widget.LinearLayout
import java.time.LocalDate
import org.json.JSONArray

internal object ChangesPage {
    @JvmStatic
    fun show(a: MainActivity) {
        a.loadTheme()
        val prefs = Data.prefs(a)
        prefs.edit().putInt("unread", 0).apply()
        val page = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(20) + a.insetLeft, a.insetTop + a.dp(70), a.dp(20) + a.insetRight, a.insetBottom + a.dp(28))
            clipToPadding = false
        }
        a.add(page, a.txt("Изменения", 30, -1))
        a.add(page, a.txt(if (a.busy) "Проверяем расписание…" else prefs.getString("status", "Проверок пока нет"), 14, a.muted))
        if (!a.busy && prefs.getLong("lastCheck", 0) > 0 && !prefs.getString("status", "")!!.startsWith("Ошибка")) {
            val changes = prefs.getInt("lastChanges", 0)
            a.add(page, a.txt(if (changes == 0) "При последней проверке изменений не найдено" else "Последняя проверка: изменений $changes", 15, a.accent))
        }
        a.add(page, a.action("Проверить сейчас") { a.sync() })
        try {
            val history = JSONArray(prefs.getString("history", "[]"))
            if (history.length() == 0) a.add(page, a.txt("История пока пуста. Здесь появятся изменения после следующих успешных проверок.", 16, a.muted))
            for (i in history.length() - 1 downTo 0) {
                val item = history.getJSONObject(i)
                val tile = LinearLayout(a).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(a.dp(14), a.dp(14), a.dp(14), a.dp(14))
                    background = a.shape(a.card, 20)
                }
                val old = item.optString("before")
                val now = item.optString("after")
                a.add(tile, a.txt(Data.date(LocalDate.parse(item.getString("date"))) + " · " + item.optInt("pair") + " пара", 17, a.accent))
                a.add(tile, a.txt(if (old.isEmpty()) "Добавлено" else if (now.isEmpty()) "Отменено" else "Изменено", 16, -1))
                if (old.isNotEmpty()) a.add(tile, a.txt("Было: " + old, 14, a.muted))
                if (now.isNotEmpty()) a.add(tile, a.txt("Стало: " + now, 15, -1))
                a.add(tile, a.txt(item.optString("time"), 12, a.muted))
                a.add(page, tile)
            }
        } catch (_: Exception) {
        }
        val sc = a.FancyScrollView(a).apply {
            barTopPad = a.insetTop + a.dp(74)
            barBotPad = maxOf(a.dp(12), a.insetBottom + a.dp(12))
            isFillViewport = true
            clipToPadding = false
            addView(page)
        }
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(a.dp(20) + a.insetLeft, a.insetTop + a.dp(12), a.dp(20) + a.insetRight, a.dp(10))
            addView(a.backPill("Расписание") {
                a.changesPage = false
                a.pendingPageAnim = -1
                a.show()
            })
        }
        a.setContentView(a.buildFrostedScrollScreen(sc, header, false))
    }
}
