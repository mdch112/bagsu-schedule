package ru.bagsurb.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import kotlinx.coroutines.flow.first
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

/**
 * Native schedule concepts adapted from both supplied Juice prototypes.
 * No demo schedule, synthetic status bar, WebView or placeholder navigation.
 */
internal object JuiceDesign {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    private val ru = Locale.forLanguageTag("ru")
    private val shortDate = DateTimeFormatter.ofPattern("d MMMM", ru)
    private val weekday = DateTimeFormatter.ofPattern("EEEE", ru)
    private const val MATERIAL = 7
    private val names = listOf("Liquid Glass", "Expressive", "Editorial", "Expressive", "Liquid Glass", "Editorial", "Исходный Compose", "БАГСУ · Material 3")
    private val shortDays = listOf("Пн","Вт","Ср","Чт","Пт","Сб")
    @Suppress("UNUSED_PARAMETER")
    fun mode(a: MainActivity, revision: Int): Int = a.getPreferences(0).getInt("juiceMode",MATERIAL).coerceIn(0,MATERIAL)
    private fun reference(a: MainActivity): Boolean = a.getPreferences(0).getBoolean("juiceReferenceColors",true)

    private data class Palette(val bg: Color, val surface: Color, val muted: Color, val ink: Color,
        val line: Color, val accent: Color, val alt: Color, val practice: Color, val credit: Color,
        val ref: Boolean, val dark: Boolean)
    private fun palette(a: MainActivity, mode: Int): Palette {
        val dark = a.isDarkTheme(a.getPreferences(0))
        val ref = reference(a)
        if (!ref) return Palette(Color(a.bg),Color(a.card),Color(a.muted),Color(a.ink),
            lerp(Color(a.card),Color(a.ink),.14f),Color(a.accent),Color(a.secondaryAccent),
            Color(a.resolvedPracticeAccent()),Color(a.resolvedCreditAccent()),false,dark)
        if (mode == MATERIAL) {
            return if (dark) Palette(
                Color(0xff14151d), Color(0xff22242f), Color(0xffb7bacb), Color(0xfff2f2fa),
                Color(0xff393c4b), Color(0xffb9c5ff), Color(0xffc7b9ff), Color(0xff85dfca),
                Color(0xffffc38e), true, true
            ) else Palette(
                Color(0xfff7f8ff), Color(0xffeceefa), Color(0xff535668), Color(0xff171924),
                Color(0xffced1de), Color(0xff4359a6), Color(0xff5d4895), Color(0xff146953),
                Color(0xff934b15), true, false
            )
        }
        return if (mode <= 2) {
            if (dark) Palette(Color(0xff141613),Color(0xff242a27),Color(0xffa4ada5),Color(0xffe5e6dd),
                Color(0xff414943),Color(0xff63b6a4),Color(0xff73a265),Color(0xffd0ad60),Color(0xff8fc681),true,true)
            else Palette(Color(0xfff3f4ee),Color(0xffffffff),Color(0xff5c625a),Color(0xff141613),
                Color(0xffd8dcd1),Color(0xff348a78),Color(0xff4e7e41),Color(0xff8f702d),Color(0xff4e7e41),true,false)
        } else {
            if (dark) Palette(Color(0xff151516),Color(0xff242426),Color(0xffb0b0b4),Color(0xfffafafa),
                Color(0xff414145),Color(0xffff9965),Color(0xffb9ddc6),Color(0xffffc247),Color(0xff6ee79c),true,true)
            else Palette(Color.White,Color(0xfff7f7f7),Color(0xff666666),Color(0xff111111),
                Color(0xffeeeeee),Color(0xffff9965),Color(0xffb9ddc6),Color(0xff9a6200),Color(0xff3b6a48),true,false)
        }
    }
    private fun glass(mode: Int) = mode == 0 || mode == 4
    private fun expressive(mode: Int) = mode == 1 || mode == 3
    private fun editorial(mode: Int) = mode == 2 || mode == 5
    private fun contrast(c: Color): Color = if (c.luminance() > .179f) Color(0xff111111) else Color.White
    private fun ratio(x: Color,y: Color): Float = (max(x.luminance(),y.luminance())+.05f)/(min(x.luminance(),y.luminance())+.05f)
    private fun visible(x: Color,bg: Color): Color = Color(UiPreferences.readable(x.toArgb(),bg.toArgb(),4.5))

    @Composable fun settingsScheme(a: MainActivity, revision: Int): ColorScheme {
        val scheme = MaterialTheme.colorScheme
        if (mode(a, revision) != MATERIAL || !reference(a)) return scheme
        val pal = palette(a, MATERIAL)
        return scheme.copy(background = pal.bg, surface = pal.surface, onSurface = pal.ink,
            onBackground = pal.ink, onSurfaceVariant = pal.muted, primary = pal.accent,
            onPrimary = contrast(pal.accent), surfaceVariant = pal.line, secondary = pal.practice)
    }

    @Composable fun Settings(a: MainActivity, revision: Int, showPreview: () -> Unit) {
        var open by remember { mutableStateOf(false) }
        val mode = mode(a, revision)
        val pal = palette(a, mode)
        val fill = lerp(pal.surface, pal.accent, .11f)
        val accent = visible(pal.accent, fill)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(fill).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Дизайн расписания", fontSize = 13.sp, color = accent)
                    Text(if (mode >= 6) names[mode] else "Juice ${if(mode<3) 1 else 2} · ${names[mode]}",
                        fontSize = 19.sp, fontWeight = FontWeight.Bold, color = visible(pal.ink, fill))
                }
                listOf(pal.accent, pal.practice, pal.credit).forEach {
                    Spacer(Modifier.size(22.dp).background(it, RoundedCornerShape(50)))
                    Spacer(Modifier.width(3.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { open = true }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = contrast(pal.accent))) {
                    Icon(Icons.Default.Palette, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Изменить", fontSize = 13.sp)
                }
                Button(onClick = showPreview, modifier = Modifier.weight(1.15f), contentPadding = PaddingValues(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = pal.surface, contentColor = visible(pal.ink, pal.surface))) {
                    Icon(Icons.Default.Visibility, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Предпросмотр", fontSize = 13.sp)
                }
            }
        }
        val preview = LocalSettingsPreview.current
        if(open) Chooser(a,revision){open=false;preview?.changed()}
    }

    @Composable private fun Chooser(a: MainActivity, revision: Int, close:()->Unit) {
        val p=a.getPreferences(0)
        var selected by remember(revision){mutableIntStateOf(mode(a,revision))}
        var ref by remember(revision){mutableStateOf(reference(a))}
        val dialogBg=Color(a.card or 0xff000000.toInt())
        val dialogInk=visible(Color(a.ink),dialogBg)
        val dialogAccent=visible(Color(a.accent),dialogBg)
        AlertDialog(onDismissRequest=close,containerColor=dialogBg,titleContentColor=dialogInk,textContentColor=dialogInk,
            modifier=Modifier.border(1.dp,dialogInk.copy(alpha=.18f),RoundedCornerShape(28.dp)),
            title={Text("Дизайн расписания")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth().clickable { selected=MATERIAL },verticalAlignment=Alignment.CenterVertically) {
                    RadioButton(selected=selected==MATERIAL,onClick={selected=MATERIAL});Text(names[MATERIAL])
                }
                for(pack in 0..1) {
                    Text("Макет Juice ${pack+1}",fontWeight=FontWeight.Bold)
                    for(i in pack*3..pack*3+2) {
                        Row(Modifier.fillMaxWidth().clickable { selected=i }.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically) {
                            RadioButton(selected=selected==i,onClick={selected=i})
                            Text(names[i])
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().clickable { selected=6 },verticalAlignment=Alignment.CenterVertically) {
                    RadioButton(selected=selected==6,onClick={selected=6});Text(names[6])
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Цвета макета")
                        Text("Выключите для Monet, БАГСУ, своих цветов и градиента",fontSize=12.sp)
                    }
                    Switch(checked=ref,onCheckedChange={ref=it},enabled=selected!=6)
                }
            }
        },confirmButton={TextButton(onClick={
            p.edit().putInt("juiceMode",selected).putBoolean("juiceReferenceColors",ref).apply()
            close();ComposeUi.bumpRevision()
        }){Text("Применить",color=dialogAccent)}},dismissButton={TextButton(onClick=close){Text("Отмена",color=dialogAccent)}})
    }

    private data class Lesson(val pair:Int,val title:String,val type:String,val teacher:String,val room:String,val time:String) {
        val start get()=time.substringBefore("–").trim()
        val end get()=time.substringAfter("–","").trim()
        val shortType get()=when(type) {
            "Практическое занятие"->"Практика"
            "Дифференцированный зачёт"->"Диф. зачёт"
            else->type
        }
        val meta get()=listOf(if(room.isNotBlank()) "Ауд. $room" else "",teacher).filter{it.isNotBlank()}.joinToString(" · ")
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
    private fun count(n:Int)="$n "+when{n%100 in 11..14->"пар";n%10==1->"пара";n%10 in 2..4->"пары";else->"пар"}

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable fun Schedule(a: MainActivity, revision:Int) {
        val mode=mode(a,revision)
        val pal=palette(a,mode)
        val density=LocalDensity.current
        var weekly by rememberSaveable { mutableStateOf(a.week) }
        var selected by remember { mutableStateOf(MainActivity.studyDay(a.day)) }
        var choose by remember { mutableStateOf(false) }
        var detail by remember { mutableStateOf<Lesson?>(null) }
        var now by remember { mutableStateOf(ZonedDateTime.now(zone)) }
        LaunchedEffect(Unit) { while(true){now=ZonedDateTime.now(zone);delay(15000)} }
        val unread=Data.prefs(a).getInt("unread",0)
        val available=AppUpdate.available(a)
        if (mode == MATERIAL) MaterialPlanner(a, pal, revision, now, { choose = true }, { detail = it })
        else Box(Modifier.fillMaxSize().then(if(pal.ref)Modifier.background(pal.bg) else Modifier)) {
            if(glass(mode)) {
                Box(Modifier.fillMaxSize().drawBehind {
                    drawRect(Brush.radialGradient(listOf(pal.accent.copy(alpha=.22f),Color.Transparent),
                        center=Offset(size.width*.85f,size.height*.23f),radius=size.width*.75f))
                    drawRect(Brush.radialGradient(listOf(pal.alt.copy(alpha=.18f),Color.Transparent),
                        center=Offset(size.width*.15f,size.height*.68f),radius=size.width*.8f))
                })
            }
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
                            if(mode<=2&&!weekly) Text(cap(Data.date(displayDate)),fontSize=12.sp,color=pal.muted)
                            Text(if(weekly)"Неделя" else if(mode==0)"Расписание" else if(mode==2)"День" else cap(displayDate.format(weekday)),
                                fontSize=if(mode==3)36.sp else if(editorial(mode))32.sp else 30.sp,
                                fontWeight=if(editorial(mode))FontWeight.Medium else FontWeight.Bold,color=pal.ink)
                            if(mode>=3||weekly) Text(if(weekly)"Расписание занятий" else displayDate.format(shortDate),fontSize=13.sp,color=pal.muted)
                        }
                    }
                    IconButton(onClick={choose=true}) { Icon(Icons.Default.Palette,"Выбрать дизайн",tint=pal.ink) }
                    IconButton(onClick={a.sync()},enabled=!a.busy) { Icon(Icons.Default.Refresh,"Обновить расписание",tint=pal.ink) }
                }
                Box(Modifier.fillMaxWidth().then(horizontal).height(8.dp),contentAlignment=Alignment.Center) {
                    if(a.busy) LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp),color=pal.accent)
                }
                    Row(Modifier.fillMaxWidth().then(horizontal),verticalAlignment=Alignment.CenterVertically) {
                        IconButton(onClick={scope.launch{pager.animateScrollToPage((pager.currentPage-1).coerceAtLeast(0))}}){
                            Icon(Icons.Default.ChevronLeft,"Предыдущий период",tint=pal.ink)
                        }
                        TextButton(onClick={
                            val today=MainActivity.studyDay(Data.today())
                            val baseMonday=base.minusDays((base.dayOfWeek.value-1).toLong())
                            val todayMonday=today.minusDays((today.dayOfWeek.value-1).toLong())
                            val weeks=java.time.temporal.ChronoUnit.WEEKS.between(baseMonday,todayMonday)
                            val shift=if(weekly) weeks else weeks*6+today.dayOfWeek.value-base.dayOfWeek.value
                            scope.launch { pager.animateScrollToPage((5000L+shift).coerceIn(0L,10000L).toInt()) }
                        },modifier=Modifier.weight(1f)){
                            Text(if(weekly) monday.format(shortDate)+" — "+monday.plusDays(5).format(shortDate) else "К сегодняшнему дню",
                                color=pal.ink,fontSize=13.sp,textAlign=TextAlign.Center)
                        }
                        IconButton(onClick={scope.launch{pager.animateScrollToPage((pager.currentPage+1).coerceAtMost(10000))}}){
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
                                    pager.animateScrollToPage((pager.currentPage+shift).coerceIn(0,10000))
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
        if(choose)Chooser(a,revision){choose=false}
        detail?.let{l->
            ModalBottomSheet(onDismissRequest={detail=null},containerColor=pal.surface,contentColor=visible(pal.ink,pal.surface)){
                Column(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Text("${l.pair} пара · ${l.type}",color=visible(pal.accent,pal.surface),fontSize=14.sp)
                    Text(l.title,fontSize=26.sp,fontWeight=FontWeight.Bold)
                    Text("Время",fontSize=12.sp,color=visible(pal.muted,pal.surface))
                    Text(l.time.ifBlank{"Не указано"},fontSize=18.sp)
                    Text("Аудитория",fontSize=12.sp,color=visible(pal.muted,pal.surface));Text(l.room.ifBlank{"Не указана"})
                    Text("Преподаватель",fontSize=12.sp,color=visible(pal.muted,pal.surface));Text(l.teacher.ifBlank{"Не указан"})
                    Button(onClick={detail=null},modifier=Modifier.fillMaxWidth()){Text("Закрыть")}
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    private enum class Period(val title: String) {
        DAY("День"), WEEK("Неделя"), MONTH("Месяц");

        fun offset(date: LocalDate, step: Long): LocalDate = when (this) {
            DAY -> date.plusDays(step)
            WEEK -> date.plusWeeks(step)
            MONTH -> date.plusMonths(step)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun MaterialPlanner(a: MainActivity, pal: Palette, revision: Int, now: ZonedDateTime,
                                            choose: () -> Unit, detail: (Lesson) -> Unit) {
        var period by rememberSaveable { mutableStateOf(if (a.week) Period.WEEK else Period.DAY) }
        var weekView by rememberSaveable {
            val prefs = a.getPreferences(0)
            val default = if (prefs.getBoolean("weekOverview", true)) WeekView.FEED else WeekView.LIST
            mutableStateOf(WeekView.values().find { it.name == prefs.getString("weekView", null) } ?: default)
        }
        var anchor by rememberSaveable { mutableLongStateOf(a.day.toEpochDay()) }
        var reset by remember { mutableIntStateOf(0) }
        val density = LocalDensity.current
        val today = now.toLocalDate()
        fun select(date: LocalDate, view: Period) {
            anchor = date.toEpochDay()
            period = view
            a.week = view == Period.WEEK
            a.day = date
            reset++
        }
        Column(Modifier.fillMaxSize().then(if (pal.ref) Modifier.background(pal.bg) else Modifier.scheduleGradient(a)).padding(
            start=with(density){a.insetLeft.toDp()}+16.dp, end=with(density){a.insetRight.toDp()}+16.dp,
            top=with(density){a.insetTop.toDp()}, bottom=with(density){a.insetBottom.toDp()})) {
            Row(Modifier.fillMaxWidth().padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("БАГСУ · ОГБ-21-3",style=MaterialTheme.typography.labelLarge,color=visible(pal.accent,pal.bg))
                    Text("Расписание",style=MaterialTheme.typography.headlineMedium,color=pal.ink,fontWeight=FontWeight.Bold)
                }
                IconButton(onClick=choose) { Icon(Icons.Default.Palette,"Дизайн расписания",tint=pal.ink) }
                IconButton(onClick={a.sync()},enabled=!a.busy) { Icon(Icons.Default.Refresh,"Обновить",tint=pal.ink) }
            }
            key(period,anchor,reset) {
                val base = LocalDate.ofEpochDay(anchor)
                val center = 5000
                val pager = rememberPagerState(initialPage=center){10001}
                val scope = rememberCoroutineScope()
                val display = period.offset(base,(pager.currentPage-center).toLong())
                LaunchedEffect(pager.settledPage) { a.day=period.offset(base,(pager.settledPage-center).toLong()) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(pal.surface).padding(4.dp)) {
                    Period.entries.forEach { option ->
                        val active = period == option
                        val fill by animateColorAsState(if (active) pal.accent else pal.surface, tween(UiPreferences.motion(a)))
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(fill)
                            .selectable(active) { select(display, option) }.heightIn(min = 40.dp),
                            contentAlignment = Alignment.Center) {
                            Text(option.title, fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) contrast(pal.accent) else visible(pal.muted, pal.surface))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    val range = if (period == Period.WEEK) weekRange(display)
                        else cap(display.format(DateTimeFormatter.ofPattern("LLLL yyyy",ru)))
                    Text(range,Modifier.weight(1f),
                        style=MaterialTheme.typography.titleMedium,color=pal.ink)
                    IconButton(onClick={scope.launch{pager.animateScrollToPage((pager.currentPage-1).coerceAtLeast(0))}}) {
                        Icon(Icons.Default.ChevronLeft,"Назад",tint=pal.ink)
                    }
                    TextButton(onClick={select(today,period)}) { Text("Сегодня",color=visible(pal.accent,pal.bg)) }
                    IconButton(onClick={scope.launch{pager.animateScrollToPage((pager.currentPage+1).coerceAtMost(10000))}}) {
                        Icon(Icons.Default.ChevronRight,"Вперёд",tint=pal.ink)
                    }
                }
                if(a.busy) LinearProgressIndicator(Modifier.fillMaxWidth(),color=pal.accent)
                HorizontalPager(state=pager,modifier=Modifier.weight(1f).fillMaxWidth()) { page ->
                    val date=period.offset(base,(page-center).toLong())
                    val month=period==Period.MONTH
                    val first=if(month) date.withDayOfMonth(1) else date
                    val monday=first.minusDays((first.dayOfWeek.value-1).toLong())
                    val weeks=if(month) (first.dayOfWeek.value-1+first.lengthOfMonth()+6)/7 else 1
                    val body=if(month) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    Column(Modifier.fillMaxSize().then(body)) {
                        if (period == Period.WEEK) {
                            val days = remember(monday, revision) {
                                List(7) { monday.plusDays(it.toLong()) }.associateWith { lessons(a, it) }
                            }
                            val total = days.values.sumOf { it?.size ?: 0 }
                            val summary = when {
                                days.values.all { it == null } -> "Нет данных"
                                days.values.any { it == null } -> "Загружено: ${count(total)}"
                                else -> count(total)
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(summary, Modifier.weight(1f), color = pal.ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                WeekView.entries.forEach { view ->
                                    val selected = weekView == view
                                    val icon = when (view) {
                                        WeekView.FEED -> Icons.Default.ViewAgenda
                                        WeekView.GRID -> Icons.Default.GridView
                                        WeekView.OVERVIEW -> Icons.Default.ViewWeek
                                        WeekView.LIST -> Icons.Default.ViewList
                                        WeekView.COMPARE -> Icons.Default.ViewColumn
                                    }
                                    Column(Modifier.weight(if (view == WeekView.COMPARE) 1.25f else 1f).clip(RoundedCornerShape(16.dp))
                                        .selectable(selected) {
                                            weekView = view
                                            a.getPreferences(0).edit().putString("weekView", view.name).apply()
                                        }.padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.size(44.dp, 28.dp).background(
                                            if (selected) pal.accent else Color.Transparent, RoundedCornerShape(16.dp)),
                                            contentAlignment = Alignment.Center) {
                                            Icon(icon, null, Modifier.size(20.dp), tint = if (selected) contrast(pal.accent) else pal.muted)
                                        }
                                        Text(view.label, fontSize = 11.sp, lineHeight = 16.sp, color = if (selected) visible(pal.accent, pal.bg) else pal.muted)
                                    }
                                }
                            }
                            when (weekView) {
                                WeekView.FEED -> WeekFeed(a, pal, days, date, today, detail) { select(it, Period.DAY) }
                                WeekView.GRID -> WeekGrid(a, pal, days, now.toLocalDate(), detail) { select(it, Period.DAY) }
                                WeekView.OVERVIEW -> WeekOverview(a, pal, monday, now, days, detail) { select(it, Period.DAY) }
                                WeekView.LIST -> Unit
                                WeekView.COMPARE -> WeekCompare(a, pal, days, date, detail) { select(it, Period.DAY) }
                            }
                            if (weekView != WeekView.LIST) return@Column
                        }
                        if (month) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                            (shortDays+"Вс").forEach { label ->
                                Text(label,Modifier.weight(1f),textAlign=TextAlign.Center,fontSize=11.sp,color=pal.muted)
                            }
                        }
                        repeat(weeks) { row ->
                            val strip = if (month) Modifier.padding(vertical = 2.dp) else Modifier.clip(RoundedCornerShape(32.dp)).background(pal.surface).padding(4.dp)
                            Row(Modifier.fillMaxWidth().then(strip), horizontalArrangement = Arrangement.spacedBy(if (month) 3.dp else 1.dp)) {
                                repeat(7) { col ->
                                    val d=monday.plusDays((row*7+col).toLong())
                                    if(month && d.month!=date.month) Spacer(Modifier.weight(1f))
                                    else {
                                        val n=remember(d,revision){Data.rows(a,d)?.length()}
                                        val selected=d==date
                                        val fill by animateColorAsState(if (selected) pal.accent else pal.surface, tween(UiPreferences.motion(a)))
                                        val fg=if(selected)contrast(fill) else visible(pal.ink,fill)
                                        Surface(onClick={select(d,if(month) Period.MONTH else Period.DAY)},
                                            modifier=Modifier.weight(1f).semantics {
                                                contentDescription=Data.date(d)+", "+(n?.let(::count)?:"нет данных")
                                            }, shape = if (month) MaterialTheme.shapes.medium else RoundedCornerShape(26.dp), color = fill,
                                            border=if(d==today) BorderStroke(1.dp,pal.accent) else null) {
                                            Column(Modifier.heightIn(min=if(month)48.dp else 62.dp).padding(vertical=4.dp),
                                                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                                                if(!month) Text((shortDays+"Вс")[col], fontSize=12.sp, lineHeight=16.sp, color=if(selected) fg else visible(pal.muted,fill))
                                                Text(d.dayOfMonth.toString(),fontSize=if(month) 16.sp else 18.sp,color=fg,fontWeight=FontWeight.SemiBold)
                                                Row(Modifier.height(10.dp), horizontalArrangement=Arrangement.spacedBy(2.dp),
                                                    verticalAlignment=Alignment.CenterVertically) {
                                                    if (n == null) Spacer(Modifier.size(6.dp,1.dp).background(fg.copy(alpha=.6f)))
                                                    else repeat(n.coerceAtMost(4)) {
                                                        Spacer(Modifier.size(3.dp).background(if(selected) fg else pal.accent, RoundedCornerShape(50)))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if(month) {
                            Text(cap(Data.date(date)),Modifier.padding(vertical=12.dp),style=MaterialTheme.typography.titleLarge,color=pal.ink)
                            val list=remember(date,revision){lessons(a,date)}
                            if(list.isNullOrEmpty()) Text(if(list==null)"Нет подтверждённых данных" else "Нет занятий",color=pal.muted)
                            else Column(verticalArrangement=Arrangement.spacedBy(8.dp)){DayLessons(a,MATERIAL,pal,date,list,now,false,detail)}
                        } else DayPage(a,MATERIAL,pal,date,period==Period.WEEK,now,revision,date,1,detail)
                    }
                }
            }
            NavigationBar(modifier=Modifier.padding(vertical=8.dp).clip(RoundedCornerShape(28.dp)),containerColor=pal.surface,windowInsets=WindowInsets(0,0,0,0)) {
                val colors=NavigationBarItemDefaults.colors(indicatorColor=pal.accent,selectedIconColor=contrast(pal.accent),
                    selectedTextColor=pal.ink,unselectedIconColor=pal.muted,unselectedTextColor=pal.muted)
                NavigationBarItem(true,{select(today,Period.DAY)},{Icon(Icons.Default.Today,null)},label={Text("Расписание")},colors=colors)
                NavigationBarItem(false,{a.changesPage=true;a.pendingPageAnim=1;a.showChanges()},{
                    BadgedBox(badge={val n=Data.prefs(a).getInt("unread",0);if(n>0) Badge { Text(n.coerceAtMost(99).toString()) }}){Icon(Icons.Default.History,null)}
                },label={Text("Изменения")},colors=colors)
                NavigationBarItem(false,{a.savedAppearanceScrollY=0;a.pendingPageAnim=1;a.appearance()},
                    {Icon(Icons.Default.Settings,null)},label={Text("Настройки")},colors=colors)
            }
        }
    }

    private fun weekRange(day: LocalDate): String {
        val first = day.minusDays(day.dayOfWeek.value - 1L)
        val last = first.plusDays(6)
        return if (first.month == last.month) "${first.dayOfMonth}–${last.format(shortDate)}"
        else "${first.format(shortDate)} – ${last.format(shortDate)}"
    }

    private enum class WeekView(val label: String) { FEED("Лента"), GRID("Сетка"), OVERVIEW("Обзор"), LIST("Список"), COMPARE("Сравнить") }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun WeekCompare(
        a: MainActivity, pal: Palette, days: Map<LocalDate, List<Lesson>?>, date: LocalDate,
        detail: (Lesson) -> Unit, openDay: (LocalDate) -> Unit
    ) {
        val dates = days.keys.toList()
        val initial = dates.indexOf(date).coerceIn(0, 5)
        var left by rememberSaveable(date) { mutableIntStateOf(initial) }
        var right by rememberSaveable(date) { mutableIntStateOf(initial + 1) }
        val selection = listOf(dates[left], dates[right])
        val colors = listOf(pal.accent, pal.practice)
        val shape = RoundedCornerShape(18.dp)
        Column(Modifier.fillMaxSize().padding(top = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                selection.forEachIndexed { side, day ->
                    if (side == 1) {
                        IconButton(onClick = {
                            val temp = left
                            left = right
                            right = temp
                        }, modifier = Modifier.width(58.dp)) {
                            Icon(Icons.Default.SwapHoriz, "Поменять дни местами", tint = pal.muted)
                        }
                    }
                    val items = days[day]
                    var menu by remember { mutableStateOf(false) }
                    val fill = colors[side]
                    val ink = contrast(fill)
                    Box(Modifier.weight(1f)) {
                        Column(Modifier.fillMaxWidth().clip(shape).background(fill).clickable { menu = true }
                            .padding(horizontal = 10.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${(shortDays + "Вс")[day.dayOfWeek.value - 1]}, ${day.format(shortDate)}",
                                    color = ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Icon(Icons.Default.ArrowDropDown, null, Modifier.size(18.dp), tint = ink)
                            }
                            Text(when {
                                items == null -> "Нет данных"
                                items.isEmpty() -> "Нет занятий"
                                items.last().end.isBlank() -> count(items.size)
                                else -> "${count(items.size)} · до ${items.last().end}"
                            }, color = ink, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = pal.surface) {
                            dates.forEachIndexed { index, option ->
                                DropdownMenuItem(text = {
                                    Text("${cap(option.format(weekday))}, ${option.dayOfMonth}",
                                        color = if (option in selection) pal.muted else pal.ink)
                                }, enabled = option !in selection, onClick = {
                                    if (side == 0) left = index else right = index
                                    menu = false
                                })
                            }
                        }
                    }
                }
            }
            PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Data.TIMES.forEachIndexed { slot, time ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                            selection.forEachIndexed { side, day ->
                                if (side == 1) {
                                    Column(Modifier.width(58.dp).heightIn(min = 88.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center) {
                                        Text(time.substringBefore("–"), color = pal.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Spacer(Modifier.padding(vertical = 4.dp).size(2.dp, 13.dp).background(pal.line))
                                        Text(time.substringAfter("–"), color = pal.muted, fontSize = 13.sp)
                                    }
                                }
                                val items = days[day]
                                val group = items.orEmpty().filter { it.pair == slot + 1 }
                                val tint = colors[side]
                                val fill = if (group.isEmpty()) lerp(pal.bg, pal.surface, .48f) else lerp(pal.surface, tint, .14f)
                                val cell = Modifier.weight(1f).fillMaxHeight().clip(shape).background(fill)
                                if (group.isEmpty()) {
                                    val window = items.orEmpty().any { it.pair < slot + 1 } && items.orEmpty().any { it.pair > slot + 1 }
                                    Box(cell, contentAlignment = Alignment.Center) {
                                        Text(if (items == null) "Нет данных" else if (window) "Окно" else "—",
                                            color = visible(pal.muted, fill), fontSize = 14.sp)
                                    }
                                } else {
                                    Column(cell, verticalArrangement = Arrangement.Center) {
                                        group.forEach { lesson ->
                                            Column(Modifier.fillMaxWidth().clickable { detail(lesson) }.heightIn(min = 48.dp).padding(10.dp)) {
                                                Text(lesson.title, color = visible(pal.ink, fill), fontSize = 13.sp, letterSpacing = 0.sp,
                                                    style = LocalTextStyle.current.copy(hyphens = androidx.compose.ui.text.style.Hyphens.Auto),
                                                    lineHeight = 18.sp, fontWeight = FontWeight.Medium)
                                                Text(listOf(lesson.shortType, lesson.room).filter { it.isNotBlank() }.joinToString(" · "),
                                                    Modifier.padding(top = 5.dp), color = visible(tint, fill), fontSize = 12.sp, lineHeight = 16.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(58.dp)) {
                        selection.forEachIndexed { side, day ->
                            TextButton(onClick = { openDay(day) }, modifier = Modifier.weight(1f)) {
                                Text("Открыть день", color = visible(colors[side], pal.bg))
                            }
                        }
                    }
                }
            }
        }
    }



    @OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
    @Composable private fun WeekFeed(
        a: MainActivity, pal: Palette, days: Map<LocalDate, List<Lesson>?>, date: LocalDate,
        today: LocalDate, detail: (Lesson) -> Unit, openDay: (LocalDate) -> Unit
    ) {
        val dates = days.keys.toList()
        val feed = rememberLazyListState(dates.indexOf(date).coerceAtLeast(0))
        val scope = rememberCoroutineScope()
        val duration = UiPreferences.motion(a)
        val active by remember(feed) { derivedStateOf { feed.firstVisibleItemIndex } }
        val rail = rememberScrollState()
        val accent = visible(pal.accent, pal.bg)
        Row(Modifier.fillMaxSize().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.width(52.dp).clip(RoundedCornerShape(26.dp)).background(pal.surface)
                .verticalScroll(rail).padding(2.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                dates.forEachIndexed { index, day ->
                    val selected = index == active
                    val fill by animateColorAsState(if (selected) pal.accent else pal.surface, tween(duration))
                    val ink = if (selected) contrast(pal.accent) else visible(if (day == today) pal.accent else pal.ink, pal.surface)
                    val target = remember { BringIntoViewRequester() }
                    LaunchedEffect(selected) { if (selected) target.bringIntoView() }
                    Column(Modifier.fillMaxWidth().bringIntoViewRequester(target).clip(RoundedCornerShape(24.dp))
                        .background(fill).selectable(selected) {
                            scope.launch {
                                if (duration == 0) feed.scrollToItem(index) else feed.animateScrollToItem(index)
                            }
                        }.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((shortDays + "Вс")[index], color = ink, fontSize = 12.sp, lineHeight = 16.sp)
                        Text(day.dayOfMonth.toString(), color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                        Row(Modifier.height(7.dp), horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            repeat((days[day]?.size ?: 0).coerceAtMost(4)) {
                                Spacer(Modifier.size(4.dp).background(if (selected) ink else pal.accent, RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
            PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, modifier = Modifier.weight(1f)) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val viewport = maxHeight
                    LazyColumn(Modifier.fillMaxSize(), state = feed) {
                        items(dates.size, key = { dates[it].toEpochDay() }) { index ->
                            val day = dates[index]
                            val lessons = days[day]
                            Column(if (index == dates.lastIndex) Modifier.heightIn(min = viewport) else Modifier) {
                                Row(Modifier.fillMaxWidth().clickable(onClickLabel = "Открыть день") { openDay(day) }
                                    .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(cap(day.format(weekday)) + ", " + day.dayOfMonth, Modifier.weight(1f),
                                        color = if (day == today) accent else pal.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Default.ChevronRight, null, tint = pal.muted)
                                }
                                if (lessons.isNullOrEmpty()) {
                                    Text(if (lessons == null) "Нет данных" else "Нет занятий",
                                        Modifier.padding(bottom = 16.dp), color = pal.muted)
                                }
                                lessons.orEmpty().forEachIndexed { i, lesson ->
                                    val previous = lessons?.getOrNull(i - 1)
                                    if (previous != null && lesson.pair > previous.pair + 1) {
                                        Text("Окно · ${previous.end} – ${lesson.start}",
                                            Modifier.padding(start = 12.dp, top = 6.dp, bottom = 10.dp), color = accent, fontSize = 13.sp)
                                    }
                                    val tint = visible(highlight(a, pal, lesson).color, pal.surface)
                                    Row(Modifier.fillMaxWidth().padding(bottom = 5.dp).clip(RoundedCornerShape(18.dp))
                                        .background(pal.surface).clickable { detail(lesson) }.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Column {
                                            Text(lesson.start.ifBlank { "№${lesson.pair}" }, color = tint,
                                                fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                                            Text(lesson.end, color = pal.muted, fontSize = 13.sp, lineHeight = 20.sp)
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(lesson.title, color = pal.ink, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                                            val meta = listOf(lesson.shortType, lesson.room.takeIf { it.isNotBlank() }?.let { "Ауд. $it" })
                                                .filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")
                                            if (meta.isNotEmpty()) Text(meta, color = pal.muted, fontSize = 13.sp, lineHeight = 17.sp)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }



    private fun gridTitle(title: String) = title
        .replace("Административное право", "Адм. право")
        .replace("государственного и муниципального управления", "ГМУ")
        .replace("Стратегическое планирование", "Стратег. планир.")
        .replace("Конституционное право", "Конст. право")
        .replace("Физическая культура", "Физкультура")
        .replace("Иностранный язык", "Ин. язык")

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun WeekGrid(
        a: MainActivity, pal: Palette, days: Map<LocalDate, List<Lesson>?>, today: LocalDate,
        detail: (Lesson) -> Unit, openDay: (LocalDate) -> Unit
    ) {
        val gap = Arrangement.spacedBy(4.dp)
        val shape = RoundedCornerShape(13.dp)
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = gap) {
                Spacer(Modifier.width(48.dp))
                Data.TIMES.forEach { time ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(time.substringBefore("–"), color = pal.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 17.sp)
                        Text(time.substringAfter("–"), color = pal.muted, fontSize = 12.sp, lineHeight = 15.sp)
                    }
                }
            }
            PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = gap) {
                    days.entries.forEachIndexed { index, (date, items) ->
                        val current = date == today
                        val slots = items.orEmpty().groupBy { it.pair }
                        val dayInk = if (current) contrast(pal.accent) else pal.ink
                        val empty = lerp(pal.bg, pal.surface, if (current) 1f else .55f)
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = gap) {
                            Column(Modifier.width(48.dp).fillMaxHeight().heightIn(min = 60.dp).clip(shape)
                                .background(if (current) pal.accent else Color.Transparent)
                                .clickable(onClickLabel = "Открыть день") { openDay(date) },
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text((shortDays + "Вс")[index], color = if (current) dayInk else pal.muted, fontSize = 12.sp, lineHeight = 16.sp)
                                Text(date.dayOfMonth.toString(), color = dayInk, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 23.sp)
                            }
                            if (items.isNullOrEmpty() || slots.keys.any { it !in 1..Data.TIMES.size }) {
                                Box(Modifier.weight(1f).fillMaxHeight().clip(shape).background(empty).clickable { openDay(date) },
                                    contentAlignment = Alignment.Center) {
                                    Text(when {
                                        items == null -> "Нет данных"
                                        items.isEmpty() -> "Нет занятий"
                                        else -> count(items.size) + " · Открыть день"
                                    }, color = visible(pal.muted, empty), fontSize = 14.sp)
                                }
                            } else for (pair in 1..Data.TIMES.size) {
                                val group = slots[pair].orEmpty()
                                val lesson = group.firstOrNull()
                                val cell = Modifier.weight(1f).fillMaxHeight().clip(shape)
                                if (lesson == null) {
                                    val window = pair in items.first().pair..items.last().pair
                                    Box(cell.background(empty), contentAlignment = Alignment.Center) {
                                        if (window) Text("Окно", color = visible(pal.muted, empty), fontSize = 12.sp)
                                        else Spacer(Modifier.size(4.dp).background(pal.line, shape))
                                    }
                                } else {
                                    val tint = highlight(a, pal, lesson).color
                                    val fill = lerp(pal.surface, tint, if (current) .32f else .17f)
                                    Column(cell.background(fill).clickable {
                                        if (group.size == 1) detail(lesson) else openDay(date)
                                    }.semantics { contentDescription = "${lesson.time}, ${lesson.title}, ${lesson.room}" }
                                        .padding(horizontal = 2.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        val title = gridTitle(lesson.title).trim()
                                        val single = ' ' !in title
                                        Text(title, color = visible(pal.ink, fill), fontWeight = FontWeight.Medium,
                                            fontSize = if (single && title.length >= 9) 11.sp else 12.sp,
                                            letterSpacing = 0.sp, lineHeight = 15.sp, maxLines = if (single) 1 else 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                        Text(if (group.size > 1) "+${group.size - 1}" else lesson.room.ifBlank { lesson.shortType },
                                            color = visible(tint, fill), fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun WeekOverview(
        a: MainActivity, pal: Palette, monday: LocalDate, now: ZonedDateTime, days: Map<LocalDate, List<Lesson>?>,
        detail: (Lesson) -> Unit, openDay: (LocalDate) -> Unit
    ) {
        var expanded by rememberSaveable(monday) { mutableIntStateOf(-1) }
        val scroll = rememberScrollState()
        val offsets = remember(monday) { mutableStateListOf(*Array(7) { 0 }) }
        val duration = UiPreferences.motion(a)
        LaunchedEffect(expanded) {
            if (expanded >= 0) {
                delay(duration.toLong())
                val target = offsets[expanded].coerceAtMost(scroll.maxValue)
                if (duration == 0) scroll.scrollTo(target) else scroll.animateScrollTo(target, tween(duration))
            }
        }
        PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                days.entries.forEachIndexed { index, (date, items) ->
                    val today = date == now.toLocalDate()
                    val open = expanded == index
                    val fill = if (today || open) lerp(pal.surface, pal.accent, .10f) else pal.surface
                    val ink = visible(pal.ink, fill)
                    val muted = visible(pal.muted, fill)
                    val accent = visible(pal.accent, fill)
                    val slots = items.orEmpty().associateBy { it.pair }
                    val first = items?.firstOrNull()?.start.orEmpty()
                    val end = items?.lastOrNull()?.end.orEmpty()
                    val title = when {
                        items == null -> "Нет данных"
                        items.isEmpty() -> "Нет занятий"
                        first.isEmpty() || end.isEmpty() -> count(items.size)
                        else -> "$first – $end"
                    }
                    Surface(Modifier.fillMaxWidth().onGloballyPositioned {
                        offsets[index] = it.positionInParent().y.roundToInt()
                    }, shape = RoundedCornerShape(20.dp), color = fill,
                        border = if (today) BorderStroke(1.dp, pal.accent) else null) {
                        Column {
                            Row(Modifier.fillMaxWidth().clickable(onClickLabel = if (open) "Свернуть" else "Подробнее") {
                                expanded = if (open) -1 else index
                            }.heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(Modifier.width(44.dp).clip(RoundedCornerShape(14.dp))
                                    .background(if (today) pal.accent else Color.Transparent).padding(vertical = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    val dateInk = if (today) contrast(pal.accent) else ink
                                    Text((shortDays + "Вс")[index], color = if (today) dateInk else muted,
                                        fontSize = 12.sp, lineHeight = 16.sp)
                                    Text(date.dayOfMonth.toString(), color = dateInk, fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp, lineHeight = 23.sp)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(title, Modifier.weight(1f), color = if (items.isNullOrEmpty()) muted else ink,
                                            fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp)
                                        if (!items.isNullOrEmpty() && first.isNotEmpty() && end.isNotEmpty())
                                            Text(count(items.size), color = muted, fontSize = 13.sp)
                                    }
                                    if (!items.isNullOrEmpty()) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Data.TIMES.indices.forEach { slot ->
                                                val lesson = slots[slot + 1]
                                                val tint = lesson?.let { highlight(a, pal, it).color } ?: lerp(fill, ink, .12f)
                                                Spacer(Modifier.weight(1f).height(6.dp).background(tint, RoundedCornerShape(3.dp)))
                                            }
                                        }
                                    }
                                }
                                Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null,
                                    Modifier.size(20.dp), tint = if (open) accent else muted)
                            }
                            AnimatedVisibility(open, enter = expandVertically(tween(duration)), exit = shrinkVertically(tween(duration))) {
                                Column(Modifier.padding(horizontal = 14.dp)) {
                                    items.orEmpty().forEachIndexed { i, lesson ->
                                        val previous = items?.getOrNull(i - 1)
                                        if (previous != null && lesson.pair > previous.pair + 1) {
                                            Text("Окно · ${previous.end} – ${lesson.start}", Modifier.padding(vertical = 6.dp),
                                                color = accent, fontSize = 13.sp)
                                        }
                                        HorizontalDivider(color = pal.line)
                                        Row(Modifier.fillMaxWidth().clickable { detail(lesson) }.heightIn(min = 48.dp)
                                            .padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(lesson.start.ifBlank { "${lesson.pair} пара" }, color = accent, fontWeight = FontWeight.Medium)
                                            Column(Modifier.weight(1f)) {
                                                Text(lesson.title, color = ink, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                                val meta = listOf(lesson.shortType, lesson.room.takeIf { it.isNotBlank() }?.let { "Ауд. $it" })
                                                    .filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")
                                                if (meta.isNotEmpty()) Text(meta, color = muted, fontSize = 13.sp)
                                            }
                                        }
                                    }
                                    TextButton(onClick = { openDay(date) }, modifier = Modifier.align(Alignment.End)) {
                                        Text("Открыть день", color = accent)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    @Composable private fun Modifier.juicePress(a: MainActivity, click: () -> Unit): Modifier {
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        val haptic = LocalHapticFeedback.current
        val motion = UiPreferences.motion(a)
        val scale by animateFloatAsState(if(pressed && motion>0) .97f else 1f,
            animationSpec=if(motion==0)tween(0) else spring(dampingRatio=.7f,stiffness=if(motion<200)800f else 500f),label="press")
        return this.graphicsLayer { scaleX=scale;scaleY=scale }.clickable(interactionSource=source,indication=null) {
            if(a.getPreferences(0).getBoolean("haptics",false)) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                val fg by animateColorAsState(if(sel && !editorial(mode))contrast(targetBg) else pal.ink,tween(UiPreferences.motion(a)),label="dayFg")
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
        val days=if(weekly)(0..(if(mode==MATERIAL) 6 else 5)).map{monday.plusDays(it.toLong())} else listOf(d)
        val scroll=rememberScrollState()
        val offsets=remember(d,weekly){mutableStateListOf(*Array(days.size){0})}
        LaunchedEffect(picked,scrollRequest) {
            if(weekly && scrollRequest>0) {
                val index=days.indexOf(picked)
                if (index >= 0) {
                    val offset = snapshotFlow { offsets[index] }.first { index == 0 || it > 0 }
                    if (mode == MATERIAL || UiPreferences.motion(a) == 0) scroll.scrollTo(offset)
                    else scroll.animateScrollTo(offset)
                }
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
                    .then(if (mode == MATERIAL) Modifier else Modifier.verticalFadingEdges(14.dp)).verticalScroll(scroll).padding(top=16.dp,bottom=20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                    days.forEachIndexed{i,day->
                        Column(Modifier.fillMaxWidth().onGloballyPositioned{offsets[i]=it.positionInParent().y.roundToInt()},
                            verticalArrangement=Arrangement.spacedBy(10.dp)){
                            val list=data[i]
                            if (weekly || mode == MATERIAL) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(cap(Data.date(day)), Modifier.weight(1f), fontSize=21.sp,
                                        fontWeight=FontWeight.SemiBold, color=pal.ink)
                                    if (mode == MATERIAL && !list.isNullOrEmpty()) {
                                        Text(count(list.size), color=visible(pal.muted,pal.bg), fontSize=13.sp)
                                    }
                                }
                            }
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
        // A timetable is chronological, even when a lesson is highlighted.
        val ordered = list.sortedWith(compareBy<Lesson> { minutes(it.start) ?: Int.MAX_VALUE }.thenBy { it.pair })
        val isToday = day == now.toLocalDate()
        val minute = now.hour * 60 + now.minute
        val upcoming = if(isToday) ordered.indexOfFirst { (minutes(it.start) ?: Int.MIN_VALUE) > minute } else -1
        var shownCount = 0
        ordered.forEachIndexed { index, lesson ->
            val start = minutes(lesson.start)
            val end = minutes(lesson.end)
            val validTime = start != null && end != null && end > start
            val active = isToday && validTime && minute >= start!! && minute < end!!
            val completed = validTime && (day.isBefore(now.toLocalDate()) || (isToday && minute >= end!!))
            val state = when {
                active -> "Сейчас"
                completed -> "Завершена"
                index == upcoming -> "Следующая"
                isToday && validTime && minute < start!! -> "Позже"
                else -> ""
            }
            val progress = if(active) ((minute - start!!).toFloat() / (end!! - start)).coerceIn(0f,1f) else null
            val prefs=a.getPreferences(0)
            val past=prefs.getInt("pastLessons",0)
            if(!weekly && completed && past==2) return@forEachIndexed
            shownCount++
            val hero = !weekly && !editorial(mode) && active
            val shown=lesson.copy(teacher=if(prefs.getBoolean("showTeacher",true))lesson.teacher else "",
                type=lesson.type)
            val countdown=if(prefs.getBoolean("lessonCountdown",false) && isToday && validTime)
                when { active -> "До конца: ${end!!-minute} мин"; minute<start!! -> "До начала: ${start-minute} мин"; else -> "" } else ""
            Box(Modifier.fillMaxWidth().graphicsLayer { alpha=if(!weekly && completed && past==1) .55f else 1f }) {
                Tile(a,mode,pal,shown,hero=hero,state=state,progress=progress,countdown=countdown) { detail(lesson) }
            }
        }
        if (shownCount == 0 && mode == MATERIAL) {
            Text("Все пары завершены", color=visible(pal.muted,pal.bg))
        }
    }

    private data class Highlight(val color:Color,val marked:Boolean,val style:Int,val strength:Int)
    private fun highlight(a:MainActivity,pal:Palette,l:Lesson):Highlight {
        val p=a.getPreferences(0)
        val practice=l.type=="Практическое занятие"&&p.getBoolean("highlightPractice",true)
        val credit=l.type in listOf("Зачёт","Дифференцированный зачёт")&&p.getBoolean("highlightCredit",true)
        val custom=if(practice)p.getInt("practiceColorCustom",0) else if(credit)p.getInt("creditColorCustom",0) else 0
        val color=if(custom!=0)Color(custom) else if(practice)pal.practice else if(credit)pal.credit else pal.accent
        return Highlight(color,practice||credit,p.getInt("highlightStyle",0),p.getInt("highlightStrength",55).coerceIn(0,100))
    }
    @Composable private fun Tile(a:MainActivity,mode:Int,pal:Palette,l:Lesson,hero:Boolean,state:String,progress:Float?,countdown:String="",click:()->Unit) {
        val h=highlight(a,pal,l)
        val scale=UiPreferences.density(a)
        val shortType=if(a.getPreferences(0).getBoolean("showLessonType",true))l.shortType else ""
        val bold=if(a.getPreferences(0).getBoolean("fontClear",false))FontWeight.Bold else FontWeight.SemiBold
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
        val fg=visible(pal.ink,bg)
        val muted=visible(pal.muted,bg)
        val head=visible(h.color,bg)
        val border=if(h.marked&&h.style!=2)BorderStroke((if(h.strength>78)3 else if(h.strength<25)1 else 2).dp,h.color)
            else if(isGlass)BorderStroke(1.dp,pal.ink.copy(alpha=.18f)) else if(!isEd&&!hero)BorderStroke(1.dp,pal.line) else null
        if (mode == MATERIAL) {
            val current = state == "Сейчас"
            val fill = when {
                current -> lerp(pal.surface,pal.accent,.14f)
                h.marked && h.style != 1 -> lerp(pal.surface,h.color,h.strength / 700f)
                else -> pal.surface
            }
            val rail = if (h.marked) h.color else pal.accent
            Card(onClick=click, modifier=Modifier.fillMaxWidth(),
                colors=CardDefaults.cardColors(containerColor=fill),
                shape=RoundedCornerShape(22.dp),
                border=if(current) BorderStroke(1.dp,pal.accent) else null) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(14.dp),
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.widthIn(min=47.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text(l.start,color=visible(pal.ink,fill),fontSize=(16*scale).sp,fontWeight=bold)
                        Text(l.end,color=visible(pal.muted,fill),fontSize=(12*scale).sp)
                    }
                    Spacer(Modifier.fillMaxHeight().width(3.dp).clip(RoundedCornerShape(2.dp)).background(rail))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(l.title,color=visible(pal.ink,fill),fontSize=(17*scale).sp,lineHeight=(22*scale).sp,fontWeight=bold)
                        if (shortType.isNotBlank() || l.room.isNotBlank()) {
                            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                if (shortType.isNotBlank()) {
                                    val tint=lerp(fill,rail,.14f)
                                    Text(shortType, Modifier.clip(RoundedCornerShape(8.dp)).background(tint)
                                        .padding(horizontal=7.dp, vertical=3.dp), color=visible(rail,tint),
                                        fontSize=(12*scale).sp, lineHeight=(15*scale).sp, fontWeight=FontWeight.Medium)
                                }
                                if (l.room.isNotBlank()) {
                                    Icon(Icons.Outlined.Place, "Аудитория", Modifier.size(15.dp), tint=visible(pal.muted,fill))
                                    Text(l.room, color=visible(pal.ink,fill), fontSize=(13*scale).sp, fontWeight=bold)
                                }
                            }
                        }
                        if (l.teacher.isNotBlank()) {
                            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Outlined.Person, null, Modifier.size(15.dp), tint=visible(pal.muted,fill))
                                Text(l.teacher,color=visible(pal.muted,fill),fontSize=(13*scale).sp)
                            }
                        }
                        if(current || state=="Следующая") StateLabel(a,state,visible(pal.accent,fill),false)
                        if(countdown.isNotBlank()) Text(countdown,color=visible(pal.muted,fill),fontSize=12.sp)
                        if(progress!=null) Progress(progress,pal.accent,pal.line)
                    }
                }
            }
            return
        }
        if(isEd) {
            Column {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(shape).background(if(h.marked&&h.style!=1)bg else Color.Transparent)
                    .then(if(border!=null)Modifier.border(border,shape)else Modifier).juicePress(a,click).padding(vertical=(12*scale).dp,horizontal=(6*scale).dp),
                    horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    Column(Modifier.widthIn(max=94.dp)){
                        Text(l.time,fontSize=(12*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false)
                    }
                    if(mode==2)Box(Modifier.width(8.dp).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if(h.marked||state=="Сейчас")h.color else pal.line))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        Text(listOf("${l.pair} пара",shortType).filter{it.isNotBlank()}.joinToString(" · "),fontSize=(11*scale).sp,color=head,fontWeight=FontWeight.Medium)
                        if(state.isNotBlank()) StateLabel(a,state,head,false)
                        Text(l.title,fontSize=((if(state.startsWith("Сейчас"))24 else 19)*scale).sp,fontWeight=bold,color=fg)
                        if(l.meta.isNotBlank())Text(l.meta,fontSize=(13*scale).sp,color=muted)
                        if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,h.color,pal.line)
                    }
                }
                HorizontalDivider(color=pal.line)
            }
            return
        }
        if(isGlass&&!hero) {
            val glassBrush=Brush.linearGradient(listOf(lerp(bg,pal.ink,.05f).copy(alpha=.88f),bg.copy(alpha=.67f)))
            Row(Modifier.fillMaxWidth().clip(shape).background(glassBrush)
                .then(if(border!=null)Modifier.border(border,shape)else Modifier).juicePress(a,click)
                .padding(horizontal=(14*scale).dp,vertical=(14*scale).dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                if(mode==0) Box(Modifier.width(4.dp).height(42.dp).clip(RoundedCornerShape(8.dp)).background(h.color))
                else Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(h.color.copy(alpha=.18f)),contentAlignment=Alignment.Center) {
                    Text(l.pair.toString(),fontWeight=FontWeight.Bold,fontSize=(18*scale).sp,color=head)
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text(l.time,fontSize=(13*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false)
                    Text("${l.pair} пара"+if(shortType.isNotBlank())" · ${shortType}"else "",fontSize=(11*scale).sp,color=head)
                    Text(l.title,fontSize=(16*scale).sp,fontWeight=bold,color=fg)
                    if(l.meta.isNotBlank())Text(l.meta,fontSize=(12*scale).sp,color=muted)
                    if(state.isNotBlank())StateLabel(a,state,head,false)
                    if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,h.color,pal.line)
                }
                // Time is shown above the lesson title.
            }
            return
        }
        val background=if(isGlass)Brush.linearGradient(listOf(lerp(bg,pal.ink,.06f).copy(alpha=.86f),bg.copy(alpha=.64f))) else
            if(hero&&expressive(mode))Brush.linearGradient(listOf(bg,lerp(bg,if(mode==3&&pal.ref)Color(0xffffb79b)else pal.alt,.24f))) else Brush.linearGradient(listOf(bg,bg))
        Box(Modifier.fillMaxWidth().clip(shape).background(background).then(if(border!=null)Modifier.border(border,shape)else Modifier)
            .juicePress(a,click)){
            Column(Modifier.fillMaxWidth()
                .padding(((if(hero)20 else 16)*scale).dp),verticalArrangement=Arrangement.spacedBy(if(hero)10.dp else 6.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    if(state.isNotBlank()) StateLabel(a,state,fg,true)
                    Text(l.time,fontSize=(13*scale).sp,fontWeight=FontWeight.SemiBold,color=fg,maxLines=1,softWrap=false,
                        modifier=Modifier.weight(1f),textAlign=if(state.isNotBlank())TextAlign.End else TextAlign.Start)
                }
                Text("${l.pair} пара"+if(shortType.isNotBlank())" · ${shortType}"else "",fontSize=(11*scale).sp,fontWeight=FontWeight.Medium,color=if(hero&&expressive(mode))fg else head)
                Text(l.title,fontSize=((if(hero)26 else 19)*scale).sp,fontWeight=bold,color=fg)
                if(l.room.isNotBlank())Text("Ауд. ${l.room}",fontSize=(13*scale).sp,fontWeight=FontWeight.Medium,color=muted)
                if(l.teacher.isNotBlank())Text(l.teacher,fontSize=(13*scale).sp,color=muted)
                if(countdown.isNotBlank())Text(countdown,fontSize=(12*scale).sp,color=muted)
                        if(progress!=null)Progress(progress,fg,fg.copy(alpha=.15f))
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable fun LiveIndicatorSettings(a:MainActivity,p:android.content.SharedPreferences,onChanged:()->Unit) {
        val mode=p.getInt("liveIndicatorMode",2).coerceIn(0,2)
        Text("Индикатор текущей пары", fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
        MaterialSegmentedChoices(listOf("Выкл.", "Статичный", "Пульсация"), mode) { index ->
            p.edit().putInt("liveIndicatorMode", index).apply()
            onChanged()
        }
        StateLabel(a, "Сейчас", MaterialTheme.colorScheme.onBackground, true)
        Text("Светящаяся точка рядом с текущей парой.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    @Composable private fun StateLabel(a:MainActivity,state:String,ink:Color,pill:Boolean) {
        val mode=a.getPreferences(0).getInt("liveIndicatorMode",2).coerceIn(0,2)
        Row(Modifier.then(if(pill)Modifier.clip(RoundedCornerShape(20.dp)).background(ink.copy(alpha=.10f))
            .padding(horizontal=9.dp,vertical=5.dp) else Modifier),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            if(state=="Сейчас"&&mode!=0) {
                val pulse=if(mode==2 && UiPreferences.motion(a)>0) {
                    val animation=rememberInfiniteTransition(label="live")
                    val value by animation.animateFloat(initialValue=.3f,targetValue=1f,
                        animationSpec=infiniteRepeatable(tween(1000),RepeatMode.Reverse),label="liveGlow")
                    value
                } else 1f
                val glow=Color(0xff65d88d)
                Canvas(Modifier.size(13.dp)) {
                    drawCircle(glow.copy(alpha=.20f*pulse),radius=size.minDimension/2f)
                    drawCircle(glow.copy(alpha=.42f*pulse),radius=size.minDimension*.38f)
                    drawCircle(glow.copy(alpha=.55f+.45f*pulse),radius=size.minDimension*.25f)
                }
            }
            Text(state,fontSize=12.sp,fontWeight=FontWeight.Bold,color=ink)
        }
    }

    @Composable private fun Progress(value:Float,ink:Color,track:Color) {
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)).background(track)){
            Box(Modifier.fillMaxWidth(value.coerceIn(0f,1f)).fillMaxHeight().background(ink))
        }
    }

    @Composable fun FullPreview(a:MainActivity, revision:Int, modifier:Modifier=Modifier,
        originalCard:@Composable (Int,String,String,String,String,String?)->Unit) {
        val mode=mode(a,revision)
        val pal=if(mode==6)palette(a,mode).copy(ref=false,bg=Color(a.bg),surface=Color(a.card),ink=Color(a.ink),muted=Color(a.muted),accent=Color(a.accent)) else palette(a,mode)
        val p=a.getPreferences(0)
        var weekly by remember { mutableStateOf(p.getBoolean("startWeek",false)) }
        val today=MainActivity.studyDay(Data.today())
        var selected by remember { mutableStateOf(today) }
        val monday=today.minusDays((today.dayOfWeek.value-1).toLong())
        val sample=listOf(
            Lesson(1,"История управления","Лекция","Иванов И. И.","401Ц","08:30–10:00"),
            Lesson(2,"Самоменеджмент","Практическое занятие","Петрова А. С.","407","10:10–11:40"),
            Lesson(3,"Философия","Зачёт","Сидоров В. П.","413","12:30–14:00")
        )
        Box(if(pal.ref)modifier.background(pal.bg) else modifier.scheduleGradient(a)) {
            if(glass(mode)) Box(Modifier.matchParentSize().drawBehind {
                drawRect(Brush.radialGradient(listOf(pal.accent.copy(alpha=.22f),Color.Transparent),center=Offset(size.width*.85f,size.height*.23f),radius=size.width*.75f))
                drawRect(Brush.radialGradient(listOf(pal.alt.copy(alpha=.18f),Color.Transparent),center=Offset(size.width*.15f,size.height*.68f),radius=size.width*.8f))
            })
            Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Surface(color=pal.surface.copy(alpha=1f),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("БАГСУ / ОГБ-21-3",fontSize=12.sp,color=visible(pal.muted,pal.surface))
                        Text(if(weekly)"Неделя" else cap(selected.format(weekday)),fontSize=30.sp,fontWeight=FontWeight.Bold,color=visible(pal.ink,pal.surface))
                        Text(selected.format(shortDate),fontSize=14.sp,color=visible(pal.muted,pal.surface))
                        Text("Демонстрационные занятия",fontSize=11.sp,color=visible(pal.muted,pal.surface))
                    }
                }
                DayStrip(a,mode,pal,monday,selected){selected=it}
                Column(Modifier.weight(1f).fillMaxWidth().verticalFadingEdges(14.dp).verticalScroll(rememberScrollState())
                    .padding(vertical=16.dp),verticalArrangement=Arrangement.spacedBy((10*UiPreferences.density(a)).dp)) {
                    sample.forEachIndexed { index, l ->
                        val past=p.getInt("pastLessons",0)
                        if(!weekly && index==0 && past==2) return@forEachIndexed
                        val dim=!weekly && index==0 && past==1
                        val timer=if(p.getBoolean("lessonCountdown",false)) when(index){1->"До конца: 35 мин";2->"До начала: 80 мин";else->""} else ""
                        val state=when(index){0->"Завершена";1->"Сейчас";else->"Следующая"}
                        Box(Modifier.fillMaxWidth().graphicsLayer{alpha=if(dim).55f else 1f}) {
                            if(mode==6) originalCard(l.pair,l.title,l.type,l.teacher,l.room,timer.ifBlank{null})
                            else Tile(a,mode,pal,l.copy(teacher=if(p.getBoolean("showTeacher",true))l.teacher else ""),
                                hero=index==1&&!weekly&&!editorial(mode),state=state,progress=if(index==1).48f else null,countdown=timer){}
                        }
                    }
                    Surface(color=pal.surface.copy(alpha=1f),shape=RoundedCornerShape(8.dp)) {
                        Text("Обновлено: пример",modifier=Modifier.padding(6.dp),fontSize=12.sp,color=visible(pal.muted,pal.surface))
                    }
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(pal.surface.copy(alpha=1f)).padding(4.dp)) {
                    NavItem(a,"День",Icons.Default.Today,!weekly,pal,Modifier.weight(1f)){weekly=false}
                    NavItem(a,"Неделя",Icons.Default.DateRange,weekly,pal,Modifier.weight(1f)){weekly=true}
                    NavItem(a,"Изменения",Icons.Default.History,false,pal,Modifier.weight(1f)){}
                    NavItem(a,"Настройки",Icons.Default.Settings,false,pal,Modifier.weight(1f)){}
                }
            }
        }
    }

    @Composable fun AutoPreview(a:MainActivity,revision:Int,draft:Pair<String,Int>?,modifier:Modifier=Modifier,compact:Boolean=false) {
        val mode=mode(a,revision)
        val p=a.getPreferences(0)
        val raw=palette(a,mode)
        val ref=mode!=6 && raw.ref
        val colors=previewGradientColors(a,draft)
        val card=if(!ref && draft?.first=="themeContrast") {
            val ct=(draft.second-50)/50f
            val base=p.getInt("source_surface",a.card)
            Color(if(ct>.01f)a.tone(base,if(raw.dark)android.graphics.Color.WHITE else a.accent,ct*if(raw.dark).08f else .06f)
                else if(ct<-.01f)a.tone(base,colors.first(),-ct*.34f) else base)
        } else if(!ref && draft?.first=="surface")Color(draft.second) else if(mode==6)Color(a.card) else raw.surface
        val accent=if(draft?.first=="accent")Color(draft.second) else Color(a.accent)
        val pal=if(ref)raw else raw.copy(bg=Color(colors.first()),surface=card,ink=Color(UiPreferences.readable(a.ink,card.toArgb(),4.5)),muted=Color(UiPreferences.readable(a.muted,card.toArgb(),4.5)),accent=accent,ref=false)
        val roomColor=if(!ref && draft?.first=="secondaryAccent")Color(draft.second) else if(ref)pal.muted else Color(a.secondaryAccent)
        val angle=if(draft?.first=="gradientAngle")draft.second else a.getGradientDegrees(p)
        val scale=UiPreferences.density(a)
        val sample=listOf(
            Lesson(2,"История управления","Лекция","Иванов И. И.","401","10:10–11:40"),
            Lesson(3,"Самоменеджмент","Практическое занятие","Петрова А. С.","407","12:30–14:00")
        )
        Column(modifier.let{if(ref)it.background(pal.bg) else it.scheduleGradient(a,colors,angle)}
            .padding(9.dp),verticalArrangement=Arrangement.spacedBy((5*scale).dp)) {
            Surface(color=pal.surface.copy(alpha=1f),shape=RoundedCornerShape(10.dp),modifier=Modifier.fillMaxWidth()){
                Row(Modifier.padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
                    Text("ОГБ-21-3 · Предпросмотр",fontSize=12.sp,color=visible(pal.ink,pal.surface),fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                    Text(if(mode==MATERIAL)"Material 3" else if(mode==6)"Compose" else "Juice ${if(mode<3)1 else 2}",fontSize=10.sp,color=visible(pal.muted,pal.surface))
                }
            }
            val shownSamples=if(draft?.first=="creditColorCustom")listOf(sample.last().copy(title="Зачёт",type="Зачёт")) else if(compact)sample.takeLast(1) else sample
            shownSamples.forEachIndexed { index,l ->
                val original=highlight(a,pal,l)
                val h=if((draft?.first=="practiceColorCustom" && l.type=="Практическое занятие" || draft?.first=="creditColorCustom" && l.type=="Зачёт") && original.marked && draft!=null)original.copy(color=Color(draft.second)) else original
                val strength=if(draft?.first=="highlightStrength")draft.second else h.strength
                val bg=if(h.marked && h.style!=1)lerp(pal.surface,h.color,.07f+strength/100f*.28f) else pal.surface
                val shape=if(editorial(mode))RoundedCornerShape(7.dp) else if(expressive(mode))RoundedCornerShape(15.dp,7.dp,15.dp,15.dp) else RoundedCornerShape(13.dp)
                Surface(color=bg.copy(alpha=1f),shape=shape,border=if(h.marked&&h.style!=2)BorderStroke((1+strength/50).dp,h.color) else null,modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal=(10*scale).dp,vertical=(5*scale).dp)) {
                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            Text(l.time,fontSize=(10*scale).sp,color=visible(h.color,bg))
                            Text("Ауд. "+l.room,fontSize=(10*scale).sp,color=visible(roomColor,bg))
                        }
                        Text(l.title,fontSize=(14*scale).sp,fontWeight=if(p.getBoolean("fontClear",false))FontWeight.Bold else FontWeight.Medium,color=visible(pal.ink,bg))
                        val meta=listOf(if(p.getBoolean("showLessonType",true))l.shortType else "",if(p.getBoolean("showTeacher",true))l.teacher else "").filter{it.isNotBlank()}.joinToString(" · ")
                        if(meta.isNotBlank())Text(meta,fontSize=(10*scale).sp,color=visible(pal.muted,bg))
                        if(index==0 && !compact) {
                            StateLabel(a,"Сейчас",visible(pal.ink,bg),false)
                            if(p.getBoolean("lessonCountdown",false))Text("До конца: 35 мин",fontSize=(10*scale).sp,color=visible(pal.muted,bg))
                        }
                    }
                }
            }
        }
    }

    @Composable fun Preview(a:MainActivity,revision:Int,modifier:Modifier=Modifier,expanded:Boolean=false) {
        val mode=mode(a,revision);val pal=palette(a,mode)
        val samples=listOf(
            Lesson(2,"История управления","Лекция","","401Ц","10:10–11:40"),
            Lesson(3,"Самоменеджмент","Практическое занятие","","","12:30–14:00"),
            Lesson(4,"Философия","Зачёт","","","14:10–15:40")
        )
        Box(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).let { if(pal.ref)it.background(pal.bg) else it.scheduleGradient(a) }) {
        Column(Modifier.fillMaxWidth()
            .background(if(pal.ref)pal.bg else Color.Transparent).padding(if(expanded)16.dp else 8.dp),
            verticalArrangement=Arrangement.spacedBy(if(expanded)12.dp else 5.dp)) {
            Surface(color=pal.surface.copy(alpha=1f),shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(2.dp)){
                    Text("БАГСУ / ОГБ-21-3",fontSize=11.sp,color=visible(pal.muted,pal.surface))
                    Text(cap(Data.date(Data.today())),fontSize=if(expanded)24.sp else 16.sp,fontWeight=FontWeight.Bold,color=visible(pal.ink,pal.surface))
                    Text(if(mode==MATERIAL) names[mode] else "Juice ${if(mode<3)1 else 2} · ${names[mode]}",fontSize=11.sp,color=visible(pal.muted,pal.surface))
                }
            }
            samples.forEach { l ->
                val h=highlight(a,pal,l)
                val base=if(editorial(mode))pal.bg else pal.surface
                val bg=if(h.marked&&h.style!=1)lerp(base,h.color,.07f+h.strength/100f*.28f)else base
                val shape=if(editorial(mode))RoundedCornerShape(6.dp) else if(expressive(mode))RoundedCornerShape(14.dp,7.dp,14.dp,14.dp)else RoundedCornerShape(12.dp)
                val border=if(h.marked&&h.style!=2)BorderStroke((if(h.strength>78)3 else if(h.strength<25)1 else 2).dp,h.color)
                    else if(glass(mode))BorderStroke(1.dp,pal.line)else null
                Surface(shape=shape,color=if(editorial(mode)&&(!h.marked||h.style==1))Color.Transparent else if(glass(mode))bg.copy(alpha=.8f)else bg,border=border,modifier=Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal=if(expanded)16.dp else 10.dp,vertical=if(expanded)14.dp else 7.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                        Text(l.start,fontSize=11.sp,color=visible(h.color,bg),fontWeight=FontWeight.Bold)
                        Column(Modifier.weight(1f)) {
                            Text(l.title,fontSize=13.sp,color=visible(pal.ink,bg),maxLines=1,overflow=TextOverflow.Ellipsis)
                            if(a.getPreferences(0).getBoolean("showLessonType",true))Text(l.shortType,fontSize=10.sp,color=visible(pal.muted,bg))
                            if(expanded && l.room.isNotBlank())Text("Ауд. ${l.room}",fontSize=12.sp,color=visible(pal.muted,bg))
                        }
                    }
                }
            }
            StateLabel(a,"Сейчас",visible(pal.ink,pal.bg),true)
            if(expanded)Progress(.48f,pal.accent,pal.line)
        }
        }
    }
}
