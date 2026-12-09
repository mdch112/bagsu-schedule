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
            for (day in LessonChanges.grouped(history)) {
                val tile = LinearLayout(a).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(a.dp(14), a.dp(14), a.dp(14), a.dp(14))
                    background = a.shape(a.card, 20)
                }
                val date = runCatching { Data.date(LocalDate.parse(day.date)) }.getOrDefault(day.date)
                a.add(tile, a.txt(date.replaceFirstChar { it.uppercase() },19,a.accent))
                for(batch in day.batches) {
                    for(group in batch.groups) {
                        val detail = group.detail
                        a.add(tile, a.txt(LessonChanges.pairLabel(group.pairs)+" · "+
                            if(detail.kind=="Изменено" && detail.fields.size==1) detail.fields[0].label else detail.kind,14,a.accent))
                        if(detail.title.isNotBlank()) a.add(tile,a.txt(detail.title,17,-1))
                        for(field in detail.fields) {
                            if(detail.fields.size>1 || detail.kind!="Изменено") a.add(tile,a.txt(field.label,12,a.muted))
                            if(detail.kind!="Добавлено") a.add(tile,a.txt("Было: "+field.before.ifBlank{"Не указано"},14,a.muted))
                            if(detail.kind!="Отменено") a.add(tile,a.txt((if(detail.kind=="Добавлено") "" else "Стало: ")+field.after.ifBlank{"Не указано"},15,-1))
                        }
                    }
                    if(batch.time.isNotBlank()) a.add(tile,a.txt("Проверено: "+batch.time,12,a.muted))
                }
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
