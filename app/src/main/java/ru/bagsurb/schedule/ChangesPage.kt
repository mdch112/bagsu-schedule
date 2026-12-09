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
        a.add(page, a.txt(if (a.busy) "Проверяем расписание…" else SyncStatus.display(a), 14, a.muted))
        if (!a.busy && prefs.getLong("lastCheck", 0) > 0 && !prefs.getString("status", "")!!.startsWith("Ошибка")) {
            val changes = prefs.getInt("lastChanges", 0)
            a.add(page, a.txt(if (changes == 0) "При последней проверке изменений не найдено" else "Последняя проверка: изменений $changes", 15, a.accent))
        }
        a.add(page, a.action("Проверить сейчас") { a.sync() })
        try {
            val history = LessonChanges.cleanHistory(JSONArray(prefs.getString("history", "[]")))
            if (history.length() == 0) a.add(page, a.txt("История пока пуста. Здесь появятся изменения после следующих успешных проверок.", 16, a.muted))
            for (i in history.length() - 1 downTo 0) {
                val item = history.getJSONObject(i)
                val tile = LinearLayout(a).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(a.dp(14), a.dp(14), a.dp(14), a.dp(14))
                    background = a.shape(a.card, 20)
                }
                val detail = LessonChanges.detail(item) ?: continue
                a.add(tile, a.txt(Data.date(LocalDate.parse(item.getString("date"))) + " · " + item.optInt("pair") + " пара", 17, a.accent))
                a.add(tile, a.txt(detail.kind,16,a.accent))
                if(detail.title.isNotBlank()) a.add(tile,a.txt(detail.title,18,-1))
                for(field in detail.fields) {
                    a.add(tile,a.txt(field.label,12,a.muted))
                    if(detail.kind!="Добавлено") a.add(tile,a.txt("Было: "+field.before.ifBlank{"Не указано"},14,a.muted))
                    if(detail.kind!="Отменено") a.add(tile,a.txt("Стало: "+field.after.ifBlank{"Не указано"},15,-1))
                }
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
