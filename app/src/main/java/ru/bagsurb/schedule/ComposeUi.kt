package ru.bagsurb.schedule

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.widthIn
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.window.Dialog

import androidx.compose.material3.ButtonDefaults

import android.content.SharedPreferences
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.key
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialSegmentedChoices(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val press = rememberPressFeedback()
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                selected = selectedIndex == index,
                onClick = { if (index != selectedIndex) { press(); onSelect(index) } },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                label = { Text(label, fontSize = 12.sp, maxLines = 2, textAlign = TextAlign.Center) }
            )
        }
    }
}

private val LocalExternalRevision = staticCompositionLocalOf { 0 }

private fun bagsuColorScheme(a: MainActivity): ColorScheme {
    val dark = a.isDarkTheme(a.getPreferences(0))
    val primary = Color(a.accent)
    val secondary = Color(a.secondaryAccent)
    val tertiary = Color(a.tone(a.secondaryAccent, a.accent, 0.5f))
    val surface = Color(a.card)
    val surfaceVariant = Color(a.tone(a.card, a.ink, if (dark) 0.16f else 0.08f))
    val outline = Color(a.tone(a.card, a.ink, if (dark) 0.42f else 0.34f))

    return if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(a.contrast(a.accent)),
            primaryContainer = Color(a.tone(a.card, a.accent, 0.38f)),
            onPrimaryContainer = Color(a.ink),
            secondary = secondary,
            onSecondary = Color(a.contrast(a.secondaryAccent)),
            secondaryContainer = Color(a.tone(a.card, a.secondaryAccent, 0.36f)),
            onSecondaryContainer = Color(a.ink),
            tertiary = tertiary,
            onTertiary = Color(a.contrast(tertiary.toArgb())),
            background = Color(a.bg),
            onBackground = Color(a.ink),
            surface = surface,
            onSurface = Color(a.ink),
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = Color(a.muted),
            outline = outline,
            outlineVariant = Color(a.tone(a.card, a.ink, 0.24f)),
            surfaceTint = primary,
            inverseSurface = Color(a.ink),
            inverseOnSurface = Color(a.bg),
            inversePrimary = secondary
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color(a.contrast(a.accent)),
            primaryContainer = Color(a.tone(a.card, a.accent, 0.24f)),
            onPrimaryContainer = Color(a.ink),
            secondary = secondary,
            onSecondary = Color(a.contrast(a.secondaryAccent)),
            secondaryContainer = Color(a.tone(a.card, a.secondaryAccent, 0.22f)),
            onSecondaryContainer = Color(a.ink),
            tertiary = tertiary,
            onTertiary = Color(a.contrast(tertiary.toArgb())),
            background = Color(a.bg),
            onBackground = Color(a.ink),
            surface = surface,
            onSurface = Color(a.ink),
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = Color(a.muted),
            outline = outline,
            outlineVariant = Color(a.tone(a.card, a.ink, 0.18f)),
            surfaceTint = primary,
            inverseSurface = Color(a.ink),
            inverseOnSurface = Color(a.bg),
            inversePrimary = secondary
        )
    }
}
private val SmoothEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val OvershootEase = CubicBezierEasing(0.22f, 1.35f, 0.36f, 1f)

/** Compose screens share the existing Java data layer, backdrop, and persisted theme model. */
internal object ComposeUi {
    private val externalRevision = mutableIntStateOf(0)

    @JvmStatic
    fun bumpRevision() {
        externalRevision.intValue++
    }

    private enum class Screen { Schedule, Changes, Settings }

    fun root(a: MainActivity): View = host(a, "compose_root") {
        val revision = LocalExternalRevision.current
        val screen = if (a.editing) Screen.Settings else if (a.changesPage) Screen.Changes else Screen.Schedule
        val holder = rememberSaveableStateHolder()
        val duration = when(a.getPreferences(0).getInt("motionLevel", 0)) { 1 -> 140; 2 -> 0; else -> 260 }
        BackHandler(enabled = screen != Screen.Schedule) { a.returnToSchedule() }
        AnimatedContent(targetState = screen, contentKey = { it.name }, modifier = Modifier.fillMaxSize().clipToBounds(),
            transitionSpec = {
                val dir = if (targetState == Screen.Schedule) -1 else 1
                (fadeIn(tween(duration, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(duration, easing = FastOutSlowInEasing)) { dir * it / 5 })
                    .togetherWith(fadeOut(tween(duration)) +
                        slideOutHorizontally(tween(duration, easing = FastOutSlowInEasing)) { -dir * it / 5 })
            }, label = "rootNavigation") { target ->
            holder.SaveableStateProvider(target.name) {
                when(target) {
                    Screen.Schedule -> JuiceDesign.Schedule(a, revision)
                    Screen.Changes -> ChangesScreen(a)
                    Screen.Settings -> SettingsScreen(a)
                }
            }
        }
    }

    @JvmStatic
    fun schedule(a: MainActivity): View = host(a, "compose_schedule") {
        val revision = LocalExternalRevision.current
        JuiceDesign.Schedule(a, revision)
    }

    @JvmStatic
    fun changes(a: MainActivity): View = host(a, "compose_changes") { ChangesScreen(a) }

    @JvmStatic
    fun settings(a: MainActivity): View = host(a, "compose_settings") { SettingsScreen(a) }

    private fun host(a: MainActivity, viewTag: String, content: @Composable () -> Unit): ComposeView =
        ComposeView(a).apply {
            tag = viewTag
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val extRev = externalRevision.intValue
                val baseStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.SansSerif,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                )
                MaterialTheme(colorScheme = bagsuColorScheme(a)) {
                    CompositionLocalProvider(LocalExternalRevision provides extRev) {
                        ProvideTextStyle(baseStyle) {
                            content()
                        }
                    }
                }
            }
        }
}



private fun cardBorder(a: MainActivity): BorderStroke? =
    if (a.getPreferences(0).getInt("themeContrast", 50) >= 65) {
        BorderStroke(1.dp, Color((a.accent and 0x00ffffff) or 0x33000000))
    } else {
        null
    }

private fun fontWeightForSize(a: MainActivity, sizeSp: Int): FontWeight =
    if (sizeSp >= 18 && a.getPreferences(0).getBoolean("fontClear", false)) {
        FontWeight.Medium
    } else {
        FontWeight.Normal
    }

@Composable
private fun Modifier.javaRippleClick(
    a: MainActivity,
    cornerRadiusDp: Int = 16,
    circle: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    contentDesc: String? = null,
    onClick: () -> Unit
): Modifier {
    val press = rememberPressFeedback(a)
    val rippleColor = if (a.editing) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = .14f)
    } else if (!circle && selected) {
        if (a.contrast(a.accent) == -1) Color(0x22ffffff) else Color(0x14000000)
    } else {
        Color((a.accent and 0x00ffffff) or (if (a.contrast(a.bg) == -1) 0x24000000 else 0x16000000))
    }
    val shape = if (circle) CircleShape else RoundedCornerShape(cornerRadiusDp.dp)
    val base = if (contentDesc != null) {
        this.semantics { contentDescription = contentDesc }
    } else {
        this
    }
    return base
        .clip(shape)
        .clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = !circle, color = rippleColor),
            onClick = { press(); onClick() }
        )
}

internal fun Modifier.verticalFadingEdges(edgeHeight: Dp = 18.dp): Modifier =
    this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            val edgePx = edgeHeight.toPx().coerceAtMost(size.height * 0.45f)
            if (edgePx > 1f && size.height > 2f) {
                val topFrac = (edgePx / size.height).coerceIn(0f, 0.45f)
                val botFrac = (1f - topFrac).coerceIn(0.55f, 1f)
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        topFrac to Color.Black,
                        botFrac to Color.Black,
                        1f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
        }

@Composable
private fun FancyScrollbar(
    a: MainActivity,
    scrollState: ScrollState,
    topPad: Dp,
    bottomPad: Dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val minDiffPx = with(density) { 6.dp.toPx() }
    val canScroll = scrollState.maxValue > minDiffPx
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(scrollState.value, scrollState.isScrollInProgress, scrollState.maxValue) {
        if (!canScroll) {
            visible = false
            return@LaunchedEffect
        }
        visible = true
        if (!scrollState.isScrollInProgress) {
            delay(900L)
            visible = false
        }
    }

    val thumbAlpha by animateFloatAsState(
        targetValue = if (visible && canScroll) 1f else 0f,
        animationSpec = tween(durationMillis = if (visible) 110 else 320, easing = FastOutSlowInEasing),
        label = "scrollbarAlpha"
    )

    if (thumbAlpha <= 0.01f || !canScroll) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val barTop = topPad.toPx()
        val barBot = size.height - bottomPad.toPx()
        val trackH = barBot - barTop
        if (trackH <= 24.dp.toPx()) return@Canvas

        val barW = 4.dp.toPx()
        val right = size.width - 5.dp.toPx()
        val left = right - barW
        val radius = CornerRadius(barW / 2f, barW / 2f)

        val tAlpha = (0x28 * thumbAlpha).roundToInt().coerceIn(0, 255)
        drawRoundRect(
            color = Color((a.ink and 0x00ffffff) or (tAlpha shl 24)),
            topLeft = Offset(left, barTop),
            size = Size(barW, trackH),
            cornerRadius = radius
        )

        val viewH = size.height
        val contentH = viewH + scrollState.maxValue.toFloat()
        val minThumbH = 32.dp.toPx()
        val thumbH = max(minThumbH, min(trackH, trackH * (viewH / contentH)))
        val ratio = (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        val thumbTop = barTop + (trackH - thumbH) * ratio

        val aAlpha = (0xd8 * thumbAlpha).roundToInt().coerceIn(0, 255)
        drawRoundRect(
            color = Color((a.accent and 0x00ffffff) or (aAlpha shl 24)),
            topLeft = Offset(left, thumbTop),
            size = Size(barW, thumbH),
            cornerRadius = radius
        )
    }
}



@Composable
private fun HeaderGlyphGear(
    accent: Int,
    updateAvailable: Boolean = false,
    strokeWidth: Float = 1.8f,
    outerR: Float = 10f,
    innerR: Float = 7.8f,
    centerR: Float = 3.2f,
    fitToView: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = if (fitToView) min(size.width, size.height) / 24f else 24.dp.toPx() / 24f
        translate(size.width / 2f, size.height / 2f) {
            scale(s, s, pivot = Offset.Zero) {
                val path = Path()
                for (i in 0 until 8) {
                    for (j in 0 until 4) {
                        val a = (i * 45.0 + j * 11.25 - 90.0) * PI / 180.0
                        val r = if (j == 1 || j == 2) outerR else innerR
                        val px = (cos(a) * r).toFloat()
                        val py = (sin(a) * r).toFloat()
                        if (i == 0 && j == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                }
                path.close()
                drawPath(
                    path,
                    Color(accent),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(
                    Color(accent),
                    radius = centerR,
                    center = Offset.Zero,
                    style = Stroke(width = strokeWidth)
                )
                if (updateAvailable) {
                    drawCircle(Color(accent), radius = 2.4f, center = Offset(10f, -10f))
                }
            }
        }
    }
}



@Composable
private fun BackChevronGlyph(color: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.22f)
            lineTo(w * 0.32f, h * 0.5f)
            lineTo(w * 0.62f, h * 0.78f)
        }
        drawPath(
            path,
            Color(color),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}





@Composable
private fun BackPill(a: MainActivity, label: String, onClick: () -> Unit) {
    val press = rememberPressFeedback(a)
    TextButton(
        onClick = { press(); onClick() },
        colors = ButtonDefaults.textButtonColors(containerColor = Color(a.card).copy(alpha = 1f)),
        border = BorderStroke(1.dp, Color(a.muted).copy(alpha = .25f)),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        BackChevronGlyph(color = MaterialTheme.colorScheme.primary.toArgb(), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = label, maxLines = 1)
    }
}

@Composable
private fun ActionPillButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val press = rememberPressFeedback()
    FilledTonalButton(
        onClick = { press(); onClick() },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(text = label, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FrostedHeaderAndBottomFade(
    a: MainActivity,
    insetTop: Dp,
    insetBottom: Dp
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top translucent fade under header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(insetTop + 82.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color((a.bg and 0x00ffffff) or 0xd8000000.toInt()),
                        0.64f to Color((a.bg and 0x00ffffff) or 0x84000000.toInt()),
                        1f to Color(a.bg and 0x00ffffff)
                    )
                )
        )
        // Bottom subtle fade
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(insetBottom + 20.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color(a.bg2 and 0x00ffffff),
                        1f to Color((a.bg2 and 0x00ffffff) or 0x48000000)
                    )
                )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangesScreen(a: MainActivity) {
    @Suppress("UNUSED_VARIABLE")
    val extRev = LocalExternalRevision.current
    val density = LocalDensity.current
    val insetLeft = with(density) { a.insetLeft.toDp() }
    val insetTop = with(density) { a.insetTop.toDp() }
    val insetRight = with(density) { a.insetRight.toDp() }
    val insetBottom = with(density) { a.insetBottom.toDp() }

    val p = Data.prefs(a)
    val historyStr = p.getString("history", "[]")
    val history = remember(historyStr) {
        runCatching { LessonChanges.cleanHistory(JSONArray(historyStr)) }.getOrElse { JSONArray() }
    }
    val status = SyncStatus.display(a)
    val lastCheck = p.getLong("lastCheck", 0L)
    val lastChanges = LessonChanges.lastCount(p, history)
    val scrollState = rememberScrollState()
    val pullState = rememberPullToRefreshState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        PullToRefreshBox(isRefreshing = a.busy, onRefresh = { a.sync() }, state = pullState,
            modifier = Modifier.fillMaxSize().padding(top = insetTop + 60.dp),
            indicator = {
                PullRefreshPill(pullState.distanceFraction, a.busy, Color(a.card), Color(a.ink), Modifier.align(Alignment.TopCenter))
            }) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = pullRefreshSpace(pullState.distanceFraction, a.busy))
                .verticalFadingEdges(14.dp)
                .verticalScroll(scrollState)
                .padding(
                    start = 20.dp + insetLeft,
                    top = 18.dp,
                    end = 20.dp + insetRight,
                    bottom = insetBottom + 36.dp
                )
        ) {
            Text(
                text = "Изменения",
                fontSize = 30.sp,
                fontWeight = fontWeightForSize(a, 30),
                color = Color(a.ink)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (a.busy) "Проверяем расписание…" else status,
                fontSize = 14.sp,
                color = Color(a.muted)
            )
            Spacer(Modifier.height(12.dp))
            if (!a.busy && lastCheck > 0L && !status.startsWith("Ошибка")) {
                Text(
                    text = if (lastChanges == 0) {
                        "При последней проверке изменений не найдено"
                    } else {
                        "Последняя проверка: изменений $lastChanges"
                    },
                    fontSize = 15.sp,
                    color = Color(a.accent)
                )
                Spacer(Modifier.height(12.dp))
            }
            ActionPillButton(label = "Проверить сейчас") { a.sync() }
            Spacer(Modifier.height(12.dp))

            if (history.length() == 0) {
                Text(
                    text = "История пока пуста. Здесь появятся изменения после следующих успешных проверок.",
                    fontSize = 16.sp,
                    color = Color(a.muted)
                )
                Spacer(Modifier.height(12.dp))
            } else {
                for (day in LessonChanges.grouped(history)) {
                    val dateLabel = runCatching {
                        Data.date(LocalDate.parse(day.date))
                    }.getOrDefault(day.date).replaceFirstChar { it.uppercase() }
                    Surface(
                        color = Color(a.card),
                        shape = RoundedCornerShape(20.dp),
                        border = cardBorder(a),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(dateLabel, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Color(a.accent))
                            day.batches.forEachIndexed { batchIndex, batch ->
                                if (batchIndex > 0) androidx.compose.material3.HorizontalDivider(color = Color(a.muted).copy(alpha = .25f))
                                batch.groups.forEachIndexed { groupIndex, group ->
                                    if (groupIndex > 0) androidx.compose.material3.HorizontalDivider(color = Color(a.muted).copy(alpha = .18f))
                                    val detail = group.detail
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(LessonChanges.pairLabel(group.pairs) + " · " + LessonChanges.heading(detail),
                                            fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(a.accent))
                                        val scale = UiPreferences.density(a)
                                        if (detail.title.isNotBlank()) Text(detail.title, fontSize = (16*scale).sp,
                                            fontWeight = FontWeight.SemiBold, color = Color(a.ink))
                                        if (detail.kind == "Изменено") {
                                            detail.fields.forEach { field ->
                                                val name = when(field.label) { "Аудитория" -> "Ауд."; "Преподаватель" -> "Преп."; "Тип занятия" -> "Тип"; else -> field.label }
                                                val missing = if(field.label == "Аудитория") "не указана" else "не указано"
                                                Text(buildAnnotatedString {
                                                    withStyle(SpanStyle(color = Color(a.ink))) { append("$name: ") }
                                                    withStyle(SpanStyle(color = Color(a.muted), textDecoration = TextDecoration.LineThrough)) {
                                                        append(field.before.ifBlank { missing })
                                                    }
                                                    withStyle(SpanStyle(color = Color(a.muted))) { append(" → ") }
                                                    withStyle(SpanStyle(color = Color(UiPreferences.readable(a.accent,a.card,4.5)), fontWeight = FontWeight.Bold)) {
                                                        append(field.after.ifBlank { missing })
                                                    }
                                                }, fontSize = (13*scale).sp, lineHeight = (18*scale).sp)
                                            }
                                        } else {
                                            val summary = if (detail.kind == "Добавлено") detail.newSummary else detail.oldSummary
                                            summary.lines().filter { it.isNotBlank() && !(detail.title.isNotBlank() && it.startsWith("Предмет:")) }
                                                .forEach { Text(it, fontSize = (13*scale).sp, color = Color(a.muted)) }
                                        }
                                    }
                                }
                                if (batch.time.isNotBlank()) Text(
                                    "Проверено: " + batch.time, fontSize = 12.sp, color = Color(a.muted)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        }
        FancyScrollbar(
            a = a,
            scrollState = scrollState,
            topPad = insetTop + 74.dp,
            bottomPad = max(12f, insetBottom.value + 12f).dp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .padding(
                    start = 20.dp + insetLeft,
                    top = insetTop + 12.dp,
                    end = 20.dp + insetRight,
                    bottom = 10.dp
                )
        ) {
            BackPill(a, label = "Расписание") {
                a.changesPage = false
                a.pendingPageAnim = -1
                a.show()
            }
        }
    }
}

private data class ColorPickerRequest(
    val title: String,
    val initialColor: Int,
    val onColor: (Int) -> Unit,
    val onDone: () -> Unit,
    val onNeutralReset: (() -> Unit)? = null,
    val previewKey: String? = null
)

private enum class SettingsCategory(val title: String, val icon: ImageVector) {
    Menu("Настройки", Icons.Default.Settings),
    Personalization("Персонализация", Icons.Default.Palette),
    Schedule("Расписание и карточки", Icons.Default.DateRange),
    Behavior("Поведение и отклик", Icons.Default.Vibration),
    Data("Профили и данные", Icons.Default.Folder)
}

private val themeLabels = listOf("Система", "Белая", "Чёрная")
private val densityLabels = listOf("Компактно", "Обычно", "Крупно")
private val motionLabels = listOf("Плавные", "Быстрые", "Минимум")

private fun settingsColorScheme(dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        background = Color(0xff10100e), surface = Color(0xff20201e),
        surfaceVariant = Color(0xff2a2a27), onBackground = Color(0xfff7f6ef),
        onSurface = Color(0xfff7f6ef), onSurfaceVariant = Color(0xffc7c7bf),
        primary = Color(0xff93dbc4), onPrimary = Color(0xff12241e),
        secondaryContainer = Color(0xff2b4740), onSecondaryContainer = Color(0xffe6f4ed),
        outline = Color(0xff8d9189), outlineVariant = Color(0xff3d3f39)
    )
} else {
    lightColorScheme(
        background = Color(0xfffffdf7), surface = Color.White,
        surfaceVariant = Color(0xffeee9e3), onBackground = Color(0xff10100e),
        onSurface = Color(0xff10100e), onSurfaceVariant = Color(0xff62655e),
        primary = Color(0xff17664f), onPrimary = Color.White,
        secondaryContainer = Color(0xffd0eee2), onSecondaryContainer = Color(0xff123c31),
        outline = Color(0xff73766d), outlineVariant = Color(0xffe6e2e0)
    )
}

@Composable
private fun SettingsScreen(a: MainActivity) {
    val rev = LocalExternalRevision.current
    val p = a.getPreferences(0)
    val dark = a.isDarkTheme(p)
    val density = LocalDensity.current
    val left = with(density) { a.insetLeft.toDp() }
    val right = with(density) { a.insetRight.toDp() }
    val top = with(density) { a.insetTop.toDp() }
    val bottom = with(density) { a.insetBottom.toDp() }
    var category by rememberSaveable { mutableStateOf(SettingsCategory.Menu) }
    val preview = remember { SettingsPreviewState() }
    val scrolls = rememberSaveableStateHolder()
    var picker by remember { mutableStateOf<ColorPickerRequest?>(null) }
    var gradientDialog by remember { mutableStateOf(false) }
    var gearAnimation by remember { mutableIntStateOf(0) }

    fun refresh() {
        a.loadTheme()
        preview.changed()
        ComposeUi.bumpRevision()
    }

    fun back() {
        if (category == SettingsCategory.Menu) a.returnToSchedule()
        else category = SettingsCategory.Menu
    }

    BackHandler(enabled = a.editing && category != SettingsCategory.Menu) { back() }
    MaterialTheme(colorScheme = settingsColorScheme(dark)) {
        CompositionLocalProvider(LocalSettingsPreview provides preview) {
            val scheme = MaterialTheme.colorScheme
            val press = rememberPressFeedback(a)
            Surface(color = scheme.background, contentColor = scheme.onBackground, modifier = Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(start = left, end = right), contentAlignment = Alignment.TopCenter) {
                    val previewHeight = (LocalConfiguration.current.screenHeightDp.dp * .42f).coerceAtMost(290.dp)
                    AnimatedContent(
                        targetState = category, modifier = Modifier.widthIn(max = 616.dp).fillMaxSize().clipToBounds(),
                        transitionSpec = {
                            val duration = UiPreferences.motion(a)
                            val direction = if (targetState == SettingsCategory.Menu) -1 else 1
                            (fadeIn(tween(duration)) + slideInHorizontally(tween(duration)) { direction * it / 6 })
                                .togetherWith(fadeOut(tween(duration)) + slideOutHorizontally(tween(duration)) { -direction * it / 6 })
                        },
                        label = "settingsNavigation"
                    ) { page ->
                        scrolls.SaveableStateProvider(page.name) {
                            Column(Modifier.fillMaxSize().padding(top = top, bottom = bottom)) {
                                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(72.dp)) {
                                    IconButton(onClick = { press(); back() }, modifier = Modifier.align(Alignment.CenterStart)) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                                    }
                                    Text(page.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center).padding(horizontal = 48.dp))
                                }
                                if (page == SettingsCategory.Personalization || page == SettingsCategory.Schedule) {
                                    SettingsLivePreview(a, rev, preview, previewHeight, Modifier.padding(horizontal = 16.dp))
                                }
                                Column(
                                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    when (page) {
                                        SettingsCategory.Menu -> SettingsCategoryMenu(a) { next -> category = next }
                                        SettingsCategory.Personalization -> {
                                            SettingsSection("Варианты дизайна") { JuiceDesign.Settings(a, rev, ::refresh) }
                                            SettingsSection("Тема и цвета") { ThemeControlsSection(a, p, dark, { picker = it }, ::refresh) }
                                            SettingsSection("Стиль фона и градиент") {
                                                BackgroundControlsSection(a, p, dark, gearAnimation, { gearAnimation = 0 },
                                                    { gearAnimation = it }, { gradientDialog = true }, { picker = it }, ::refresh)
                                            }
                                            SettingsSection("Шрифт расписания") { FontControls(a, ::refresh) }
                                        }
                                        SettingsCategory.Schedule -> SettingsSection("Отображение расписания") {
                                            LessonControlsSection(a, p, { picker = it }, ::refresh)
                                        }
                                        SettingsCategory.Behavior -> SettingsSection("Поведение и отклик") {
                                            SettingsChoice(a, "Анимации", "motionLevel", motionLabels, onChanged = ::refresh)
                                            SettingsToggle(a, "Вибрация при нажатиях", "haptics", false, ::refresh)
                                        }
                                        SettingsCategory.Data -> SettingsSection("Данные приложения") {
                                            Text("Расписание и история изменений сохраняются на устройстве.",
                                                color = scheme.onSurfaceVariant)
                                            ActionPillButton(label = "Проверить обновления приложения") { AppUpdate.check(a, true) }
                                            if (AppUpdate.available(a)) {
                                                ActionPillButton(label = AppUpdate.label(a)) { AppUpdate.action(a) }
                                            }
                                            Text("Версия", fontWeight = FontWeight.SemiBold)
                                            Text(AppUpdate.info(a), color = scheme.onSurfaceVariant, fontSize = 13.sp)
                                        }
                                    }
                                }
                                if (page == SettingsCategory.Menu) SettingsBottomNavigation(a)
                            }
                        }
                    }
                }
            }

            picker?.let { request ->
                ColorPickerDialog(a, request, onLiveUpdated = { color ->
                    request.previewKey?.let { preview.update(it, color) }
                }, onDismiss = {
                    picker = null
                    request.onDone()
                    preview.finish()
                    refresh()
                })
            }
            if (gradientDialog) {
                GradientAngleDialog(a, p, onAngleChanged = { preview.update("gradientAngle", it) }, onDismiss = {
                    gradientDialog = false
                    preview.finish()
                    refresh()
                    Widget.refresh(a)
                })
            }
        }
    }
}

@Composable
private fun SettingsCategoryMenu(a: MainActivity, navigate: (SettingsCategory) -> Unit) {
    LocalExternalRevision.current
    val p = a.getPreferences(0)
    val scheme = MaterialTheme.colorScheme
    val press = rememberPressFeedback(a)
    val start = if (p.getBoolean("startWeek", false)) "Неделя" else "День"
    val animation = motionLabels[p.getInt("motionLevel", 0).coerceIn(motionLabels.indices)]
    val vibration = if (p.getBoolean("haptics", false)) "вибрация вкл." else "вибрация выкл."
    val entries = listOf(
        SettingsCategory.Personalization to "${JuiceDesign.names[JuiceDesign.mode(a)]} · ${themeLabels[a.getThemeMode(p)]}",
        SettingsCategory.Schedule to "$start · ${densityLabels[p.getInt("cardDensity", 1).coerceIn(densityLabels.indices)]}",
        SettingsCategory.Behavior to "$animation · $vibration",
        SettingsCategory.Data to AppUpdate.installedDisplay(a)
    )
    entries.forEachIndexed { index, (category, description) ->
        val badge = listOf(Color(0xfff9b7b3), Color(0xff71dabb), Color(0xffb8cbd9), scheme.surfaceVariant)[index]
        Surface(
            onClick = { press(); navigate(category) }, shape = RoundedCornerShape(22.dp),
            color = scheme.surface, modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.defaultMinSize(minHeight = 76.dp).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(badge), contentAlignment = Alignment.Center) {
                    Icon(category.icon, null, tint = if (index == 3) scheme.onSurface else Color(0xff10100e),
                        modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(category.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(description, color = scheme.onSurfaceVariant, fontSize = 13.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SettingsBottomNavigation(a: MainActivity) {
    val scheme = MaterialTheme.colorScheme
    val press = rememberPressFeedback(a)
    HorizontalDivider(color = scheme.outlineVariant)
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        TextButton(onClick = { press(); a.returnToSchedule() }) {
            Icon(Icons.Default.DateRange, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Расписание", fontSize = 11.sp)
        }
        TextButton(onClick = { press(); a.showChanges() }) {
            Icon(Icons.Default.History, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Изменения", fontSize = 11.sp)
        }
        Row(Modifier.defaultMinSize(minHeight = 48.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(Icons.Default.Settings, null, modifier = Modifier.size(16.dp))
            Text("Настройки", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SettingsLivePreview(a: MainActivity, revision: Int, state: SettingsPreviewState, maxHeight: Dp, modifier: Modifier) {
    val trigger = state.trigger
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(trigger) { visible = true }
    val duration = UiPreferences.motion(a)
    AnimatedVisibility(visible, modifier = modifier.fillMaxWidth(),
        enter = slideInVertically(tween(duration)) { -it / 4 } + fadeIn(tween(duration))) {
        Column(Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())) {
            JuiceDesign.AutoPreview(a, revision, state.draft, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(color = scheme.surface, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun SettingsChoice(
    a: MainActivity, label: String, key: String, options: List<String>, default: Int = 0, onChanged: () -> Unit
) {
    LocalExternalRevision.current
    val p = a.getPreferences(0)
    Text(label, fontSize = 14.sp)
    MaterialSegmentedChoices(options, p.getInt(key, default).coerceIn(options.indices)) {
        p.edit().putInt(key, it).apply()
        onChanged()
    }
}

@Composable
private fun SettingsToggle(a: MainActivity, label: String, key: String, default: Boolean, onChanged: () -> Unit) {
    LocalExternalRevision.current
    val p = a.getPreferences(0)
    val enabled = p.getBoolean(key, default)
    val press = rememberPressFeedback(a)
    fun change(value: Boolean) {
        if (!enabled && key == "haptics") {
            p.edit().putBoolean(key, value).apply()
            press()
        } else {
            press()
            p.edit().putBoolean(key, value).apply()
        }
        onChanged()
    }
    Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).clickable { change(!enabled) },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = { change(it) })
    }
}

@Composable
private fun FontControls(a: MainActivity, onChanged: () -> Unit) {
    LocalExternalRevision.current
    val selected = ScheduleFont.selection(a)
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val openFont = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            error = null
            scope.launch {
                try {
                    ScheduleFont.import(a, uri)
                    onChanged()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    error = "Не удалось открыть шрифт. Выберите файл TTF или OTF до 16 МБ."
                } finally {
                    busy = false
                }
            }
        }
    }
    val press = rememberPressFeedback(a)
    val chooseFile = { openFont.launch(arrayOf("font/*", "application/octet-stream",
        "application/x-font-ttf", "application/x-font-otf", "application/x-font-opentype",
        "application/vnd.ms-opentype", "application/font-sfnt")) }
    ScheduleFont.names.forEachIndexed { index, name ->
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            .selectable(selected == index, enabled = !busy, role = Role.RadioButton) {
                press()
                if (index == ScheduleFont.CUSTOM && !ScheduleFont.hasCustom(a)) chooseFile()
                else { ScheduleFont.select(a, index); onChanged() }
            }, verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected == index, onClick = null, modifier = Modifier.padding(end = 12.dp))
            Text(name, fontSize = 14.sp)
        }
    }
    if (ScheduleFont.hasCustom(a)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { press(); chooseFile() }, enabled = !busy) { Text("Заменить файл") }
            TextButton(onClick = { press(); ScheduleFont.reset(a); onChanged() }, enabled = !busy) { Text("Сбросить шрифт") }
        }
    }
    if (busy) Text("Загрузка шрифта…", color = MaterialTheme.colorScheme.onSurfaceVariant)
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
}

@Composable
private fun LiveIndicatorControls(a: MainActivity, onOpenColorPicker: (ColorPickerRequest) -> Unit, onChanged: () -> Unit) {
    LocalExternalRevision.current
    val p = a.getPreferences(0)
    SettingsChoice(a, "Индикатор текущей пары", "liveIndicatorMode", listOf("Выкл.", "Статичный", "Пульсация"), 2, onChanged)
    val selected = UiPreferences.liveColor(a)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("Зелёный" to UiPreferences.DEFAULT_LIVE_COLOR, "Голубой" to 0xff5eb9ff.toInt(),
            "Янтарный" to 0xffffb454.toInt(), "Розовый" to 0xffed84b9.toInt()).forEach { (name, color) ->
            Box(Modifier.size(44.dp).clip(CircleShape).javaRippleClick(a, circle = true,
                contentDesc = name + if (selected == color) ", выбран" else "") {
                p.edit().putInt("liveIndicatorColor", color).apply()
                onChanged()
            }, contentAlignment = Alignment.Center) {
                Spacer(Modifier.size(24.dp).background(Color(color), CircleShape)
                    .then(if (selected == color) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier))
            }
        }
        ColorChip(a, "Свой цвет", selected) {
            onOpenColorPicker(ColorPickerRequest("Цвет индикатора", selected,
                onColor = { p.edit().putInt("liveIndicatorColor", it).apply() },
                onDone = onChanged,
                onNeutralReset = if (p.contains("liveIndicatorColor")) {
                    { p.edit().remove("liveIndicatorColor").apply(); onChanged() }
                } else null,
                previewKey = "liveIndicatorColor"))
        }
    }
}

@Composable
private fun ThemeControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    dark: Boolean,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    LocalExternalRevision.current
    val scheme = MaterialTheme.colorScheme
    val themeMode = a.getThemeMode(p)
    val paletteMode = a.getPaletteMode(p)
    val dynamicIdx = p.getInt("dynamicIndex", 0)
    val chosenPreset = p.getInt("paletteChoice", 0).coerceIn(0, a.paletteNames.size - 1)

    Text(
        text = "Тема",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    MaterialSegmentedChoices(
        options = themeLabels,
        selectedIndex = themeMode,
        onSelect = { mode ->
            a.selectThemeMode(mode)
            onChanged()
        }
    )

    Text(
        text = "Из системы и обоев",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    Text(
        text = "Подбирается автоматически под ваши обои и палитру Android.",
        fontSize = 13.sp,
        color = scheme.onSurfaceVariant
    )
    val dyn = a.dynamicPalettes(dark)
    val dynScroll = rememberScrollState()
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(dynScroll)) {
        dyn.forEachIndexed { idx, opt ->
            val sel = paletteMode == MainActivity.PALETTE_DYNAMIC && dynamicIdx == idx
            PaletteItem(
                a = a,
                shortLabel = opt.shortName,
                primary = opt.primary,
                secondary = opt.secondary,
                innerTint = a.circleInnerTint(dark, opt.primary),
                selected = sel,
                contentDesc = opt.name + if (sel) ", выбран" else ""
            ) {
                a.selectDynamicPalette(idx)
                onChanged()
            }
        }
    }

    Text(
        text = "Готовые темы",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    CheckActionPill(
        a = a,
        label = "Фирменная тема БАГСУ",
        selected = paletteMode == MainActivity.PALETTE_PRESET && chosenPreset == MainActivity.BAGSU_INDEX
    ) {
        a.selectPresetPalette(MainActivity.BAGSU_INDEX)
        onChanged()
    }
    Text(
        text = "Цвет меняется и для белой, и для чёрной темы.",
        fontSize = 13.sp,
        color = scheme.onSurfaceVariant
    )
    val presetScroll = rememberScrollState()
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(presetScroll)) {
        a.paletteNames.forEachIndexed { idx, fullName ->
            val pair = (if (dark) a.PALETTE_DARK else a.PALETTE_LIGHT)[idx]
            val sel = paletteMode == MainActivity.PALETTE_PRESET && chosenPreset == idx
            PaletteItem(
                a = a,
                shortLabel = a.paletteShortNames[idx],
                primary = pair[0],
                secondary = pair[1],
                innerTint = a.circleInnerTint(dark, pair[0]),
                selected = sel,
                contentDesc = fullName + if (sel) ", выбран" else ""
            ) {
                a.selectPresetPalette(idx)
                onChanged()
            }
        }
    }

    Text(
        text = "Свои цвета",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    Text(
        text = "Нажмите на элемент, чтобы выбрать точный цвет вручную.",
        fontSize = 13.sp,
        color = scheme.onSurfaceVariant
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            Triple("background", "Фон", if (paletteMode == MainActivity.PALETTE_CUSTOM)
                p.getInt("customBase_background", a.bg) else p.getInt("source_background", a.bg)),
            Triple("surface", "Карточка", p.getInt("source_surface", a.card))
        ).forEach { (key, lbl, initialCol) ->
            ColorChip(
                a = a,
                label = lbl,
                colorValue = initialCol,
                modifier = Modifier.weight(1f)
            ) {
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = lbl,
                        initialColor = initialCol,
                        previewKey = key,
                        onColor = { c ->
                            if (a.getPaletteMode(p) != MainActivity.PALETTE_CUSTOM) a.enterCustomPaletteMode()
                            val ed = p.edit().putInt(key, c).putInt("customBase_$key", c)
                            if (key == "background") {
                                if (a.getBgStyle(p) == MainActivity.BG_GRADIENT) {
                                    a.loadGradientStops(p)?.let { stops ->
                                        stops[0] = c
                                        ed.putString("gradientStops", JSONArray(stops.toList()).toString())
                                    }
                                } else {
                                    ed.putInt("background2", c).putInt("customBase_background2", c)
                                }
                            }
                            ed.apply()
                        },
                        onDone = {
                            Widget.refresh(a)
                            onChanged()
                        }
                    )
                )
            }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            Triple("accent", "Акцент", a.accent),
            Triple("secondaryAccent", "Аудитории", a.secondaryAccent)
        ).forEach { (key, lbl, initialCol) ->
            ColorChip(
                a = a,
                label = lbl,
                colorValue = initialCol,
                modifier = Modifier.weight(1f)
            ) {
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = lbl,
                        initialColor = initialCol,
                        previewKey = key,
                        onColor = { c ->
                            if (a.getPaletteMode(p) != MainActivity.PALETTE_CUSTOM) a.enterCustomPaletteMode()
                            p.edit().putInt(key, c).putInt("customBase_$key", c).apply()
                        },
                        onDone = {
                            Widget.refresh(a)
                            onChanged()
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun BackgroundControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    dark: Boolean,
    gearAnimMode: Int,
    onConsumeGearAnim: () -> Unit,
    onSetGearAnim: (Int) -> Unit,
    onOpenGradientDialog: () -> Unit,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    LocalExternalRevision.current
    val scheme = MaterialTheme.colorScheme
    val bgStyle = a.getBgStyle(p)

    Text(
        text = "Стиль фона",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    MaterialSegmentedChoices(
        options = listOf("В тон", "Градиент", "Мягкий", "Чистый"),
        selectedIndex = bgStyle,
        onSelect = { style ->
            if (style == MainActivity.BG_GRADIENT) {
                onSetGearAnim(if (bgStyle != MainActivity.BG_GRADIENT) 1 else 2)
            }
            a.selectBgStyle(style)
            onChanged()
        }
    )

    if (bgStyle == MainActivity.BG_GRADIENT) {
        val currentStops = a.loadGradientStops(p)
        val activeStops = scheduleBackgroundColors(a, applySaturation = false)
        val curDeg = a.getGradientDegrees(p)

        val gearRot = remember { Animatable(0f) }
        val gearScale = remember { Animatable(1f) }
        val rowAlpha = remember { Animatable(1f) }
        val rowOffsetY = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(gearAnimMode) {
            if (gearAnimMode == 1) {
                rowAlpha.snapTo(0f)
                rowOffsetY.snapTo(10f)
                gearRot.snapTo(-150f)
                gearScale.snapTo(0.6f)
                coroutineScope {
                    launch { rowAlpha.animateTo(1f, tween(240, easing = SmoothEase)) }
                    launch { rowOffsetY.animateTo(0f, tween(270, easing = SmoothEase)) }
                    launch { gearRot.animateTo(0f, tween(420, easing = OvershootEase)) }
                    launch { gearScale.animateTo(1f, tween(420, easing = OvershootEase)) }
                }
                onConsumeGearAnim()
            } else if (gearAnimMode == 2) {
                rowAlpha.snapTo(1f)
                rowOffsetY.snapTo(0f)
                gearScale.snapTo(1f)
                gearRot.animateTo(gearRot.value + 180f, tween(380, easing = SmoothEase))
                onConsumeGearAnim()
            } else {
                rowAlpha.snapTo(1f)
                rowOffsetY.snapTo(0f)
                gearScale.snapTo(1f)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = rowAlpha.value
                    translationY = rowOffsetY.value * density
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Цвета градиента",
                    fontSize = 16.sp,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(scheme.surfaceVariant)
                        .let { m ->
                            m.border(1.dp, scheme.outlineVariant, RoundedCornerShape(14.dp))
                        }
                        .javaRippleClick(
                            a = a,
                            cornerRadiusDp = 14,
                            contentDesc = "Направление и угол градиента: $curDeg°"
                        ) {
                            scope.launch {
                                gearRot.animateTo(gearRot.value + 90f, tween(260, easing = SmoothEase))
                            }
                            onOpenGradientDialog()
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderGlyphGear(
                        accent = scheme.primary.toArgb(),
                        strokeWidth = 1.9f,
                        outerR = 10f,
                        innerR = 7.6f,
                        centerR = 3.1f,
                        fitToView = true,
                        modifier = Modifier
                            .size(15.dp)
                            .graphicsLayer {
                                rotationZ = gearRot.value
                                scaleX = gearScale.value
                                scaleY = gearScale.value
                            }
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$curDeg°",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = scheme.primary,
                        maxLines = 1
                    )
                }
            }

            val stripScroll = rememberScrollState()
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(stripScroll),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeStops.forEachIndexed { stopIdx, stopColor ->
                    val onDel: (() -> Unit)? = if (activeStops.size > 2) {
                        {
                            val next = activeStops.filterIndexed { idx, _ -> idx != stopIdx }.toIntArray()
                            a.saveGradientStops(p, next)
                            Widget.refresh(a)
                            onChanged()
                        }
                    } else null

                    ColorChip(
                        a = a,
                        label = "Цвет ${stopIdx + 1}",
                        colorValue = stopColor
                    ) {
                        val working = activeStops.clone()
                        onOpenColorPicker(
                            ColorPickerRequest(
                                title = "Цвет градиента ${stopIdx + 1}",
                                initialColor = working[stopIdx],
                                previewKey = "gradientStop:$stopIdx",
                                onColor = { c ->
                                    working[stopIdx] = c
                                    a.saveGradientStops(p, working)
                                },
                                onDone = {
                                    Widget.refresh(a)
                                    onChanged()
                                },
                                onNeutralReset = onDel
                            )
                        )
                    }
                }

                if (activeStops.size < 5) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(scheme.surfaceVariant)
                            .let { m ->
                                m.border(1.dp, scheme.outlineVariant, RoundedCornerShape(16.dp))
                            }
                            .javaRippleClick(a = a, cornerRadiusDp = 16) {
                                val last = activeStops.last()
                                val nextColor = a.adaptBackground(a.shiftHue(last, 42f), dark)
                                val next = activeStops + nextColor
                                a.saveGradientStops(p, next)
                                Widget.refresh(a)
                                onChanged()
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ Цвет",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.primary,
                            maxLines = 1
                        )
                    }
                }

                if (currentStops != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(scheme.surfaceVariant)
                            .let { m ->
                                m.border(1.dp, scheme.outlineVariant, RoundedCornerShape(16.dp))
                            }
                            .javaRippleClick(a = a, cornerRadiusDp = 16) {
                                a.saveGradientStops(p, null)
                                Widget.refresh(a)
                                onChanged()
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Сброс",
                            fontSize = 13.sp,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (bgStyle != MainActivity.BG_PURE) {
        SliderCardRow(a, "Насыщенность фона", "backgroundSaturation", p.getInt("backgroundSaturation", 100),
            onLiveChange = { p.edit().putInt("backgroundSaturation", it).apply(); onChanged() },
            onDone = { Widget.refresh(a) })
    }
    if (JuiceDesign.mode(a) == 0 || bgStyle == MainActivity.BG_GRADIENT) {
        SliderCardRow(a, "Прозрачность карточек", "cardTransparency", p.getInt("cardTransparency", 15),
            onLiveChange = { p.edit().putInt("cardTransparency", it).apply(); onChanged() },
            onDone = null)
    }
}

@Composable
private fun LessonControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    LocalExternalRevision.current
    val scheme = MaterialTheme.colorScheme
    val hlPractice = p.getBoolean("highlightPractice", true)
    val hlCredit = p.getBoolean("highlightCredit", true)

    Text("Стартовый экран", fontSize = 14.sp)
    MaterialSegmentedChoices(listOf("День", "Неделя"), if (p.getBoolean("startWeek", false)) 1 else 0) {
        p.edit().putBoolean("startWeek", it == 1).apply()
        onChanged()
    }
    SettingsChoice(a, "Плотность карточек", "cardDensity", densityLabels, 1, onChanged)
    SettingsChoice(a, "Прошедшие пары", "pastLessons", listOf("Обычные", "Приглушать", "Скрывать"), onChanged = onChanged)
    SettingsToggle(a, "Показывать преподавателя", "showTeacher", true, onChanged)
    SettingsToggle(a, "Показывать тип занятия", "showLessonType", true, onChanged)
    SettingsToggle(a, "Обратный отсчёт", "lessonCountdown", false, onChanged)
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    LiveIndicatorControls(a, onOpenColorPicker, onChanged)
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Text(
        text = "Выделение пар",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = scheme.onSurface
    )
    Text(
        text = "Раздельные цвета и настройки для практик и зачётов.",
        fontSize = 13.sp,
        color = scheme.onSurfaceVariant
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CheckActionPill(
            a = a,
            label = "Практика",
            selected = hlPractice,
            modifier = Modifier.weight(1f)
        ) {
            p.edit().putBoolean("highlightPractice", !hlPractice).apply()
            onChanged()
        }
        CheckActionPill(
            a = a,
            label = "Зачёты",
            selected = hlCredit,
            modifier = Modifier.weight(1f)
        ) {
            p.edit().putBoolean("highlightCredit", !hlCredit).apply()
            onChanged()
        }
    }

    if (hlPractice || hlCredit) {
        val curHlStyle = p.getInt("highlightStyle", MainActivity.HL_BORDER_FILL)
            .coerceIn(MainActivity.HL_BORDER_FILL, MainActivity.HL_FILL)

        MaterialSegmentedChoices(
            options = listOf("Рамка + фон", "Рамка", "Заливка"),
            selectedIndex = curHlStyle,
            onSelect = { style ->
                p.edit().putInt("highlightStyle", style).apply()
                onChanged()
            }
        )

        SliderCardRow(
            a = a,
            title = "Интенсивность выделения",
            previewKey = "highlightStrength",
            value = p.getInt("highlightStrength", 55),
            onLiveChange = { valPct ->
                p.edit().putInt("highlightStrength", valPct).apply()
                onChanged()
            },
            onDone = null
        )

        val curPracticeColor = a.resolvedPracticeAccent()
        val curCreditColor = a.resolvedCreditAccent()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ColorChip(
                a = a,
                label = "Цвет практики",
                colorValue = curPracticeColor,
                modifier = Modifier.weight(1f)
            ) {
                val resetP: (() -> Unit)? = if (p.getInt("practiceColorCustom", 0) != 0) {
                    {
                        p.edit().remove("practiceColorCustom").apply()
                        onChanged()
                    }
                } else null
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = "Цвет практики",
                        previewKey = "practiceColorCustom",
                        initialColor = curPracticeColor,
                        onColor = { c -> p.edit().putInt("practiceColorCustom", c).apply() },
                        onDone = { onChanged() },
                        onNeutralReset = resetP
                    )
                )
            }
            ColorChip(
                a = a,
                label = "Цвет зачёта",
                colorValue = curCreditColor,
                modifier = Modifier.weight(1f)
            ) {
                val resetC: (() -> Unit)? = if (p.getInt("creditColorCustom", 0) != 0) {
                    {
                        p.edit().remove("creditColorCustom").apply()
                        onChanged()
                    }
                } else null
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = "Цвет зачёта",
                        previewKey = "creditColorCustom",
                        initialColor = curCreditColor,
                        onColor = { c -> p.edit().putInt("creditColorCustom", c).apply() },
                        onDone = { onChanged() },
                        onNeutralReset = resetC
                    )
                )
            }
        }

        if (p.getInt("practiceColorCustom", 0) != 0 || p.getInt("creditColorCustom", 0) != 0) {
            ActionPillButton(label = "Сбросить цвета выделения") {
                p.edit().remove("practiceColorCustom").remove("creditColorCustom").apply()
                onChanged()
            }
        }
    }

}



@Composable
private fun PaletteItem(
    a: MainActivity,
    shortLabel: String,
    primary: Int,
    secondary: Int,
    innerTint: Int,
    selected: Boolean,
    contentDesc: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .javaRippleClick(
                    a = a,
                    circle = true,
                    selected = selected,
                    contentDesc = contentDesc,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = 18.dp.toPx()
                val topLeft = Offset(cx - r, cy - r)
                val arcSize = Size(r * 2f, r * 2f)

                drawCircle(Color(primary), radius = r, center = Offset(cx, cy))
                drawArc(
                    color = Color(secondary),
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize
                )
                drawArc(
                    color = Color(innerTint),
                    startAngle = 90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize
                )
                drawCircle(
                    color = Color(if (a.contrast(a.bg) == -1) 0x33ffffff else 0x22000000),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                if (selected) {
                    drawCircle(
                        color = Color(primary),
                        radius = r + 4.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
        Text(
            text = shortLabel,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(62.dp)
        )
    }
}

@Composable
private fun ColorChip(
    a: MainActivity,
    label: String,
    colorValue: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(scheme.surfaceVariant)
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(16.dp))
            .javaRippleClick(a = a, cornerRadiusDp = 16, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = min(cx, cy) - 1.dp.toPx()
            drawCircle(Color(colorValue), radius = r, center = Offset(cx, cy))
            drawCircle(
                color = Color(if (a.contrast(a.card) == -1) 0x55ffffff else 0x33000000),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = scheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun CheckActionPill(
    a: MainActivity,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val press = rememberPressFeedback(a)
    FilterChip(
        selected = selected,
        onClick = { press(); onClick() },
        label = { Text(label, maxLines = 1) },
        modifier = modifier
    )
}

@Composable
private fun JavaSeekBar(
    value: Int,
    max: Int,
    accentColor: Int,
    trackColor: Int,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val safeMax = max.coerceAtLeast(1)
    Slider(
        value = value.coerceIn(0, safeMax).toFloat(),
        onValueChange = { onValueChange(it.roundToInt().coerceIn(0, safeMax)) },
        modifier = modifier.fillMaxWidth(),
        valueRange = 0f..safeMax.toFloat(),
        steps = 0,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = Color(accentColor),
            activeTrackColor = Color(accentColor),
            inactiveTrackColor = Color(trackColor)
        )
    )
}

@Composable
private fun SliderCardRow(
    a: MainActivity,
    title: String,
    previewKey: String,
    value: Int,
    onLiveChange: (Int) -> Unit,
    onDone: (() -> Unit)?
) {
    val scheme = MaterialTheme.colorScheme
    val preview = LocalSettingsPreview.current
    var localValue by remember(previewKey) { mutableIntStateOf(value) }
    var dragging by remember(previewKey) { mutableStateOf(false) }
    LaunchedEffect(value, dragging) { if(!dragging) localValue = value }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(scheme.surfaceVariant)
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$localValue%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.primary
            )
        }
        Spacer(Modifier.height(6.dp))
        JavaSeekBar(
            value = localValue,
            max = 100,
            accentColor = scheme.primary.toArgb(),
            trackColor = scheme.outlineVariant.toArgb(),
            onValueChange = { next ->
                dragging = true
                localValue = next
                preview?.update(previewKey, next)
            },
            onValueChangeFinished = {
                if(dragging) {
                    onLiveChange(localValue)
                    preview?.finish()
                    onDone?.invoke()
                    dragging = false
                }
            },
            modifier = Modifier.semantics { contentDescription = title }
        )
    }
}

@Composable
private fun ColorPickerDialog(
    a: MainActivity,
    request: ColorPickerRequest,
    onLiveUpdated: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val initHsv = remember(request) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(request.initialColor, it) }
    }
    var hue by remember(request) { mutableFloatStateOf(initHsv[0]) }
    var sat by remember(request) { mutableFloatStateOf(initHsv[1]) }
    var value by remember(request) { mutableFloatStateOf(initHsv[2]) }
    var currentColor by remember(request) { mutableIntStateOf(request.initialColor) }
    var hexText by remember(request) {
        mutableStateOf(String.format(Locale.ROOT, "#%06X", request.initialColor and 0xffffff))
    }

    fun applyHsv(h: Float, s: Float, v: Float) {
        hue = h
        sat = s
        value = v
        val c = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        currentColor = c
        hexText = String.format(Locale.ROOT, "#%06X", c and 0xffffff)
        onLiveUpdated(c)
    }

    fun commitAndClose() {
        if(currentColor != request.initialColor) request.onColor(currentColor)
        onDismiss()
    }

    Dialog(
        onDismissRequest = { commitAndClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = scheme.background,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, scheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = request.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(currentColor))
                        .border(1.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    BasicTextField(
                        value = hexText,
                        onValueChange = { next ->
                            hexText = next
                            if (next.matches(Regex("#[0-9a-fA-F]{6}"))) {
                                val parsed = android.graphics.Color.parseColor(next)
                                val hsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(parsed, hsv)
                                hue = hsv[0]
                                sat = hsv[1]
                                value = hsv[2]
                                currentColor = parsed
                                onLiveUpdated(parsed)
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 15.sp, color = scheme.onSurface),
                        cursorBrush = SolidColor(scheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(12.dp))

                if(request.previewKey != null) {
                    JuiceDesign.AutoPreview(a, LocalExternalRevision.current, request.previewKey to currentColor, Modifier.fillMaxWidth(), compact = true)
                    Spacer(Modifier.height(8.dp))
                }

                // Saturation / Value 2D Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                fun updatePos(pos: Offset) {
                                    val s = (pos.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val v = 1f - (pos.y / size.height.toFloat()).coerceIn(0f, 1f)
                                    applyHsv(hue, s, v)
                                }
                                updatePos(down.position)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull() ?: break
                                    if (!ch.pressed) {
                                        ch.consume()
                                        break
                                    }
                                    updatePos(ch.position)
                                    ch.consume()
                                }
                            }
                        }
                ) {
                    val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.White, pureHueColor)
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black)
                        )
                    )
                    val cx = sat * size.width
                    val cy = (1f - value) * size.height
                    drawCircle(
                        color = Color.White,
                        radius = 7.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = Color.Black,
                        radius = 9.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Hue strip
                val hueColors = remember {
                    listOf(
                        Color(0xffff0000),
                        Color(0xffffff00),
                        Color(0xff00ff00),
                        Color(0xff00ffff),
                        Color(0xff0000ff),
                        Color(0xffff00ff),
                        Color(0xffff0000)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                fun updateHue(x: Float) {
                                    val h = ((x / size.width.toFloat()) * 360f).coerceIn(0f, 359.99f)
                                    applyHsv(h, sat, value)
                                }
                                updateHue(down.position.x)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull() ?: break
                                    if (!ch.pressed) {
                                        ch.consume()
                                        break
                                    }
                                    updateHue(ch.position.x)
                                    ch.consume()
                                }
                            }
                        }
                ) {
                    drawRect(brush = Brush.horizontalGradient(colors = hueColors))
                    val hx = (hue / 360f) * size.width
                    drawLine(
                        color = Color.White,
                        start = Offset(hx, 0f),
                        end = Offset(hx, size.height),
                        strokeWidth = 3.dp.toPx()
                    )
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (request.onNeutralReset != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(scheme.surfaceVariant)
                                .javaRippleClick(a = a, cornerRadiusDp = 14) {
                                    request.onNeutralReset.invoke()
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Убрать / Сброс", fontSize = 14.sp, color = scheme.onSurface)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(scheme.primary)
                            .javaRippleClick(a = a, cornerRadiusDp = 14, selected = true) {
                                commitAndClose()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Готово",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GradientAngleDialog(
    a: MainActivity,
    p: SharedPreferences,
    onAngleChanged: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val cols = remember(a.bgGradientColors) {
        if (a.bgGradientColors != null && a.bgGradientColors.size >= 2) {
            a.bgGradientColors.map { Color(it) }
        } else {
            listOf(Color(a.bg), Color(a.bg2))
        }
    }
    var curDeg by remember { mutableIntStateOf(a.getGradientDegrees(p)) }
    val angleAnim = remember { Animatable(curDeg.toFloat()) }
    val scope = rememberCoroutineScope()

    fun applyAngle(deg: Int) {
        val norm = ((deg % 360) + 360) % 360
        curDeg = norm
        onAngleChanged(norm)
    }

    fun animateToAngle(target: Int) {
        val normTarget = ((target % 360) + 360) % 360
        val start = curDeg
        val diff = ((normTarget - start + 540) % 360) - 180
        if (diff == 0) {
            applyAngle(normTarget)
            return
        }
        scope.launch {
            angleAnim.snapTo(start.toFloat())
            angleAnim.animateTo(
                targetValue = (start + diff).toFloat(),
                animationSpec = tween(durationMillis = 220, easing = SmoothEase)
            ) {
                applyAngle(value.roundToInt())
            }
        }
    }

    val presetAngles = remember { listOf(0, 45, 90, 135, 180, 225, 270, 315) }
    val presetLabels = remember {
        listOf("↑ 0°", "↗ 45°", "→ 90°", "↘ 135°", "↓ 180°", "↙ 225°", "← 270°", "↖ 315°")
    }

    fun commitAndClose() {
        a.setGradientDegrees(p, curDeg)
        onDismiss()
    }

    Dialog(
        onDismissRequest = { commitAndClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = scheme.background,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, scheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Направление градиента",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(scheme.primary)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$curDeg°",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onPrimary
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color(a.tone(a.bg, a.ink, 0.2f)), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rad = Math.toRadians(curDeg.toDouble())
                        val ux = sin(rad).toFloat()
                        val uy = -cos(rad).toFloat()
                        val halfLen = (abs(ux) * size.width + abs(uy) * size.height) * 0.5f
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = cols,
                                start = Offset(cx - ux * halfLen, cy - uy * halfLen),
                                end = Offset(cx + ux * halfLen, cy + uy * halfLen)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color((a.card and 0x00ffffff) or 0xcc000000.toInt()))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${a.gradientDirectionName(curDeg)} · $curDeg°",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Пресеты направления",
                    fontSize = 13.sp,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0 until 4) {
                            val idx = row * 4 + col
                            val targetAngle = presetAngles[idx]
                            val sel = curDeg == targetAngle
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(if (sel) a.accent else a.card))
                                    .javaRippleClick(a = a, cornerRadiusDp = 12, selected = sel) {
                                        animateToAngle(targetAngle)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = presetLabels[idx],
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(if (sel) a.contrast(a.accent) else a.ink),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Произвольный выбор угла (0°–360°)",
                    fontSize = 13.sp,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                // Interactive circular angle dial
                val firstColArgb = cols.first().toArgb()
                Canvas(
                    modifier = Modifier
                        .size(146.dp)
                        .align(Alignment.CenterHorizontally)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                scope.launch { angleAnim.stop() }
                                fun updateFromPos(pos: Offset) {
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.5f
                                    val deg = Math.toDegrees(atan2((pos.x - cx).toDouble(), -(pos.y - cy).toDouble()))
                                    applyAngle(deg.roundToInt())
                                }
                                updateFromPos(down.position)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull() ?: break
                                    if (!ch.pressed) {
                                        ch.consume()
                                        break
                                    }
                                    updateFromPos(ch.position)
                                    ch.consume()
                                }
                            }
                        }
                ) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val ringR = min(cx, cy) - 14.dp.toPx()
                    val innerR = max(18.dp.toPx(), ringR - 14.dp.toPx())
                    val rad = Math.toRadians(curDeg.toDouble())
                    val ux = sin(rad).toFloat()
                    val uy = -cos(rad).toFloat()

                    // Inner circular gradient preview
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = cols,
                            start = Offset(cx - ux * innerR, cy - uy * innerR),
                            end = Offset(cx + ux * innerR, cy + uy * innerR)
                        ),
                        radius = innerR,
                        center = Offset(cx, cy)
                    )

                    // Inner disc border
                    drawCircle(
                        color = Color(a.tone(a.card, a.ink, 0.2f)),
                        radius = innerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Outer track circle
                    drawCircle(
                        color = Color(a.tone(a.card, a.ink, 0.18f)),
                        radius = ringR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // 8 preset tick dots
                    val dotR = 2.5.dp.toPx()
                    for (i in 0 until 8) {
                        val tr = Math.toRadians((i * 45).toDouble())
                        val tx = cx + sin(tr).toFloat() * ringR
                        val ty = cy - cos(tr).toFloat() * ringR
                        drawCircle(
                            color = Color(if (curDeg == i * 45) a.accent else a.tone(a.card, a.ink, 0.32f)),
                            radius = dotR,
                            center = Offset(tx, ty)
                        )
                    }

                    // Direction vector arrow inside disc
                    val arrowLen = innerR * 0.62f
                    val ax = cx + ux * arrowLen
                    val ay = cy + uy * arrowLen
                    val bx = cx - ux * arrowLen * 0.45f
                    val by = cy - uy * arrowLen * 0.45f
                    val headA1 = rad + Math.toRadians(145.0)
                    val headA2 = rad - Math.toRadians(145.0)
                    val hLen = 7.dp.toPx()
                    val hx1 = ax + sin(headA1).toFloat() * hLen
                    val hy1 = ay - cos(headA1).toFloat() * hLen
                    val hx2 = ax + sin(headA2).toFloat() * hLen
                    val hy2 = ay - cos(headA2).toFloat() * hLen

                    val shadowColor = Color(if (a.contrast(firstColArgb) == -1) 0x55000000 else 0x55ffffff)
                    val shadowStroke = 4.dp.toPx()
                    drawLine(shadowColor, Offset(bx, by), Offset(ax, ay), shadowStroke, StrokeCap.Round)
                    drawLine(shadowColor, Offset(ax, ay), Offset(hx1, hy1), shadowStroke, StrokeCap.Round)
                    drawLine(shadowColor, Offset(ax, ay), Offset(hx2, hy2), shadowStroke, StrokeCap.Round)

                    val arrowColor = scheme.primary
                    val arrowStroke = 2.5.dp.toPx()
                    drawLine(arrowColor, Offset(bx, by), Offset(ax, ay), arrowStroke, StrokeCap.Round)
                    drawLine(arrowColor, Offset(ax, ay), Offset(hx1, hy1), arrowStroke, StrokeCap.Round)
                    drawLine(arrowColor, Offset(ax, ay), Offset(hx2, hy2), arrowStroke, StrokeCap.Round)

                    // Draggable knob on ring
                    val kx = cx + ux * ringR
                    val ky = cy + uy * ringR
                    val knobR = 9.dp.toPx()
                    drawCircle(scheme.primary, radius = knobR, center = Offset(kx, ky))
                    drawCircle(
                        color = scheme.onPrimary,
                        radius = knobR,
                        center = Offset(kx, ky),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                Spacer(Modifier.height(8.dp))
                JuiceDesign.AutoPreview(a, LocalExternalRevision.current, "gradientAngle" to curDeg, Modifier.fillMaxWidth(), compact = true)
                Spacer(Modifier.height(8.dp))
                JavaSeekBar(
                    value = curDeg,
                    max = 360,
                    accentColor = scheme.primary.toArgb(),
                    trackColor = scheme.outlineVariant.toArgb(),
                    onValueChange = { deg ->
                        scope.launch { angleAnim.stop() }
                        applyAngle(deg)
                    }
                )

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(scheme.surfaceVariant)
                            .javaRippleClick(a = a, cornerRadiusDp = 14) { animateToAngle(135) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Сброс (135°)", fontSize = 14.sp, color = scheme.onSurface)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(scheme.primary)
                            .javaRippleClick(a = a, cornerRadiusDp = 14, selected = true) { commitAndClose() }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Готово",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
