package ru.bagsurb.schedule

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal object JuiceDesign {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    private val ru = Locale.forLanguageTag("ru")
    private val shortDate = DateTimeFormatter.ofPattern("d MMMM", ru)
    private val weekday = DateTimeFormatter.ofPattern("EEEE", ru)
    val names = listOf("Liquid Glass", "Expressive", "Editorial")
    private val shortDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")

    fun mode(a: MainActivity): Int = when (val saved = a.getPreferences(0).getInt("juiceMode", 1)) {
        in names.indices -> saved
        3 -> 1
        5 -> 2
        else -> 0
    }

    private data class Palette(
        val bg: Color, val surface: Color, val muted: Color, val ink: Color, val line: Color,
        val accent: Color, val alt: Color, val practice: Color, val credit: Color
    )

    private fun palette(a: MainActivity, colors: IntArray, draft: Pair<String, Int>? = null): Palette {
        val bg = Color(colors.first())
        val surface = Color(if (draft?.first == "surface") draft.second else a.card)
        val accent = Color(if (draft?.first == "accent") draft.second else a.accent)
        val secondary = Color(if (draft?.first == "secondaryAccent") draft.second else a.secondaryAccent)
        val ink = visible(Color(a.ink), bg)
        return Palette(bg, surface, visible(Color(a.muted), bg), ink, lerp(surface, visible(ink, surface), .14f),
            accent, secondary, Color(a.resolvedPracticeAccent()), Color(a.resolvedCreditAccent()))
    }

    private fun glass(mode: Int) = mode == 0
    private fun expressive(mode: Int) = mode == 1
    private fun editorial(mode: Int) = mode == 2
    private fun contrast(c: Color): Color = if (c.luminance() > .179f) Color(0xff111111) else Color.White
    private fun visible(x: Color, bg: Color): Color = Color(UiPreferences.readable(x.toArgb(), bg.toArgb(), 4.5))

    @Composable fun Settings(a: MainActivity, revision: Int, onChanged: () -> Unit) {
        var open by remember { mutableStateOf(false) }
        val press = rememberPressFeedback(a)
        OutlinedButton(onClick = { press(); open = true }, modifier = Modifier.fillMaxWidth()) {
            Text(names[mode(a)])
        }
        if (open) Chooser(a, revision, onChanged) { open = false }
    }

    @Composable private fun Chooser(a: MainActivity, revision: Int, onChanged: () -> Unit, close: () -> Unit) {
        var selected by remember(revision) { mutableIntStateOf(mode(a)) }
        val press = rememberPressFeedback(a)
        AlertDialog(
            onDismissRequest = close,
            title = { Text("Варианты дизайна") },
            text = {
                Column(Modifier.selectableGroup()) {
                    names.forEachIndexed { index, name ->
                        Row(Modifier.fillMaxWidth().selectable(selected == index, role = Role.RadioButton) {
                            press()
                            selected = index
                        }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected == index, onClick = null, modifier = Modifier.padding(end = 16.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    press()
                    a.getPreferences(0).edit().putInt("juiceMode", selected).apply()
                    close()
                    onChanged()
                }) { Text("Применить") }
            },
            dismissButton = { TextButton(onClick = { press(); close() }) { Text("Отмена") } }
        )
    }

    private fun Modifier.glassGlow(a: MainActivity, pal: Palette, mode: Int, draft: Pair<String, Int>? = null): Modifier {
        val p = a.getPreferences(0)
        if (!glass(mode) || a.getBgStyle(p) == MainActivity.BG_PURE) return this
        val percent = if (draft?.first == "backgroundSaturation") draft.second else p.getInt("backgroundSaturation", 100)
        val strength = percent.coerceIn(0, 100) / 100f
        return drawBehind {
            if (size.width <= 0f || size.height <= 0f) return@drawBehind
            drawRect(Brush.radialGradient(listOf(pal.accent.copy(alpha = .22f * strength), Color.Transparent),
                center = Offset(size.width * .85f, size.height * .23f), radius = size.width * .75f))
            drawRect(Brush.radialGradient(listOf(pal.alt.copy(alpha = .18f * strength), Color.Transparent),
                center = Offset(size.width * .15f, size.height * .68f), radius = size.width * .8f))
        }
    }

    private data class Lesson(val pair:Int,val title:String,val type:String,val teacher:String,val room:String,val time:String) {
        val start get()=time.substringBefore("–").trim()
        val end get()=time.substringAfter("–","").trim()
        val shortType get()=when(type) {
            "Практическое занятие"->"Практика"
            "Дифференцированный зачёт"->"Диф. зачёт"
            else->type
        }
    }
    private fun lessons(a: MainActivity,d: LocalDate): List<Lesson>? {
        val arr=Data.rows(a,d) ?: return null
        return (0 until arr.length()).mapNotNull{arr.optJSONObject(it)}.map { o ->
            val pair=o.optInt("pair")
            Lesson(pair,o.optString("title"),Data.lessonType(o.optString("type"),o.optString("title")),
                Data.teacherName(o.optString("teacher")),o.optString("room"),Data.TIMES.getOrElse(pair-1){""})
        }.sortedBy{it.pair}
    }
    private fun minutes(t:String):Int?=runCatching{LocalTime.parse(t).let{it.hour*60+it.minute}}.getOrNull()
    private fun dateAt(base:LocalDate,offset:Int,weekly:Boolean):LocalDate {
        if(weekly)return MainActivity.studyDay(base.plusWeeks(offset.toLong()))
        val monday=base.minusDays((base.dayOfWeek.value-1).toLong())
        val n=base.dayOfWeek.value-1+offset
        return monday.plusWeeks(Math.floorDiv(n,6).toLong()).plusDays(Math.floorMod(n,6).toLong())
    }
    private fun cap(s:String)=s.replaceFirstChar{if(it.isLowerCase())it.titlecase(ru) else it.toString()}

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable fun Schedule(a: MainActivity, revision: Int) {
        ScheduleFont.Content(a) { ScheduleContent(a, revision) }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun ScheduleContent(a: MainActivity, revision: Int) {
        val mode = mode(a)
        val colors = previewGradientColors(a)
        val pal = palette(a, colors)
        val font = LocalTextStyle.current.fontFamily
        val press = rememberPressFeedback(a)
        val density=LocalDensity.current
        var weekly by rememberSaveable { mutableStateOf(a.week) }
        var selected by remember { mutableStateOf(MainActivity.studyDay(a.day)) }
        var choose by remember { mutableStateOf(false) }
        var detail by remember { mutableStateOf<Lesson?>(null) }
        var now by remember { mutableStateOf(ZonedDateTime.now(zone)) }
        LaunchedEffect(Unit) { while(true){now=ZonedDateTime.now(zone);delay(15000)} }
        val unread=Data.prefs(a).getInt("unread",0)
        val available=AppUpdate.available(a)
        Box(Modifier.fillMaxSize().scheduleGradient(a, colors).glassGlow(a, pal, mode)) {
            val left=with(density){a.insetLeft.toDp()}+16.dp
            val right=with(density){a.insetRight.toDp()}+16.dp
            val horizontal=Modifier.padding(start=left,end=right)
            Column(Modifier.fillMaxSize().padding(top=with(density){a.insetTop.toDp()}+6.dp,
                bottom=with(density){a.insetBottom.toDp()}+6.dp)) {
                key(weekly) {
                    val base=LocalDate.parse(rememberSaveable{selected.toString()})
                    val pager=rememberPagerState(initialPage=5000){10001}
                    val scope=rememberCoroutineScope()
                    LaunchedEffect(pager.settledPage){
                        selected=dateAt(base,pager.settledPage-5000,weekly);a.day=selected
                    }
                    val displayDate=dateAt(base,pager.currentPage-5000,weekly)
                    val monday=displayDate.minusDays((displayDate.dayOfWeek.value-1).toLong())
                    var weekPicked by remember(pager.currentPage){mutableStateOf(displayDate)}
                    var weekScrollRequest by remember(pager.currentPage){mutableIntStateOf(0)}
                Row(Modifier.fillMaxWidth().then(horizontal),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("БАГСУ  /  ОГБ-21-3",fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=pal.muted)
                        if(mode==1 && !weekly) {
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                Text(displayDate.dayOfMonth.toString(),fontSize=50.sp,fontWeight=FontWeight.Bold,color=pal.ink,lineHeight=52.sp)
                                Column {
                                    Text(cap(displayDate.format(shortDate).substringAfter(' ')),fontSize=17.sp,fontWeight=FontWeight.Bold,color=pal.ink)
                                    Text(cap(displayDate.format(weekday)),fontSize=12.sp,color=pal.muted)
                                }
                            }
                        } else {
                            if (!weekly) Text(cap(Data.date(displayDate)), fontSize = 12.sp, color = pal.muted)
                            Text(if (weekly) "Неделя" else if (editorial(mode)) "День" else "Расписание",
                                fontSize = if (editorial(mode)) 32.sp else 30.sp,
                                fontWeight = if (editorial(mode)) FontWeight.Medium else FontWeight.Bold, color = pal.ink)
                        }
                    }
                    IconButton(onClick={press(); choose=true}) { Icon(Icons.Default.Palette,"Варианты дизайна",tint=pal.ink) }
                    IconButton(onClick={press(); a.sync()},enabled=!a.busy) { Icon(Icons.Default.Refresh,"Обновить расписание",tint=pal.ink) }
                }
                Box(Modifier.fillMaxWidth().then(horizontal).height(8.dp),contentAlignment=Alignment.Center) {
                    if(a.busy) LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp),color=pal.accent)
                }
                    Row(Modifier.fillMaxWidth().then(horizontal),verticalAlignment=Alignment.CenterVertically) {
                        IconButton(onClick={press(); scope.launch{pager.animateScrollToPage((pager.currentPage-1).coerceAtLeast(0), animationSpec = tween(UiPreferences.motion(a)))}}){
                            Icon(Icons.Default.ChevronLeft,"Предыдущий период",tint=pal.ink)
                        }
                        TextButton(onClick={
                            press()
                            val today=MainActivity.studyDay(Data.today())
                            val baseMonday=base.minusDays((base.dayOfWeek.value-1).toLong())
                            val todayMonday=today.minusDays((today.dayOfWeek.value-1).toLong())
                            val weeks=java.time.temporal.ChronoUnit.WEEKS.between(baseMonday,todayMonday)
                            val shift=if(weekly) weeks else weeks*6+today.dayOfWeek.value-base.dayOfWeek.value
                            scope.launch { pager.animateScrollToPage((5000L+shift).coerceIn(0L,10000L).toInt(), animationSpec = tween(UiPreferences.motion(a))) }
                        },modifier=Modifier.weight(1f)){
                            Text(if(weekly) monday.format(shortDate)+" — "+monday.plusDays(5).format(shortDate) else "К сегодняшнему дню",
                                color=pal.ink,fontSize=13.sp,textAlign=TextAlign.Center,fontFamily=font)
                        }
                        IconButton(onClick={press(); scope.launch{pager.animateScrollToPage((pager.currentPage+1).coerceAtMost(10000), animationSpec = tween(UiPreferences.motion(a)))}}){
                            Icon(Icons.Default.ChevronRight,"Следующий период",tint=pal.ink)
                        }
                    }
                    Box(Modifier.fillMaxWidth().then(horizontal)) {
                        DayStrip(a,mode,pal,monday,if(weekly) weekPicked else displayDate){d->
                            if(weekly) {
                                weekPicked=d
                                selected=d
                                a.day=d
                                weekScrollRequest++
                            } else {
                                scope.launch{
                                    val shift=d.dayOfWeek.value-displayDate.dayOfWeek.value
                                    pager.animateScrollToPage((pager.currentPage+shift).coerceIn(0,10000), animationSpec = tween(UiPreferences.motion(a)))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalPager(state=pager,modifier=Modifier.weight(1f).fillMaxWidth().clipToBounds(),beyondViewportPageCount=1){page->
                        val d=dateAt(base,page-5000,weekly)
                        Box(Modifier.fillMaxSize().then(horizontal)) {
                            DayPage(a,mode,pal,d,weekly,now,revision,
                                if(page==pager.currentPage && weekly) weekPicked else d,
                                if(page==pager.currentPage && weekly) weekScrollRequest else 0,
                                {detail=it})
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                val shape=RoundedCornerShape(20.dp)
                Row(Modifier.fillMaxWidth().then(horizontal).clip(shape).background(pal.surface.copy(alpha=if(glass(mode)) .85f else 1f))
                    .padding(4.dp),verticalAlignment=Alignment.CenterVertically){
                    NavItem(a,"День",Icons.Default.Today,!weekly,pal,Modifier.weight(1f)){
                        if(weekly){weekly=false;a.week=false}
                    }
                    NavItem(a,"Неделя",Icons.Default.DateRange,weekly,pal,Modifier.weight(1f)){
                        if(!weekly){weekly=true;a.week=true}
                    }
                    NavItem(a,"Изменения",Icons.Default.History,false,pal,Modifier.weight(1f),if(unread>0)unread.coerceAtMost(99).toString() else null){
                        a.changesPage=true;a.pendingPageAnim=1;a.showChanges()
                    }
                    NavItem(a,"Настройки",Icons.Default.Settings,false,pal,Modifier.weight(1f),if(available)"!" else null){
                        a.savedAppearanceScrollY=0;a.pendingPageAnim=1;a.appearance()
                    }
                }
            }
        }
        if (choose) Chooser(a, revision, ComposeUi::bumpRevision) { choose = false }
        detail?.let{l->
            ModalBottomSheet(onDismissRequest={detail=null},containerColor=pal.surface,contentColor=visible(pal.ink,pal.surface)){
                Column(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    val prefs = a.getPreferences(0)
                    val lessonLabel = if (l.type.isNotBlank() && prefs.getBoolean("showLessonType", true))
                        "${l.pair} пара · ${l.type}" else "${l.pair} пара"
                    Text(lessonLabel, color = visible(pal.accent, pal.surface), fontSize = 14.sp, fontFamily = font)
                    Text(l.title, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = font)
                    Text("Время", fontSize = 12.sp, color = visible(pal.muted, pal.surface), fontFamily = font)
                    Text(l.time.ifBlank { "Не указано" }, fontSize = 18.sp, fontFamily = font)
                    Text("Аудитория", fontSize = 12.sp, color = visible(pal.muted, pal.surface), fontFamily = font)
                    Text(l.room.ifBlank { "Не указана" }, fontFamily = font)
                    if (prefs.getBoolean("showTeacher", true)) {
                        Text("Преподаватель", fontSize = 12.sp, color = visible(pal.muted, pal.surface), fontFamily = font)
                        Text(l.teacher.ifBlank { "Не указан" }, fontFamily = font)
                    }
                    Button(onClick={press(); detail=null},modifier=Modifier.fillMaxWidth()){Text("Закрыть", fontFamily = font)}
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    @Composable private fun Modifier.juicePress(a: MainActivity, click: () -> Unit): Modifier {
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        val press = rememberPressFeedback(a)
        val motion = UiPreferences.motion(a)
        val scale by animateFloatAsState(if(pressed && motion>0) .97f else 1f,
            animationSpec=if(motion==0)tween(0) else spring(dampingRatio=.7f,stiffness=if(motion<200)800f else 500f),label="press")
        return this.graphicsLayer { scaleX=scale;scaleY=scale }.clickable(interactionSource=source,indication=null) {
            press()
            click()
        }
    }

    @Composable private fun NavItem(a:MainActivity,label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,active:Boolean,pal:Palette,
                                    modifier:Modifier,badge:String?=null,click:()->Unit) {
        val motion=UiPreferences.motion(a)
        val bg by animateColorAsState(if(active)pal.accent.copy(alpha=.16f) else Color.Transparent,tween(motion),label="navBg")
        val fg by animateColorAsState(if(active)visible(pal.accent,pal.surface) else visible(pal.ink,pal.surface),tween(motion),label="navFg")
        Column(modifier.clip(RoundedCornerShape(16.dp)).background(bg).juicePress(a,click)
            .defaultMinSize(minHeight=46.dp).padding(horizontal=2.dp,vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.Center){
            Box {
                Icon(icon,null,tint=fg,modifier=Modifier.size(20.dp))
                if(badge!=null) Badge(Modifier.align(Alignment.TopEnd).offset(x=8.dp,y=(-5).dp)){Text(badge,fontSize=9.sp)}
            }
            Text(label,color=fg,fontSize=11.sp,fontWeight=if(active)FontWeight.Bold else FontWeight.Medium,maxLines=1)
        }
    }
    @Composable private fun DayStrip(a:MainActivity,mode:Int,pal:Palette,monday:LocalDate,selected:LocalDate,pick:(LocalDate)->Unit){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            for(i in 0..5){
                val d=monday.plusDays(i.toLong());val sel=d==selected
                val shape=if(editorial(mode))RoundedCornerShape(8.dp) else if(mode==1)RoundedCornerShape(22.dp,10.dp,22.dp,22.dp) else RoundedCornerShape(16.dp)
                val targetBg=if(sel && !editorial(mode))pal.ink else if(editorial(mode))Color.Transparent else pal.surface.copy(alpha=if(glass(mode)).8f else 1f)
                val bg by animateColorAsState(targetBg,tween(UiPreferences.motion(a)),label="dayBg")
                val fg by animateColorAsState(
                    if (sel && !editorial(mode)) contrast(targetBg) else visible(pal.ink, if (editorial(mode)) pal.bg else pal.surface),
                    tween(UiPreferences.motion(a)), label = "dayFg"
                )
                val stroke by animateColorAsState(if(sel)pal.ink else pal.line,tween(UiPreferences.motion(a)),label="dayStroke")
                Column(Modifier.weight(1f).clip(shape).background(bg).then(if(editorial(mode)||glass(mode))Modifier.border(1.dp,stroke,shape) else Modifier)
                    .juicePress(a){pick(d)}.defaultMinSize(minHeight=54.dp).padding(vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    Text(shortDays[i],fontSize=11.sp,color=fg.copy(alpha=.85f))
                    Text(d.dayOfMonth.toString(),fontSize=17.sp,fontWeight=FontWeight.Bold,color=fg)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun DayPage(a:MainActivity,mode:Int,pal:Palette,d:LocalDate,weekly:Boolean,now:ZonedDateTime,revision:Int,
                                    picked:LocalDate,scrollRequest:Int,detail:(Lesson)->Unit) {
        val monday=d.minusDays((d.dayOfWeek.value-1).toLong())
        val days=if(weekly)(0..5).map{monday.plusDays(it.toLong())} else listOf(d)
        val scroll=rememberScrollState()
        val offsets=remember(d,weekly){mutableStateListOf(*Array(days.size){0})}
        LaunchedEffect(picked,scrollRequest) {
            if(weekly && scrollRequest>0) {
                val index=days.indexOf(picked)
                if(index>=0) scroll.animateScrollTo(offsets[index].coerceAtLeast(0))
            }
        }
        val snapshot=Data.prefs(a).getString("data","{}")
        val data=remember(d,weekly,snapshot,revision){days.map{lessons(a,it)}}
        Column(Modifier.fillMaxSize()){
            val pullState=rememberPullToRefreshState()
            PullToRefreshBox(isRefreshing=a.busy,onRefresh={a.sync()},state=pullState,
                indicator={
                    PullRefreshPill(pullState.distanceFraction,a.busy,pal.surface,visible(pal.ink,pal.surface),Modifier.align(Alignment.TopCenter))
                },modifier=Modifier.weight(1f).fillMaxSize()){
                Column(Modifier.fillMaxSize().padding(top=pullRefreshSpace(pullState.distanceFraction,a.busy))
                    .verticalFadingEdges(14.dp).verticalScroll(scroll).padding(top=16.dp,bottom=20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                    days.forEachIndexed{i,day->
                        Column(Modifier.fillMaxWidth().onGloballyPositioned{offsets[i]=it.positionInParent().y.roundToInt()},
                            verticalArrangement=Arrangement.spacedBy(10.dp)){
                            if(weekly) Text(cap(Data.date(day)),fontSize=22.sp,fontWeight=FontWeight.Bold,color=pal.ink)
                            val list=data[i]
                            if(list==null || list.isEmpty()){
                                Surface(color=pal.surface,shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()){
                                    Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                                        Text(if(list==null)"Нет подтверждённых данных" else "Нет занятий",fontSize=21.sp,fontWeight=FontWeight.Bold,color=visible(pal.ink,pal.surface))
                                        if(list==null)Text("Проверьте обновления расписания.",color=visible(pal.muted,pal.surface),fontSize=14.sp)
                                    }
                                }
                            }else{
                                DayLessons(a,mode,pal,day,list,now,weekly,detail)
                            }
                        }
                    }
                    Text(if(a.busy)"Обновление…" else SyncStatus.display(a),
                        color=visible(pal.muted,pal.bg),fontSize=12.sp,modifier=Modifier.padding(bottom=16.dp))
                }
            }
        }
    }

    @Composable private fun DayLessons(a:MainActivity,mode:Int,pal:Palette,day:LocalDate,list:List<Lesson>,now:ZonedDateTime,
                                       weekly:Boolean,detail:(Lesson)->Unit){
        val ordered = list.sortedWith(compareBy<Lesson> { minutes(it.start) ?: Int.MAX_VALUE }.thenBy { it.pair })
        val today = now.toLocalDate()
        val isToday = day == today
        val minute = now.hour * 60 + now.minute
        val prefs = a.getPreferences(0)
        val past = if (isToday) prefs.getInt("pastLessons", 0) else 0
        val upcoming = if (isToday) ordered.indexOfFirst { (minutes(it.start) ?: Int.MIN_VALUE) > minute } else -1
        var shownCount = 0

        ordered.forEachIndexed { index, lesson ->
            val start = minutes(lesson.start)
            val end = minutes(lesson.end)
            val validTime = start != null && end != null && end > start
            val completed = isToday && validTime && minute >= end!!
            if (completed && past == 2) return@forEachIndexed
            shownCount++
            val active = isToday && validTime && minute >= start!! && minute < end!!
            val state = when {
                active -> "Сейчас"
                completed -> "Завершена"
                index == upcoming -> "Следующая"
                isToday && validTime && minute < start!! -> "Позже"
                else -> ""
            }
            val progress = if (active) (minute - start!!).toFloat() / (end!! - start) else null
            val countdown = if (prefs.getBoolean("lessonCountdown", false) && isToday && validTime) {
                when {
                    active -> "До конца: ${end!! - minute} мин"
                    minute < start!! -> "До начала: ${start - minute} мин"
                    else -> ""
                }
            } else ""
            Box(Modifier.fillMaxWidth().graphicsLayer { alpha = if (completed && past == 1) .55f else 1f }) {
                Tile(a, mode, pal, lesson, hero = !weekly && !editorial(mode) && active,
                    state = state, progress = progress, countdown = countdown, click = { detail(lesson) })
            }
        }
        if (shownCount == 0) {
            Surface(color = pal.surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text("На сегодня пары завершены", color = visible(pal.ink, pal.surface),
                    modifier = Modifier.padding(18.dp), fontWeight = FontWeight.SemiBold)
            }
        }
    }

    private data class Highlight(val color:Color,val marked:Boolean,val style:Int,val strength:Int)
    private fun highlight(a:MainActivity,pal:Palette,l:Lesson,draft:Pair<String,Int>?):Highlight {
        val p=a.getPreferences(0)
        val practice=l.type=="Практическое занятие"&&p.getBoolean("highlightPractice",true)
        val credit=l.type in listOf("Зачёт","Дифференцированный зачёт")&&p.getBoolean("highlightCredit",true)
        val key = if (practice) "practiceColorCustom" else if (credit) "creditColorCustom" else null
        val custom = if (key == null) 0 else if (draft?.first == key) draft.second else p.getInt(key, 0)
        val color = if (custom != 0) Color(custom) else if (practice) pal.practice else if (credit) pal.credit else pal.accent
        val strength = if (draft?.first == "highlightStrength") draft.second else p.getInt("highlightStrength", 55)
        return Highlight(color, practice || credit, p.getInt("highlightStyle", 0), strength.coerceIn(0, 100))
    }
    @Composable private fun Tile(
        a: MainActivity, mode: Int, pal: Palette, l: Lesson, hero: Boolean, state: String,
        progress: Float?, countdown: String = "", draft: Pair<String, Int>? = null,
        compact: Boolean = false, click: (() -> Unit)? = null
    ) {
        val h = highlight(a, pal, l, draft)
        val scale = UiPreferences.density(a) * if (compact) .72f else 1f
        val p = a.getPreferences(0)
        val shortType = if (p.getBoolean("showLessonType", true)) l.shortType else ""
        val teacher = if (p.getBoolean("showTeacher", true)) l.teacher else ""
        val bold = if (ScheduleFont.selection(a) == 3) FontWeight.Bold else FontWeight.SemiBold
        val interaction = if (click == null) Modifier else Modifier.juicePress(a, click)
        val opacity = UiPreferences.cardOpacity(a, draft)
        val isEd=editorial(mode)
        val isGlass=glass(mode)
        val shape=when{
            isEd->RoundedCornerShape(8.dp)
            expressive(mode)&&hero->RoundedCornerShape(28.dp,28.dp,10.dp,28.dp)
            expressive(mode)->RoundedCornerShape(24.dp,10.dp,24.dp,24.dp)
            else->RoundedCornerShape(if(hero)24.dp else 20.dp)
        }
        val base=when {
            hero&&expressive(mode)&&!h.marked->pal.accent
            isEd->pal.bg
            else->pal.surface
        }
        val bg=if(h.marked&&h.style!=1)lerp(base,h.color,.07f+h.strength/100f*.28f)else base
        val translucent = isGlass || a.getBgStyle(p) == MainActivity.BG_GRADIENT
        val effectiveBg = if (translucent) lerp(pal.bg, bg, opacity) else bg
        val fg = visible(pal.ink, effectiveBg)
        val muted = visible(pal.muted, effectiveBg)
        val head = visible(h.color, effectiveBg)
        val roomColor = visible(pal.alt, effectiveBg)
        val border=if(h.marked&&h.style!=2)BorderStroke((if(h.strength>78)3 else if(h.strength<25)1 else 2).dp,h.color)
            else if(isGlass)BorderStroke(1.dp,pal.ink.copy(alpha=.18f)) else if(!isEd&&!hero)BorderStroke(1.dp,pal.line) else null
        if(isEd) {
            Column {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(shape)
                    .background(if (h.marked && h.style != 1) bg.copy(alpha = if (translucent) opacity else 1f) else Color.Transparent)
                    .then(if(border!=null)Modifier.border(border,shape)else Modifier).then(interaction).padding(vertical=(12*scale).dp,horizontal=(6*scale).dp),
                    horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    Column(Modifier.widthIn(max=94.dp)){
                        Text(l.time,fontSize=(12*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false)
                    }
                    if(mode==2)Box(Modifier.width(8.dp).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if(h.marked||state=="Сейчас")h.color else pal.line))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        Text(listOf("${l.pair} пара",shortType).filter{it.isNotBlank()}.joinToString(" · "),fontSize=(11*scale).sp,color=head,fontWeight=FontWeight.Medium)
                        if(state.isNotBlank()) StateLabel(a,state,head,effectiveBg,false,draft,compact)
                        Text(l.title,fontSize=((if(state.startsWith("Сейчас"))24 else 19)*scale).sp,fontWeight=bold,color=fg)
                        LessonMeta(l.room, teacher, roomColor, muted, scale, compact)
                        if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,h.color,pal.line)
                    }
                }
                HorizontalDivider(color=pal.line)
            }
            return
        }
        if(isGlass&&!hero) {
            val glassBrush = Brush.linearGradient(listOf(lerp(bg, pal.ink, .05f).copy(alpha = opacity), bg.copy(alpha = opacity * .85f)))
            Row(Modifier.fillMaxWidth().clip(shape).background(glassBrush)
                .then(if(border!=null)Modifier.border(border,shape)else Modifier).then(interaction)
                .padding(horizontal=(14*scale).dp,vertical=(14*scale).dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Box(Modifier.width(4.dp).height((42 * scale).dp).clip(RoundedCornerShape(8.dp)).background(h.color))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text(l.time,fontSize=(13*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false)
                    Text("${l.pair} пара"+if(shortType.isNotBlank())" · ${shortType}"else "",fontSize=(11*scale).sp,color=head)
                    Text(l.title,fontSize=(16*scale).sp,fontWeight=bold,color=fg)
                    LessonMeta(l.room, teacher, roomColor, muted, scale, compact)
                    if(state.isNotBlank()) StateLabel(a,state,head,effectiveBg,false,draft,compact)
                    if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,h.color,pal.line)
                }
                // Time is shown above the lesson title.
            }
            return
        }
        val edge = when {
            isGlass -> lerp(bg, pal.ink, .06f)
            hero && expressive(mode) -> lerp(bg, pal.alt, .24f)
            else -> bg
        }
        val alpha = if (translucent) opacity else 1f
        val background = Brush.linearGradient(listOf(edge.copy(alpha = alpha), bg.copy(alpha = alpha)))
        Box(Modifier.fillMaxWidth().clip(shape).background(background).then(if(border!=null)Modifier.border(border,shape)else Modifier)
            .then(interaction)){
            Column(Modifier.fillMaxWidth()
                .padding(((if(hero)20 else 16)*scale).dp),
                verticalArrangement=Arrangement.spacedBy(if (compact) 2.dp else if(hero)10.dp else 6.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    if(state.isNotBlank()) StateLabel(a,state,fg,effectiveBg,true,draft,compact)
                    Text(l.time,fontSize=(13*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false,
                        modifier=Modifier.weight(1f),textAlign=if(state.isNotBlank())TextAlign.End else TextAlign.Start)
                }
                Text("${l.pair} пара"+if(shortType.isNotBlank())" · ${shortType}"else "",fontSize=(11*scale).sp,fontWeight=FontWeight.Medium,color=if(hero&&expressive(mode))fg else head)
                Text(l.title,fontSize=((if(hero)26 else 19)*scale).sp,fontWeight=bold,color=fg)
                LessonMeta(l.room, teacher, roomColor, muted, scale, compact)
                if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,fg,fg.copy(alpha=.15f))
            }
        }
    }

    @Composable private fun LessonMeta(
        room: String, teacher: String, roomColor: Color, muted: Color, scale: Float, compact: Boolean
    ) {
        val size = (13 * scale).sp
        if (compact) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (room.isNotBlank()) Text("Ауд. $room", color = roomColor, fontSize = size)
                if (teacher.isNotBlank()) Text(teacher, color = muted, fontSize = size,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            if (room.isNotBlank()) Text("Ауд. $room", color = roomColor, fontSize = size)
            if (teacher.isNotBlank()) Text(teacher, color = muted, fontSize = size)
        }
    }

    @Composable private fun StateLabel(
        a: MainActivity, state: String, ink: Color, background: Color, pill: Boolean,
        draft: Pair<String, Int>?, compact: Boolean
    ) {
        val mode = a.getPreferences(0).getInt("liveIndicatorMode", 2).coerceIn(0, 2)
        val showIndicator = state == "Сейчас" && mode != 0
        val color = Color(if (draft?.first == "liveIndicatorColor") draft.second else UiPreferences.liveColor(a))
        val labelColor = if (showIndicator) visible(color, background) else ink
        Row(
            Modifier.then(if (pill) Modifier.clip(RoundedCornerShape(20.dp)).background(labelColor.copy(alpha = .10f))
                .padding(horizontal = 8.dp, vertical = if (compact) 2.dp else 5.dp) else Modifier),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showIndicator) {
                val pulse = if (mode == 2 && UiPreferences.motion(a) > 0) {
                    val animation = rememberInfiniteTransition(label = "live")
                    val value by animation.animateFloat(.3f, 1f,
                        infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "liveGlow")
                    value
                } else 1f
                Canvas(Modifier.size(13.dp)) {
                    drawCircle(color.copy(alpha = .20f * pulse), radius = size.minDimension / 2f)
                    drawCircle(color.copy(alpha = .42f * pulse), radius = size.minDimension * .38f)
                    drawCircle(color, radius = size.minDimension * .25f)
                }
            }
            Text(state, fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.Bold, color = labelColor)
        }
    }

    @Composable private fun Progress(value:Float,ink:Color,track:Color) {
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)).background(track)){
            Box(Modifier.fillMaxWidth(value.coerceIn(0f,1f)).fillMaxHeight().background(ink))
        }
    }

    @Suppress("UNUSED_PARAMETER")
    @Composable fun AutoPreview(
        a: MainActivity, revision: Int, draft: Pair<String, Int>?,
        modifier: Modifier = Modifier, compact: Boolean = false
    ) {
        val mode = mode(a)
        val p = a.getPreferences(0)
        val colors = previewGradientColors(a, draft)
        val pal = palette(a, colors, draft)
        val angle = if (draft?.first == "gradientAngle") draft.second else a.getGradientDegrees(p)
        val weekly = p.getBoolean("startWeek", false)
        val past = p.getInt("pastLessons", 0)
        val countdown = p.getBoolean("lessonCountdown", false)
        val samples = listOf(
            Lesson(1, "История управления", "Лекция", "Иванов И. И.", "401Ц", "08:30–10:00"),
            Lesson(2, "Самоменеджмент", "Практическое занятие", "Петрова А. С.", "407", "10:10–11:40"),
            Lesson(3, "Философия", "Зачёт", "Сидоров В. П.", "413", "12:30–14:00")
        )
        val indices = when {
            draft?.first == "creditColorCustom" -> listOf(2)
            compact -> listOf(1)
            else -> samples.indices.toList()
        }
        ScheduleFont.Content(a, compact = true) {
            Column(
                modifier.clip(RoundedCornerShape(16.dp)).scheduleGradient(a, colors, angle)
                    .glassGlow(a, pal, mode, draft).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy((5 * UiPreferences.density(a)).dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (weekly) "Неделя · Предпросмотр" else "День · Предпросмотр",
                        color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(names[mode], color = visible(pal.accent, pal.bg), fontSize = 11.sp)
                }
                if (weekly && !compact) Text("Пн", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                indices.forEach { index ->
                    if (index == 0 && past == 2) return@forEach
                    if (weekly && index == 2 && !compact) {
                        Text("Вт", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    val state = when (index) {
                        0 -> "Завершена"
                        1 -> "Сейчас"
                        else -> if (weekly) "" else "Следующая"
                    }
                    Box(Modifier.fillMaxWidth().graphicsLayer { alpha = if (index == 0 && past == 1) .55f else 1f }) {
                        Tile(a, mode, pal, samples[index], hero = index == 1 && !weekly,
                            state = state, progress = if (index == 1) .48f else null,
                            countdown = if (index == 1 && countdown) "До конца: 35 мин" else "",
                            draft = draft, compact = true)
                    }
                }
            }
        }
    }
}
