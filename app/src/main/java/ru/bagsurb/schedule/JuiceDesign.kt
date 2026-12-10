package ru.bagsurb.schedule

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

/**
 * Native schedule concepts adapted from both supplied Juice prototypes.
 * No demo schedule, synthetic status bar, WebView or placeholder navigation.
 */
internal object JuiceDesign {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    private val ru = Locale.forLanguageTag("ru")
    private val shortDate = DateTimeFormatter.ofPattern("d MMMM", ru)
    private val weekday = DateTimeFormatter.ofPattern("EEEE", ru)
    private val names = listOf("Liquid Glass", "Expressive", "Editorial", "Expressive", "Liquid Glass", "Editorial", "Исходный Compose")
    private val shortDays = listOf("Пн","Вт","Ср","Чт","Пт","Сб")
    @Suppress("UNUSED_PARAMETER")
    fun mode(a: MainActivity, revision: Int): Int = a.getPreferences(0).getInt("juiceMode",3).coerceIn(0,6)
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

    @Composable fun Settings(a: MainActivity, revision: Int) {
        var open by remember { mutableStateOf(false) }
        val mode = mode(a,revision)
        Text("Дизайн расписания",fontSize=18.sp,color=Color(a.ink))
        OutlinedButton(onClick={open=true},modifier=Modifier.fillMaxWidth()) {
            Text(if(mode==6) names[mode] else "Juice ${if(mode<3) 1 else 2} · ${names[mode]}")
        }
        Text("Палитра макета или текущая тема приложения",fontSize=12.sp,color=Color(a.muted))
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
        Box(Modifier.fillMaxSize().then(if(pal.ref)Modifier.background(pal.bg) else Modifier)) {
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
        // A timetable is chronological, even when a lesson is highlighted.
        val ordered = list.sortedWith(compareBy<Lesson> { minutes(it.start) ?: Int.MAX_VALUE }.thenBy { it.pair })
        val isToday = day == now.toLocalDate()
        val minute = now.hour * 60 + now.minute
        val upcoming = if(isToday) ordered.indexOfFirst { (minutes(it.start) ?: Int.MIN_VALUE) > minute } else -1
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
            val hero = !weekly && !editorial(mode) && active
            val shown=lesson.copy(teacher=if(prefs.getBoolean("showTeacher",true))lesson.teacher else "",
                type=lesson.type)
            val countdown=if(prefs.getBoolean("lessonCountdown",false) && isToday && validTime)
                when { active -> "До конца: ${end!!-minute} мин"; minute<start!! -> "До начала: ${start-minute} мин"; else -> "" } else ""
            Box(Modifier.fillMaxWidth().graphicsLayer { alpha=if(!weekly && completed && past==1) .55f else 1f }) {
                Tile(a,mode,pal,shown,hero=hero,state=state,progress=progress,countdown=countdown) { detail(lesson) }
            }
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
        Text("Индикатор текущей пары",fontSize=18.sp,color=Color(a.ink))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Выкл.","Статичный","Пульсация").forEachIndexed { index,label ->
                SegmentedButton(selected=mode==index,onClick={
                    p.edit().putInt("liveIndicatorMode",index).apply();onChanged()
                },shape=SegmentedButtonDefaults.itemShape(index,3)) { Text(label,maxLines=1,fontSize=12.sp) }
            }
        }
        StateLabel(a,"Сейчас",Color(a.ink),true)
        Text("Светящаяся точка рядом с текущей парой.",fontSize=12.sp,color=Color(a.muted))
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
                    Text(if(mode==6)"Compose" else "Juice ${if(mode<3)1 else 2}",fontSize=10.sp,color=visible(pal.muted,pal.surface))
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
                    Text("Juice ${if(mode<3)1 else 2} · ${names[mode]}",fontSize=11.sp,color=visible(pal.muted,pal.surface))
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
