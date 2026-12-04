package ru.bagsurb.schedule

import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Compose screens share the existing Java data layer and persisted theme model. */
internal object ComposeUi {
    @JvmStatic fun schedule(a: MainActivity): View = host(a) { Theme(a) { Schedule(a) } }
    @JvmStatic fun changes(a: MainActivity): View = host(a) { Theme(a) { Changes(a) } }
    @JvmStatic fun settings(a: MainActivity): View = host(a) { Settings(a) }
    private fun host(a: MainActivity, content: @Composable () -> Unit): ComposeView =
        ComposeView(a).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent(content)
        }
}

private fun readable(color: Color): Color =
    if (color.luminance() > 0.179f) Color(0xff141414) else Color.White

@Composable private fun Theme(a: MainActivity, content: @Composable () -> Unit) {
    val primary = Color(a.accent)
    val surface = Color(a.card)
    val bg = Color(a.bg)
    val dark = a.isDarkTheme(a.getPreferences(0))
    val scheme = if (dark) darkColorScheme(
        primary = primary, onPrimary = readable(primary), secondary = Color(a.secondaryAccent),
        background = bg, onBackground = readable(bg), surface = surface, onSurface = readable(surface),
        surfaceVariant = surface, onSurfaceVariant = readable(surface)
    ) else lightColorScheme(
        primary = primary, onPrimary = readable(primary), secondary = Color(a.secondaryAccent),
        background = bg, onBackground = readable(bg), surface = surface, onSurface = readable(surface),
        surfaceVariant = surface, onSurfaceVariant = readable(surface)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable private fun frame(a: MainActivity): Modifier {
    val density = LocalDensity.current
    return Modifier.fillMaxSize().padding(
        start = with(density) { a.insetLeft.toDp() } + 16.dp,
        top = with(density) { a.insetTop.toDp() } + 8.dp,
        end = with(density) { a.insetRight.toDp() } + 16.dp,
        bottom = with(density) { a.insetBottom.toDp() }
    )
}

private fun dateAt(base: LocalDate, offset: Int, weekly: Boolean): LocalDate {
    if (weekly) return MainActivity.studyDay(base.plusWeeks(offset.toLong()))
    // Six study days per week; skip Sundays, including for negative offsets.
    val monday = base.minusDays((base.dayOfWeek.value - 1).toLong())
    val n = base.dayOfWeek.value - 1 + offset
    return monday.plusWeeks(Math.floorDiv(n, 6).toLong()).plusDays(Math.floorMod(n, 6).toLong())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Schedule(a: MainActivity) {
    var weekly by remember { mutableStateOf(a.week) }
    var selected by remember { mutableStateOf(a.day) }
    val unread = Data.prefs(a).getInt("unread", 0)
    val cs = MaterialTheme.colorScheme
    Column(frame(a)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            Text("ОГБ-21-3", color = cs.primary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Расписание", Modifier.weight(1f), color = cs.onBackground,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { a.changesPage = true; a.pendingPageAnim = 1; a.showChanges() }) {
                Box {
                    Icon(Icons.Default.History, "Изменения")
                    if (unread > 0) Badge(Modifier.align(Alignment.TopEnd)) { Text(if (unread > 9) "9+" else unread.toString()) }
                }
            }
            IconButton(onClick = { a.sync() }, enabled = !a.busy) { Icon(Icons.Default.Refresh, "Обновить расписание") }
            IconButton(onClick = { a.pendingPageAnim = 1; a.appearance() }) {
                Box {
                    Icon(Icons.Default.Settings, "Настройки")
                    if (AppUpdate.available(a)) Badge(Modifier.align(Alignment.TopEnd))
                }
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Сегодня", "Неделя").forEachIndexed { index, text ->
                SegmentedButton(selected = weekly == (index == 1), onClick = {
                    if (weekly != (index == 1)) { selected = a.day; weekly = index == 1; a.week = weekly }
                }, shape = SegmentedButtonDefaults.itemShape(index, 2)) { Text(text) }
            }
        }
        if (a.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 6.dp))
        key(weekly) {
            val base = remember { selected }
            val pager = rememberPagerState(initialPage = 5000) { 10001 }
            val scope = rememberCoroutineScope()
            LaunchedEffect(pager.settledPage) {
                val newDay = dateAt(base, pager.settledPage - 5000, weekly)
                selected = newDay
                a.day = newDay
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { scope.launch { pager.animateScrollToPage((pager.currentPage - 1).coerceAtLeast(0)) } }) {
                    Icon(Icons.Default.ChevronLeft, "Предыдущий период")
                }
                TextButton(onClick = {
                    a.day = MainActivity.studyDay(Data.today()); a.show()
                }, modifier = Modifier.weight(1f)) { Text("К текущей дате") }
                IconButton(onClick = { scope.launch { pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(10000)) } }) {
                    Icon(Icons.Default.ChevronRight, "Следующий период")
                }
            }
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                val date = dateAt(base, page - 5000, weekly)
                SchedulePage(a, date, weekly, onSelect = { if (page == pager.settledPage) { a.day = it; selected = it } })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SchedulePage(a: MainActivity, date: LocalDate, weekly: Boolean, onSelect: (LocalDate) -> Unit) {
    val start = date.minusDays((date.dayOfWeek.value - 1).toLong())
    val days = if (weekly) (0..5).map { start.plusDays(it.toLong()) } else listOf(date)
    val rows = remember(date, weekly) { days.map { Data.rows(a, it) } }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var picked by remember(date) { mutableStateOf(date) }
    Column(Modifier.fillMaxSize()) {
        if (weekly) {
            val format = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"))
            Text(start.format(format) + " — " + start.plusDays(5).format(format),
                color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.align(Alignment.CenterHorizontally))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                days.forEachIndexed { index, d ->
                    FilterChip(selected = picked == d, onClick = {
                        picked = d; onSelect(d)
                        scope.launch { list.animateScrollToItem(index) }
                    }, label = { Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(listOf("Пн","Вт","Ср","Чт","Пт","Сб")[index], fontSize = 11.sp)
                        Text(d.dayOfMonth.toString())
                    } }, modifier = Modifier.weight(1f))
                }
            }
        }
        PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, modifier = Modifier.weight(1f)) {
            LazyColumn(state = list, modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
                items(days.size) { i ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(Data.date(days[i]), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                        val lessons = rows[i]
                        if (lessons == null || lessons.length() == 0) {
                            Text(if (lessons == null) "Нет подтверждённых данных" else "Нет занятий",
                                color = MaterialTheme.colorScheme.onBackground)
                        } else for (j in 0 until lessons.length()) {
                            val o = lessons.optJSONObject(j) ?: continue
                            val pair = o.optInt("pair")
                            Lesson(a, pair.toString() + " пара", Data.TIMES.getOrElse(pair - 1) { "" },
                                o.optString("title"), Data.lessonType(o.optString("type"), o.optString("title")),
                                Data.teacherLabel(o.optString("teacher")), o.optString("room"))
                        }
                    }
                }
                item { Text(Data.prefs(a).getString("status", "Нет загруженного расписания").orEmpty(),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable private fun Lesson(a: MainActivity, pair: String, time: String, title: String, type: String, teacher: String, room: String) {
    val p = a.getPreferences(0)
    val practice = type == "Практическое занятие" && p.getBoolean("highlightPractice", true)
    val credit = type in listOf("Зачёт", "Дифференцированный зачёт") && p.getBoolean("highlightCredit", true)
    val marked = practice || credit
    val accent = if (practice) a.resolvedPracticeAccent() else if (credit) a.resolvedCreditAccent() else a.accent
    val style = p.getInt("highlightStyle", 0)
    val strength = p.getInt("highlightStrength", 55).coerceIn(0,100)
    val dark = a.contrast(a.card) == -1
    val warm = practice && a.bagsu() && p.getInt("practiceColorCustom", 0) == 0
    val fill = when {
        !marked || style == 1 -> a.card
        warm -> a.tone(a.card, if (dark) 0xff39290f.toInt() else 0xfffff2d5.toInt(), (.45f + strength/160f).coerceAtMost(1f))
        else -> a.tone(a.card, accent, ((if (dark) .08f else .05f) + strength/100f * (if (dark) .28f else .18f)) * if (style == 2) 1.35f else 1f)
    }
    val background = Color(fill)
    val on = readable(background)
    val accentColor = Color(accent)
    val head = if (kotlin.math.abs(accentColor.luminance() - background.luminance()) > .18f) accentColor else on
    val border = if (marked && style != 2) BorderStroke((if (strength < 25) 1 else if (strength > 78) 3 else 2).dp,
        if (warm) Color(if (dark) 0xffffc247.toInt() else 0xffc18416.toInt()) else accentColor) else null
    Surface(color = background, contentColor = on, shape = RoundedCornerShape(22.dp), border = border, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(listOf(pair,time,type).filter { it.isNotBlank() }.joinToString(" · "), color = head, style = MaterialTheme.typography.labelLarge)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = if (p.getBoolean("fontClear",false)) FontWeight.SemiBold else FontWeight.Normal)
            if (teacher.isNotBlank()) Text(teacher, color = on.copy(alpha=.85f), style = MaterialTheme.typography.bodyMedium)
            if (room.isNotBlank()) Text("Аудитория $room", color = on, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable private fun Changes(a: MainActivity) {
    val p = Data.prefs(a)
    val history = remember { runCatching { JSONArray(p.getString("history","[]")) }.getOrElse { JSONArray() } }
    Column(frame(a)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { a.changesPage=false; a.pendingPageAnim=-1; a.show() }) { Icon(Icons.Default.ArrowBack,"Назад") }
            Text("Изменения", style=MaterialTheme.typography.headlineSmall, color=MaterialTheme.colorScheme.onBackground)
        }
        Text(if (a.busy) "Проверяем расписание…" else p.getString("status","Проверок пока нет").orEmpty(), color=MaterialTheme.colorScheme.onBackground)
        Button(onClick={a.sync()}, enabled=!a.busy, modifier=Modifier.fillMaxWidth()) { Text("Проверить сейчас") }
        if (a.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp), contentPadding=PaddingValues(vertical=12.dp)) {
            if (history.length()==0) item { Text("История пока пуста", color=MaterialTheme.colorScheme.onBackground) }
            items(history.length()) { i ->
                val o=history.optJSONObject(history.length()-1-i)
                if (o!=null) {
                    val before=o.optString("before"); val after=o.optString("after")
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            val date=runCatching { Data.date(LocalDate.parse(o.optString("date"))) }.getOrDefault(o.optString("date"))
                            Text(date+" · "+o.optInt("pair")+" пара", fontWeight=FontWeight.SemiBold)
                            Text(if(before.isEmpty()) "Добавлено" else if(after.isEmpty()) "Отменено" else "Изменено")
                            if(before.isNotEmpty()) Text("Было: $before")
                            if(after.isNotEmpty()) Text("Стало: $after")
                            Text(o.optString("time"), style=MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun Settings(a: MainActivity) {
    var revision by remember { mutableIntStateOf(0) }
    val p=a.getPreferences(0)
    val scroll=rememberScrollState()
    // Re-read the shared preference-backed Java theme after each edit.
    val currentRevision=revision
    key(currentRevision) {
        Theme(a) {
            val cs=MaterialTheme.colorScheme
            Column(frame(a)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick={a.editing=false; a.pendingPageAnim=-1; Widget.refresh(a); a.show()}) { Icon(Icons.Default.ArrowBack,"Назад") }
                    Text("Настройки", Modifier.weight(1f), style=MaterialTheme.typography.headlineSmall, color=cs.onBackground)
                    TextButton(onClick={AppUpdate.action(a)}) { Text("Версия") }
                }
                Column(Modifier.weight(1f).verticalScroll(scroll).padding(bottom=20.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("Предпросмотр · "+a.currentThemeSummary(), color=cs.onBackground)
                    Lesson(a,"2 пара","10:10–11:40","История управления","Лекция","Севастьянов С. А.","401Ц")
                    Lesson(a,"3 пара","12:30–14:00","Самоменеджмент","Практическое занятие","","")
                    Text("Тема", style=MaterialTheme.typography.titleLarge,color=cs.onBackground)
                    Choice(listOf("Система","Белая","Чёрная"),a.getThemeMode(p)){a.selectThemeMode(it);revision++}
                    Text("Стиль фона",style=MaterialTheme.typography.titleLarge,color=cs.onBackground)
                    Choice(listOf("В тон","Градиент","Мягкий","Чистый"),a.getBgStyle(p)){a.selectBgStyle(it);revision++}
                    Text("Готовые темы",style=MaterialTheme.typography.titleLarge,color=cs.onBackground)
                    a.paletteNames.forEachIndexed { index, name ->
                        FilterChip(selected=a.getPaletteMode(p)==MainActivity.PALETTE_PRESET && p.getInt("paletteChoice",0)==index,
                            onClick={a.selectPresetPalette(index);revision++}, label={Text(name)}, modifier=Modifier.fillMaxWidth())
                    }
                    Text("Цвета системы и обоев",style=MaterialTheme.typography.titleLarge,color=cs.onBackground)
                    Choice(listOf("Основной","Второй","Третий","Контраст"),if(a.getPaletteMode(p)==MainActivity.PALETTE_DYNAMIC)p.getInt("dynamicIndex",0) else -1){
                        a.selectDynamicPalette(it);revision++
                    }
                    Text("Выделение занятий",style=MaterialTheme.typography.titleLarge,color=cs.onBackground)
                    listOf("highlightPractice" to "Практические занятия","highlightCredit" to "Зачёты","fontClear" to "Чёткое начертание").forEach { (key,label) ->
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                            Text(label,Modifier.weight(1f),color=cs.onBackground)
                            Switch(checked=p.getBoolean(key,key!="fontClear"),onCheckedChange={p.edit().putBoolean(key,it).apply();Widget.refresh(a);revision++})
                        }
                    }
                    Choice(listOf("Рамка + фон","Рамка","Заливка"),p.getInt("highlightStyle",0)){p.edit().putInt("highlightStyle",it).apply();revision++}
                    OutlinedButton(onClick={a.composeAdvancedSettings=true;a.appearance()},modifier=Modifier.fillMaxWidth()) { Text("Расширенные настройки оформления") }
                    Button(onClick={AppUpdate.action(a)},modifier=Modifier.fillMaxWidth()) { Text(AppUpdate.label(a)) }
                    Text(AppUpdate.info(a),color=cs.onBackground,style=MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable private fun Choice(labels: List<String>, selected: Int, change: (Int) -> Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
        labels.chunked(2).forEachIndexed { row, values ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                values.forEachIndexed { i,label ->
                    val index=row*2+i
                    FilterChip(selected=selected==index,onClick={change(index)},label={Text(label)},modifier=Modifier.weight(1f))
                }
                if(values.size==1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
