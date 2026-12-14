package ru.bagsurb.schedule

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialChanges(a: MainActivity, revision: Int) {
    val ui = MaterialTheme.colorScheme
    val prefs = Data.prefs(a)
    val raw = prefs.getString("history", "[]")
    val history = remember(raw) {
        runCatching { LessonChanges.cleanHistory(JSONArray(raw)) }.getOrElse { JSONArray() }
    }
    val days = remember(history) { LessonChanges.grouped(history) }
    val status = SyncStatus.display(a)
    val count = LessonChanges.lastCount(prefs, history)
    val busy = a.busy
    val result = when {
        busy -> "Проверяем расписание…"
        status.startsWith("Ошибка") -> "Не удалось обновить"
        prefs.getLong("lastCheck", 0L) == 0L -> "Первая проверка"
        count == 0 -> "Новых изменений нет"
        else -> "Новых изменений · $count"
    }
    val padding = with(LocalDensity.current) {
        PaddingValues(a.insetLeft.toDp(), a.insetTop.toDp(), a.insetRight.toDp(), a.insetBottom.toDp())
    }
    MaterialTheme(colorScheme = ui) {
        Column(Modifier.fillMaxSize().scheduleBackground(a).padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { a.returnToSchedule() }) {
                    Icon(Icons.Default.ArrowBack, "Назад", tint = ui.onBackground)
                }
                Text("Изменения", Modifier.weight(1f), color = ui.onBackground, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            }
            PullToRefreshBox(busy, { if (!busy) a.sync() }, Modifier.weight(1f)) {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = ui.surface) {
                            Column(Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(Modifier.fillMaxWidth().semantics {
                                    liveRegion = LiveRegionMode.Polite
                                }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(result, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                    Text(status, fontSize = 12.sp, lineHeight = 16.sp, color = ui.onSurfaceVariant)
                                }
                                Button(onClick = { a.sync() }, enabled = !busy, modifier = Modifier.align(Alignment.End),
                                    contentPadding = PaddingValues(horizontal = 16.dp)) {
                                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = ui.primary, strokeWidth = 2.dp)
                                    else Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("Проверить")
                                }
                            }
                        }
                    }
                if (days.isEmpty() && !busy) item {
                    Text(if (prefs.getLong("lastCheck", 0L) == 0L)
                        "После первой успешной загрузки приложение сможет отслеживать изменения."
                    else "Здесь появятся добавленные, отменённые и изменённые пары.",
                            Modifier.padding(16.dp), color = ui.onBackground)
                    }
                    days.forEach { day ->
                        item {
                            val label = runCatching { Data.date(LocalDate.parse(day.date)) }.getOrDefault(day.date)
                            Text(label.replaceFirstChar { it.uppercase() }, Modifier.padding(start = 4.dp, top = 8.dp),
                                color = ui.onBackground, style = MaterialTheme.typography.labelLarge)
                        }
                        day.batches.forEach { batch ->
                            batch.groups.forEach { group -> item { ChangeCard(group, batch.time) } }
                        }
                    }
                }
            }
            NavigationBar(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(28.dp)), containerColor = ui.surface, windowInsets = WindowInsets(0,0,0,0)) {
                val colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ui.primary, selectedIconColor = ui.onPrimary,
                    selectedTextColor = ui.onSurface, unselectedIconColor = ui.onSurfaceVariant,
                    unselectedTextColor = ui.onSurfaceVariant
                )
                NavigationBarItem(false, { a.returnToSchedule() }, { Icon(Icons.Default.Today, null) }, colors = colors, label = { Text("Расписание") })
                NavigationBarItem(true, {}, { Icon(Icons.Default.History, null) }, colors = colors, label = { Text("Изменения") })
                NavigationBarItem(false, {
                    a.savedAppearanceScrollY = 0
                    a.pendingPageAnim = 1
                    a.appearance()
                }, { Icon(Icons.Default.Settings, null) }, colors = colors, label = { Text("Настройки") })
            }
        }
    }
}

@Composable
private fun ChangeCard(group: LessonChanges.Group, time: String) {
    val ui = MaterialTheme.colorScheme
    val detail = group.detail
    val tint = when (detail.kind) {
        "Добавлено" -> Color(0xff34d399)
        "Отменено" -> Color(0xfffbbf24)
        else -> ui.primary
    }
    val fill = lerp(ui.surface, tint, .14f)
    val ink = Color(UiPreferences.readable(tint.toArgb(), fill.toArgb(), 4.5))
    Surface(shape = RoundedCornerShape(16.dp), color = ui.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(LessonChanges.pairLabel(group.pairs), Modifier.weight(1f), color = ui.onSurfaceVariant, fontSize = 13.sp)
                Text(detail.kind, Modifier.background(fill, CircleShape).padding(horizontal = 9.dp, vertical = 3.dp),
                    color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                if (time.isNotBlank()) Text(time.substringAfterLast(' '), fontFamily = FontFamily.Monospace,
                    color = ui.onSurfaceVariant, fontSize = 12.sp)
            }
            if (detail.title.isNotBlank()) Text(displaySubject(detail.title), fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium)
            if (detail.kind == "Изменено") {
                detail.fields.forEach { field ->
                    Text(field.label, style = MaterialTheme.typography.labelMedium, color = ui.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Было" to field.before, "Стало" to field.after).forEachIndexed { index, (label, value) ->
                            Column(Modifier.weight(1f).fillMaxHeight().background(
                                if (index == 0) ui.background else fill, RoundedCornerShape(12.dp)).padding(12.dp)) {
                                Text(label, color = if (index == 0) ui.onBackground else ink, style = MaterialTheme.typography.labelMedium)
                                Text(value.ifBlank { "Не указано" }, color = if (index == 0) ui.onBackground else ink,
                                    style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            } else {
                val summary = if (detail.kind == "Добавлено") detail.newSummary else detail.oldSummary
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    summary.lines().filter { it.isNotBlank() && !(detail.title.isNotBlank() && it.startsWith("Предмет:")) }.forEach { line ->
                        val icon = when (line.substringBefore(':')) {
                            "Преподаватель" -> Icons.Default.Person
                            "Аудитория" -> Icons.Default.Place
                            else -> null
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (icon != null) Icon(icon, line.substringBefore(':'), Modifier.size(16.dp), tint = ui.onSurfaceVariant)
                            val type = line.startsWith("Тип занятия:")
                            Text(if (icon != null || type) line.substringAfter(": ") else line,
                                if (type) Modifier.background(ui.background, CircleShape).padding(horizontal = 9.dp, vertical = 2.dp) else Modifier,
                                color = if (type) ui.onBackground else ui.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (' ' in time) Text("Проверено " + time.substringBeforeLast(' '), color = ui.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

private fun displaySubject(title: String): String {
    // Older history entries can contain two identical copies of the subject.
    val words = title.trim().split(Regex("\\s+"))
    val half = words.size / 2
    return if (half >= 2 && words.take(half) == words.drop(half)) {
        words.take(half).joinToString(" ")
    } else title
}
