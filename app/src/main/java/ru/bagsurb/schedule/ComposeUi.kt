package ru.bagsurb.schedule

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.window.Dialog

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.scaleIn
import androidx.compose.material3.ButtonDefaults

import android.content.SharedPreferences
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
private fun Color.readableOn(background: Color) =
    Color(UiPreferences.readable(toArgb(), background.toArgb(), 4.5))

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MaterialSegmentedChoices(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val ui = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val availableWidth = this.maxWidth
        val labelWidth = (options.maxOfOrNull { it.length } ?: 0) * 7f * LocalDensity.current.fontScale
        if (options.size >= 3 && ((labelWidth + 16f) * options.size).dp > availableWidth) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEachIndexed { index, label ->
                    FilterChip(selected = index == selectedIndex, onClick = {
                        if (index != selectedIndex) onSelect(index)
                    }, label = { Text(label) })
                }
            }
            return@BoxWithConstraints
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val fill by animateColorAsState(
                    if (selected) ui.primary else ui.surface,
                    tween(LocalMotionDuration.current, easing = SmoothEase), label = "choiceFill"
                )
                val ink = if (fill.luminance() > .179f) Color.Black else Color.White
                SegmentedButton(
                    selected = selected,
                    onClick = { if (!selected) onSelect(index) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = fill, inactiveContainerColor = fill,
                        activeContentColor = ink, inactiveContentColor = ink,
                        activeBorderColor = ui.outline, inactiveBorderColor = ui.outline
                    ),
                    icon = {}
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

private val LocalExternalRevision = staticCompositionLocalOf { 0 }

private fun bagsuColorScheme(a: MainActivity): ColorScheme {
    val pal = BagsuDesign.palette(a)
    val base = if (pal.dark) darkColorScheme() else lightColorScheme()
    val container = lerp(pal.surface, pal.accent, if (pal.dark) .32f else .22f)
    val variant = lerp(pal.surface, pal.ink, if (pal.dark) .09f else .06f)
    val primaryInk = if (pal.accent.luminance() > .179f) Color.Black else Color.White
    return base.copy(
        primary = pal.accent, onPrimary = primaryInk,
        primaryContainer = container, onPrimaryContainer = pal.ink.readableOn(container),
        secondary = pal.alt, onSecondary = if (pal.alt.luminance() > .179f) Color.Black else Color.White,
        secondaryContainer = container, onSecondaryContainer = pal.ink.readableOn(container),
        background = pal.bg, onBackground = pal.backgroundInk,
        surface = pal.surface, onSurface = pal.ink,
        surfaceVariant = variant, onSurfaceVariant = pal.muted.readableOn(variant),
        outline = lerp(pal.surface, pal.ink, .52f), outlineVariant = pal.line,
        surfaceTint = pal.accent, inverseSurface = pal.ink, inverseOnSurface = pal.surface
    )
}

private val SmoothEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
internal val LocalMotionDuration = staticCompositionLocalOf { 320 }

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
        val duration = LocalMotionDuration.current
        BackHandler(enabled = screen != Screen.Schedule) { a.returnToSchedule() }
        AnimatedContent(
            targetState = screen,
            modifier = Modifier.fillMaxSize().scheduleBackground(a).clipToBounds(),
            transitionSpec = { fadeThrough(duration) },
            label = "rootNavigation"
        ) { target ->
            holder.SaveableStateProvider(target.name) {
                when(target) {
                    Screen.Schedule -> {
                        BagsuDesign.Schedule(a, revision)
                    }
                    Screen.Changes -> ChangesScreen(a)
                    Screen.Settings -> SettingsScreen(a)
                }
            }
        }
    }

    @JvmStatic
    fun schedule(a: MainActivity): View = host(a, "compose_schedule") {
        val revision = LocalExternalRevision.current
        BagsuDesign.Schedule(a, revision)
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
                CompositionLocalProvider(LocalExternalRevision provides extRev, LocalMotionDuration provides UiPreferences.motion(a)) {
                        ProvideTextStyle(baseStyle) {
                            content()
                        }
                    }
                }
            }
        }
}

private fun fontWeightForSize(a: MainActivity, sizeSp: Int): FontWeight =
    if (sizeSp >= 18 && a.getPreferences(0).getBoolean("fontClear", false)) {
        FontWeight.Medium
    } else {
        FontWeight.Normal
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
        animationSpec = tween(durationMillis = if (LocalMotionDuration.current == 0) 0 else if (visible) 110 else 320, easing = FastOutSlowInEasing),
        label = "scrollbarAlpha"
    )

    if (thumbAlpha <= 0.01f || !canScroll) return
    val ui = MaterialTheme.colorScheme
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
            color = ui.onBackground.copy(alpha = tAlpha / 255f),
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
            color = ui.primary.copy(alpha = aAlpha / 255f),
            topLeft = Offset(left, thumbTop),
            size = Size(barW, thumbH),
            cornerRadius = radius
        )
    }
}

@Composable
private fun ActionPillButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(text = label, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ChangesScreen(a: MainActivity) {
    MaterialChanges(a, LocalExternalRevision.current)
}

private data class ColorPickerRequest(
    val title: String,
    val initialColor: Int,
    val onColor: (Int) -> Unit,
    val onDone: () -> Unit,
    val onNeutralReset: (() -> Unit)? = null,
    val previewKey: String? = null
)

@Composable
private fun SettingsScreen(a: MainActivity) {
    @Suppress("UNUSED_VARIABLE")
    val extRev = LocalExternalRevision.current
    val density = LocalDensity.current
    val insetLeft = with(density) { a.insetLeft.toDp() }
    val insetTop = with(density) { a.insetTop.toDp() }
    val insetRight = with(density) { a.insetRight.toDp() }
    val insetBottom = with(density) { a.insetBottom.toDp() }

    val p = a.getPreferences(0)
    val preview = remember { SettingsPreviewState() }
    var layoutMode by remember { mutableIntStateOf(a.getSettingsLayout(p)) }
    var activeTab by remember { mutableIntStateOf(a.activeSettingsTab.coerceIn(0, 1)) }
    var colorPickerRequest by remember { mutableStateOf<ColorPickerRequest?>(null) }
    var showGradientDialog by remember { mutableStateOf(false) }
    var pinned by rememberSaveable { mutableStateOf(true) }
    var fullPreview by remember { mutableStateOf(false) }

    fun refreshThemeAndUi() {
        UiPreferences.feedback(a)
        a.loadTheme()
        ComposeUi.bumpRevision()
    }

    val ui = MaterialTheme.colorScheme
    val actionColors = ButtonDefaults.textButtonColors(contentColor = ui.primary.readableOn(ui.background))
    MaterialTheme(colorScheme = ui) {
    CompositionLocalProvider(LocalSettingsPreview provides preview) {
    val dark = a.isDarkTheme(p)
    if (fullPreview) {
        Dialog(onDismissRequest = { fullPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true, dismissOnClickOutside = true)) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .65f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fullPreview = false }) {
                Surface(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp), color = ui.surface) {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Предпросмотр", color = ui.onSurface, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { fullPreview = false }, colors = ButtonDefaults.textButtonColors(
                                contentColor = ui.primary)) { Text("Закрыть") }
                        }
                            BagsuDesign.FullPreview(a, extRev, Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        }
    }

            BoxWithConstraints(Modifier.fillMaxSize().settingsBackground(a, preview)) {
                val availableHeight = (this.maxHeight - insetTop - insetBottom).coerceAtLeast(0.dp)
                val compactPreview = availableHeight < 480.dp || density.fontScale > 1.45f
                val previewLimit = availableHeight * .26f
                Column(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(start = insetLeft + 12.dp, end = insetRight + 16.dp,
                            top = insetTop + 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.IconButton(onClick = {
                                a.savedAppearanceScrollY = 0
                                a.returnToSchedule()
                            }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = ui.onBackground) }
                            Text("Настройки", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ui.onBackground,
                                modifier = Modifier.weight(1f))
                            val hasUpdate = AppUpdate.available(a)
                            TextButton(colors = actionColors, onClick = { AppUpdate.action(a) }) {
                                Text(if (hasUpdate) "Обновить" else "Версия")
                            }
                        }

                        // settingsTabsSlot
                        if (layoutMode == 1) {
                            SettingsTabsBar(
                                activeTab = activeTab,
                                onSelectTab = { idx ->
                                    if (activeTab != idx) {
                                        activeTab = idx
                                        a.activeSettingsTab = idx
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 20.dp + insetLeft,
                                        top = 2.dp,
                                        end = 20.dp + insetRight,
                                        bottom = 6.dp
                                    )
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth().padding(start = insetLeft + 16.dp, end = insetRight + 16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                        if (!compactPreview)
                            TextButton(colors = actionColors, onClick = { pinned = !pinned }) {
                                    val turn by animateFloatAsState(if (pinned) 180f else 0f, motionSpring(), label = "previewArrow")
                                    Icon(Icons.Default.ExpandMore, null, Modifier.graphicsLayer { rotationZ = turn })
                                Text(if (pinned) "Свернуть пример" else "Показать пример")
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(colors = actionColors, onClick = { fullPreview = true }) { Text("Весь день") }
                        }
                    MotionReveal(pinned && !compactPreview) {
                                Box(Modifier.fillMaxWidth().padding(start = insetLeft + 16.dp, end = insetRight + 16.dp)
                                    .clip(RoundedCornerShape(22.dp)).animateContentSize(motionSpring())
                                    .heightIn(max = previewLimit).verticalScroll(rememberScrollState())) {
                                    BagsuDesign.AutoPreview(a, extRev, preview.draft, Modifier.fillMaxWidth(), pinned = true)
                                }
                            }
                        val stageKey = if (layoutMode == 1) Pair(1, activeTab) else Pair(0, 0)
                        val stages = rememberSaveableStateHolder()
                        val duration = LocalMotionDuration.current
                        AnimatedContent(
                            targetState = stageKey,
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = insetBottom).clipToBounds(),
                            transitionSpec = { fadeThrough(duration) },
                            label = "settingsTab"
                        ) { (mode, tab) ->
                            stages.SaveableStateProvider(mode * 2 + tab) {
                                val scroll = rememberScrollState()
                                Box(Modifier.fillMaxSize()) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().verticalFadingEdges(10.dp).verticalScroll(scroll)
                                            .padding(start = 20.dp + insetLeft, top = 6.dp, end = 20.dp + insetRight, bottom = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (mode == 0 || tab == 0) {
                                            val ref = p.getBoolean("juiceReferenceColors", true)
                                            Row(
                                                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge).background(ui.surface)
                                                    .toggleable(ref, role = Role.Switch) {
                                                        p.edit { putBoolean("juiceReferenceColors", it) }
                                                        refreshThemeAndUi()
                                                    }.padding(horizontal = 16.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    Text("Стандартные цвета", style = MaterialTheme.typography.titleMedium, color = ui.onSurface)
                                                    Text(if (ref) "БАГСУ Material 3" else "Своя палитра и фон",
                                                        color = ui.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                                }
                                                Switch(checked = ref, onCheckedChange = null)
                                            }
                                            SettingsSection("Тема и цвета") {
                                                ThemeControlsSection(a, p, dark, { colorPickerRequest = it }, ::refreshThemeAndUi)
                                            }
                                            SettingsSection("Фон") {
                                                BackgroundControlsSection(a, p, dark, { showGradientDialog = true },
                                                    { colorPickerRequest = it }, ::refreshThemeAndUi)
                                            }
                                        }
                                        if (mode == 0 || tab == 1) {
                                            SettingsSection("Карточки и расписание") {
                                                LessonControlsSection(a, p, { colorPickerRequest = it }, ::refreshThemeAndUi)
                                            }
                                            SettingsSection("Приложение") {
                                                SettingsLayoutAndAppSection(a, mode) { next ->
                                                    if (layoutMode != next) {
                                                        activeTab = 0
                                                        a.activeSettingsTab = 0
                                                        p.edit { putInt("settingsLayout", next) }
                                                        layoutMode = next
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    FancyScrollbar(scrollState = scroll, topPad = 8.dp, bottomPad = 8.dp)
                                }
                            }
                        }
                }
            }


    val activePicker = colorPickerRequest
    if (activePicker != null) {
        ColorPickerDialog(
            a = a,
            request = activePicker,
            onLiveUpdated = { color ->
                val key = activePicker.previewKey
                if (key != null) preview.update(key, color)
            },
            onDismiss = {
                colorPickerRequest = null
                preview.finish()
            }
        )
    }

    if (showGradientDialog) {
        GradientAngleDialog(
            a = a,
            p = p,
            onAngleChanged = { angle -> preview.update("gradientAngle",angle) },
            onCommit = {
                refreshThemeAndUi()
                Widget.refresh(a)
            },
            onDismiss = {
                showGradientDialog = false
                preview.finish()
            }
        )
    }
}
}

}

// Material fade-through prevents two sets of text being visible at the same time.
private fun fadeThrough(duration: Int): androidx.compose.animation.ContentTransform {
    val exit = duration * 3 / 10
    val enter = duration - exit
    return (fadeIn(tween(enter, exit, SmoothEase)) +
        scaleIn(tween(enter, exit, SmoothEase), initialScale = .96f))
        .togetherWith(fadeOut(tween(exit)))
}

@Composable
internal fun <T> motionSpring(): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    when (LocalMotionDuration.current) {
        0 -> androidx.compose.animation.core.snap()
        in 1..160 -> androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 1100f)
        else -> androidx.compose.animation.core.spring(dampingRatio = .86f, stiffness = 450f)
    }

@Composable
internal fun MotionReveal(visible: Boolean, content: @Composable () -> Unit) {
    val duration = LocalMotionDuration.current
    AnimatedVisibility(
        visible,
        enter = androidx.compose.animation.expandVertically(tween(duration, easing = SmoothEase), expandFrom = Alignment.Top) +
            fadeIn(tween(duration * 2 / 3, delayMillis = duration / 4)),
        exit = androidx.compose.animation.shrinkVertically(tween(duration * 3 / 4), shrinkTowards = Alignment.Top) +
            fadeOut(tween(duration / 2))
    ) { content() }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val ui = MaterialTheme.colorScheme
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    val (icon, summary) = when (title) {
        "Тема и цвета" -> Icons.Default.Palette to "Режим темы и палитра"
        "Фон" -> Icons.Default.Wallpaper to "Яркость, контраст и градиент"
        "Карточки и расписание" -> Icons.Default.CalendarMonth to "Вид пар, анимации и уведомления"
        else -> Icons.Default.Tune to "Вид настроек и обновления"
    }
    val accent = ui.primary.readableOn(ui.surface)
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, motionSpring(), label = "sectionArrow")
    Surface(color = ui.surface, shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(42.dp).background(lerp(ui.surface, accent, .14f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center) { Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ui.onSurface)
                Text(summary, fontSize = 13.sp, lineHeight = 17.sp, color = ui.onSurfaceVariant)
                }
            Icon(Icons.Default.ExpandMore, if (expanded) "Свернуть" else "Развернуть",
                Modifier.graphicsLayer { rotationZ = rotation }, tint = ui.onSurfaceVariant)
        }
        MotionReveal(expanded) {
            Column(Modifier.fillMaxWidth().background(ui.background).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
            }
        }
    }
}

@Composable
private fun SettingsTabsBar(
    activeTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    MaterialSegmentedChoices(
        options = listOf("Цвета и фон", "Пары и ещё"),
        selectedIndex = activeTab,
        modifier = modifier,
        onSelect = onSelectTab
    )
}

@Composable
private fun ThemeControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    dark: Boolean,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    val themeMode = a.getThemeMode(p)
    val paletteMode = a.getPaletteMode(p)
    val dynamicIdx = p.getInt("dynamicIndex", 0)
    val chosenPreset = p.getInt("paletteChoice", 0).coerceIn(0, a.paletteNames.size - 1)

    Text(
        text = "Тема",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    MaterialSegmentedChoices(
        options = listOf("Система", "Белая", "Чёрная"),
        selectedIndex = themeMode,
        onSelect = { mode ->
            a.selectThemeMode(mode)
            onChanged()
        }
    )

    if (p.getBoolean("juiceReferenceColors", true)) {
        CustomPaletteButton(p, onChanged)
        return
    }
    Text(
        text = "Из системы и обоев",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "Подбирается автоматически под ваши обои и палитру Android.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onBackground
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
        color = MaterialTheme.colorScheme.onBackground
    )
    CheckActionPill(
        label = "Фиолетовая палитра БАГСУ",
        selected = paletteMode == MainActivity.PALETTE_PRESET && chosenPreset == MainActivity.BAGSU_INDEX
    ) {
        a.selectPresetPalette(MainActivity.BAGSU_INDEX)
        onChanged()
    }
    Text(
        text = "Цвет меняется и для белой, и для чёрной темы.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onBackground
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
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        fontSize = 13.sp,
        text = "Яркость и тема влияют на оттенок фона и карточек. Исходные цвета сохраняются.",
        color = MaterialTheme.colorScheme.onBackground
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            Triple("background", if (a.getBgStyle(p) == MainActivity.BG_GRADIENT) "Начало градиента" else "Фон",
                ThemeLoader.sourceStops(a, p).first()),
            Triple("surface", "Карточка", p.getInt("source_surface", a.card))
        ).forEach { (key, lbl, initialCol) ->
            ColorChip(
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
                            a.enterCustomPaletteMode()
                            val ed = p.edit().putInt(key, c).putInt("customBase_$key", c)
                            if (key == "background" && a.getBgStyle(p) == MainActivity.BG_PURE) {
                                ed.putInt("bgStyle", MainActivity.BG_TONAL)
                            }
                            if (key == "background" && a.getBgStyle(p) == MainActivity.BG_GRADIENT) {
                                a.loadGradientStops(p)?.let { stops ->
                                    stops[0] = c
                                    a.saveGradientStops(p, stops)
                                }
                            } else if (key == "background") {
                                ed.putInt("background2", c).putInt("customBase_background2", c)
                            }
                            ed.apply()
                        },
                        onDone = {
                            onChanged()
                            Widget.refresh(a)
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
            Triple("accent", "Акцент", p.getInt("source_accent", a.accent)),
            Triple("secondaryAccent", "Аудитории", p.getInt("source_secondaryAccent", a.secondaryAccent))
        ).forEach { (key, lbl, initialCol) ->
            ColorChip(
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
                            p.edit { putInt(key, c).putInt("customBase_$key", c) }
                        },
                        onDone = {
                            onChanged()
                            Widget.refresh(a)
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun CustomPaletteButton(p: SharedPreferences, onChanged: () -> Unit) {
    FilledTonalButton(onClick = {
        p.edit { putBoolean("juiceReferenceColors", false) }
        onChanged()
    }, modifier = Modifier.fillMaxWidth()) { Text("Перейти на свои цвета и фон") }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    dark: Boolean,
    onOpenGradientDialog: () -> Unit,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    if (p.getBoolean("juiceReferenceColors", true)) {
        CustomPaletteButton(p, onChanged)
        return
    }
    val bgStyle = a.getBgStyle(p)
    Text("Стиль фона", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    MaterialSegmentedChoices(
        options = listOf("В тон", "Градиент", "Мягкий", "Чистый"),
        selectedIndex = bgStyle,
        onSelect = { style ->
            a.selectBgStyle(style)
            onChanged()
        }
    )
    MotionReveal(bgStyle == MainActivity.BG_PURE) {
        Text(if (dark) "Чистый чёрный фон · #000000" else "Чистый белый фон · #FFFFFF",
            color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodyMedium)
    }
    MotionReveal(bgStyle != MainActivity.BG_PURE) {
        SliderCardRow(
            title = "Яркость фона",
            previewKey = "bgBrightness",
            value = p.getInt("bgBrightness", 50),
            onLiveChange = { valPct ->
                p.edit { putInt("bgBrightness", valPct) }
                onChanged()
            },
            onDone = { Widget.refresh(a) }
        )
    }
    SliderCardRow(
        title = "Контраст",
        previewKey = "themeContrast",
        value = p.getInt("themeContrast", 50),
        onLiveChange = { valPct ->
            p.edit { putInt("themeContrast", valPct) }
            onChanged()
        },
        onDone = { Widget.refresh(a) }
    )

    MotionReveal(bgStyle == MainActivity.BG_GRADIENT) {
        val activeStops = ThemeLoader.sourceStops(a, p)
        val curDeg = a.getGradientDegrees(p)

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Цвета градиента", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground)
                FilledTonalButton(onClick = onOpenGradientDialog,
                    contentPadding = PaddingValues(horizontal = 16.dp)) {
                    Icon(Icons.AutoMirrored.Filled.RotateRight, "Направление градиента", Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$curDeg°")
                }
            }
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                activeStops.forEachIndexed { stopIdx, stopColor ->
                    val onDel: (() -> Unit)? = if (activeStops.size > 2) {
                        {
                            val next = activeStops.filterIndexed { idx, _ -> idx != stopIdx }.toIntArray()
                            a.saveGradientStops(p, next)
                            onChanged()
                            Widget.refresh(a)
                        }
                    } else null

                    ColorChip(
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
                                    onChanged()
                                    Widget.refresh(a)
                                },
                                onNeutralReset = onDel
                            )
                        )
                    }
                }

                if (activeStops.size < 5) {
                    FilledTonalButton(onClick = {
                        val next = a.adaptBackground(a.shiftHue(activeStops.last(), 42f), dark)
                        a.saveGradientStops(p, activeStops + next)
                        onChanged()
                        Widget.refresh(a)
                    }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                        Text("Цвет")
                    }
                }
                if (p.contains("gradientStops")) {
                    TextButton(onClick = {
                        a.saveGradientStops(p, null)
                        onChanged()
                        Widget.refresh(a)
                    }) { Text("Сброс") }
                }
            }
        }
    }


}

@Composable
private fun LessonControlsSection(
    a: MainActivity,
    p: SharedPreferences,
    onOpenColorPicker: (ColorPickerRequest) -> Unit,
    onChanged: () -> Unit
) {
    val hlPractice = p.getBoolean("highlightPractice", true)
    val hlCredit = p.getBoolean("highlightCredit", true)
    val preview = LocalSettingsPreview.current
    @Composable fun Choice(label: String, key: String, items: List<String>, default: Int = 0) {
        Text(label, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
        MaterialSegmentedChoices(options = items, selectedIndex = p.getInt(key, default).coerceIn(items.indices),
            onSelect = { p.edit { putInt(key, it) }; onChanged() })
    }
    @Composable fun Toggle(label: String, key: String, default: Boolean) {
        val enabled = p.getBoolean(key, default)
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            .toggleable(enabled, role = Role.Switch) { p.edit { putBoolean(key, it) }; onChanged() },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = null)
        }
    }
    Text("Стартовый экран", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
    MaterialSegmentedChoices(options = listOf("День", "Неделя"), selectedIndex = if(p.getBoolean("startWeek",false)) 1 else 0,
        onSelect = { p.edit { putBoolean("startWeek", it == 1) }; onChanged() })
    Choice("Плотность карточек", "cardDensity", listOf("Компактно", "Обычно", "Крупно"), 1)
    Choice("Прошедшие пары", "pastLessons", listOf("Обычные", "Приглушать", "Скрывать"))
    Toggle("Обратный отсчёт", "lessonCountdown", false)
    Toggle("Показывать преподавателя", "showTeacher", true)
    Toggle("Показывать тип занятия", "showLessonType", true)
    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .18f))
    Text("Анимации и уведомления", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    Choice("Анимации", "motionLevel", listOf("Плавные", "Быстрые", "Минимум"))
    Toggle("Тактильный отклик", "haptics", false)
    Toggle("Не беспокоить ночью (22:00–07:00)", "quietHours", false)
    Spacer(Modifier.height(8.dp))
    BagsuDesign.LiveIndicatorSettings(a, p, onChanged)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Выделение пар",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "Раздельные цвета и настройки для практик и зачётов.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CheckActionPill(
            label = "Практика",
            selected = hlPractice,
            modifier = Modifier.weight(1f)
        ) {
        preview?.showCredit = hlPractice && hlCredit
        p.edit { putBoolean("highlightPractice", !hlPractice) }
            onChanged()
        }
        CheckActionPill(
            label = "Зачёты",
            selected = hlCredit,
            modifier = Modifier.weight(1f)
        ) {
        preview?.showCredit = !hlCredit
        p.edit { putBoolean("highlightCredit", !hlCredit) }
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
                p.edit { putInt("highlightStyle", style) }
                onChanged()
            }
        )

        SliderCardRow(
            title = "Интенсивность выделения",
            previewKey = "highlightStrength",
            value = p.getInt("highlightStrength", 55),
            onLiveChange = { valPct ->
                p.edit { putInt("highlightStrength", valPct) }
                onChanged()
            },
            onDone = null
        )

        val curPracticeColor = BagsuDesign.highlightColor(a, credit = false)
        val curCreditColor = BagsuDesign.highlightColor(a, credit = true)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (hlPractice) ColorChip(
                label = "Цвет практики",
                colorValue = curPracticeColor,
                modifier = Modifier.weight(1f)
            ) {
                val resetP: (() -> Unit)? = if (p.getInt("practiceColorCustom", 0) != 0) {
                    {
                        p.edit { remove("practiceColorCustom") }
                        onChanged()
                    }
                } else null
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = "Цвет практики",
                        previewKey = "practiceColorCustom",
                        initialColor = curPracticeColor,
                        onColor = { c ->
                            preview?.showCredit = false
                            p.edit { putInt("practiceColorCustom", c) }
                        },
                        onDone = { onChanged() },
                        onNeutralReset = resetP
                    )
                )
            }
            if (hlCredit) ColorChip(
                label = "Цвет зачёта",
                colorValue = curCreditColor,
                modifier = Modifier.weight(1f)
            ) {
                val resetC: (() -> Unit)? = if (p.getInt("creditColorCustom", 0) != 0) {
                    {
                        p.edit { remove("creditColorCustom") }
                        onChanged()
                    }
                } else null
                onOpenColorPicker(
                    ColorPickerRequest(
                        title = "Цвет зачёта",
                        previewKey = "creditColorCustom",
                        initialColor = curCreditColor,
                        onColor = { c ->
                            preview?.showCredit = true
                            p.edit { putInt("creditColorCustom", c) }
                        },
                        onDone = { onChanged() },
                        onNeutralReset = resetC
                    )
                )
            }
        }

        if (p.getInt("practiceColorCustom", 0) != 0 || p.getInt("creditColorCustom", 0) != 0) {
            ActionPillButton(label = "Сбросить цвета выделения") {
                p.edit { remove("practiceColorCustom").remove("creditColorCustom") }
                onChanged()
            }
        }
    }

    Text(
        text = "Начертание текста",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    MaterialSegmentedChoices(listOf("Мягкое", "Чёткое"), if (p.getBoolean("fontClear", false)) 1 else 0) {
        p.edit { putBoolean("fontClear", it == 1) }
        onChanged()
    }
}

@Composable
private fun SettingsLayoutAndAppSection(
    a: MainActivity,
    layoutMode: Int,
    onSelectLayout: (Int) -> Unit
) {

    Text(
        text = "Вид настроек",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    MaterialSegmentedChoices(
        options = listOf("Один экран", "2 вкладки"),
        selectedIndex = layoutMode,
        onSelect = onSelectLayout
    )

    Text(
        text = "Приложение",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    ActionPillButton(label = AppUpdate.label(a)) { AppUpdate.action(a) }
    Text(
        text = AppUpdate.info(a),
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onBackground
    )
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
    val scale by animateFloatAsState(if (selected) 1.12f else 1f,
        motionSpring(), label = "swatchScale")
    Column(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            .clip(MaterialTheme.shapes.medium).selectable(selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = contentDesc },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = scale; scaleY = scale }) {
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
        color = Color(if (selected) a.accent else a.muted).readableOn(MaterialTheme.colorScheme.background),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(62.dp)
        )
    }
}

@Composable
private fun ColorChip(
    label: String,
    colorValue: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = modifier, onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface,
            containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Spacer(Modifier.size(18.dp).background(Color(colorValue), CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CheckActionPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 2) },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
        } else null,
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.onBackground,
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = modifier
    )
}

@Composable
private fun SliderCardRow(
    title: String,
    previewKey: String,
    value: Int,
    onLiveChange: (Int) -> Unit,
    onDone: (() -> Unit)?
) {
    val preview = LocalSettingsPreview.current
    val ui = MaterialTheme.colorScheme
    var localValue by remember(previewKey, value) { mutableIntStateOf(value) }
    var dragging by remember(previewKey) { mutableStateOf(false) }
    val scale by animateFloatAsState(if (dragging) 1.10f else 1f, motionSpring(), label = "valueScale")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ui.surface)
            .padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = ui.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
                    .background(lerp(ui.surface, ui.primary, .16f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                text = "$localValue%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ui.primary.readableOn(lerp(ui.surface, ui.primary, .16f))
            )
        }
        Slider(
            value = localValue.toFloat(),
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(inactiveTrackColor = lerp(ui.surface, ui.primary, .28f)),
            onValueChange = { next ->
                val rounded = next.roundToInt()
                if (rounded != localValue) {
                    dragging = true
                    localValue = rounded
                    preview?.update(previewKey, rounded)
                }
            },
            onValueChangeFinished = {
                if(dragging) {
                    onLiveChange(localValue)
                    preview?.finish()
                    onDone?.invoke()
                    dragging = false
                }
            },
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = title
                stateDescription = "$localValue процентов"
            }
        )
    }
}

private fun hexColor(color: Int): String =
    "#" + (color and 0xffffff).toString(16).padStart(6, '0').uppercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ColorPickerDialog(
    a: MainActivity,
    request: ColorPickerRequest,
    onLiveUpdated: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initHsv = remember(request) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(request.initialColor, it) }
    }
    var hue by remember(request) { mutableFloatStateOf(initHsv[0]) }
    var sat by remember(request) { mutableFloatStateOf(initHsv[1]) }
    var value by remember(request) { mutableFloatStateOf(initHsv[2]) }
    var currentColor by remember(request) { mutableIntStateOf(request.initialColor) }
    var hexText by remember(request) {
        mutableStateOf(hexColor(request.initialColor))
    }
    val valid = hexText.matches(Regex("#?[0-9a-fA-F]{6}"))
    val ui = MaterialTheme.colorScheme
    fun applyHsv(h: Float, s: Float, v: Float) {
        hue = h
        sat = s
        value = v
        val c = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        currentColor = c
        hexText = hexColor(c)
        onLiveUpdated(c)
    }

    fun commitAndClose() {
        if (!valid) return
        if (currentColor != request.initialColor) {
            request.onColor(currentColor)
            request.onDone()
        }
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ui.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f, fill = false).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                    Text(
                        text = request.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ui.onSurface
                    )
                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(currentColor))
                        .border(1.dp, ui.outline, RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                            value = hexText,
                            onValueChange = { next ->
                                hexText = next
                            if (next.matches(Regex("#?[0-9a-fA-F]{6}"))) {
                                val parsed = ("#" + next.removePrefix("#")).toColorInt()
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commitAndClose() }),
                        label = { Text("HEX") },
                        isError = !valid,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!valid) Text("Введите 6 цифр HEX, например #4359A6", color = ui.error, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))

                    if(request.previewKey != null) {
                        BagsuDesign.AutoPreview(a, LocalExternalRevision.current, request.previewKey to currentColor, Modifier.fillMaxWidth(), compact = true)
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
                    Slider(
                        value = hue, onValueChange = { applyHsv(it, sat, value) },
                        valueRange = 0f..359.99f,
                        modifier = Modifier.fillMaxWidth().semantics {
                            contentDescription = "Оттенок"
                            stateDescription = "${hue.roundToInt()}°"
                        },
                        track = {
                            Spacer(Modifier.fillMaxWidth().height(16.dp)
                                .background(Brush.horizontalGradient(hueColors), CircleShape))
                        }
                    )
                    request.onNeutralReset?.let { reset ->
                        TextButton(onClick = { reset(); onDismiss() }) {
                            Text(if (request.previewKey?.startsWith("gradientStop:") == true) "Удалить цвет" else "Сбросить цвет")
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                    androidx.compose.material3.Button(onClick = { commitAndClose() }, enabled = valid) { Text("Готово") }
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
    onDismiss: () -> Unit,
    onCommit: () -> Unit,
) {
    val cols = remember(a.bgGradientColors, a.bg, a.bg2) {
        if (a.bgGradientColors != null && a.bgGradientColors.size >= 2) {
            a.bgGradientColors.map { Color(it) }
        } else {
            listOf(Color(a.bg), Color(a.bg2))
        }
    }
    var curDeg by remember { mutableIntStateOf(a.getGradientDegrees(p)) }
    var selectedAngle by remember { mutableIntStateOf(curDeg) }
    var rotationJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val scope = rememberCoroutineScope()
    val duration = LocalMotionDuration.current

    fun applyAngle(deg: Int) {
        rotationJob?.cancel()
        curDeg = Math.floorMod(deg, 360)
        selectedAngle = curDeg
        onAngleChanged(curDeg)
    }

    fun animateToAngle(target: Int) {
        rotationJob?.cancel()
        selectedAngle = target
        val start = curDeg
        val diff = Math.floorMod(target - start + 180, 360) - 180
        if (duration == 0 || diff == 0) {
            applyAngle(target)
            return
        }
        rotationJob = scope.launch {
            Animatable(start.toFloat()).animateTo(
                (start + diff).toFloat(), tween(duration, easing = SmoothEase)
            ) {
                curDeg = Math.floorMod(value.roundToInt(), 360)
                onAngleChanged(curDeg)
            }
        }
    }

    val presetAngles = remember { listOf(0, 45, 90, 135, 180, 225, 270, 315) }
    val presetLabels = remember {
        listOf("↑ 0°", "↗ 45°", "→ 90°", "↘ 135°", "↓ 180°", "↙ 225°", "← 270°", "↖ 315°")
    }

    fun commitAndClose() {
        a.setGradientDegrees(p, selectedAngle)
        onCommit()
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        color = Color(a.ink),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(a.accent))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$curDeg°",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(a.contrast(a.accent))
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
                            color = Color(a.ink)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Пресеты направления",
                    fontSize = 13.sp,
                    color = Color(a.muted)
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
                            val sel = selectedAngle == targetAngle
                            val colors = MaterialTheme.colorScheme
                            FilledTonalButton(
                                onClick = { animateToAngle(targetAngle) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (sel) colors.primary else colors.surfaceVariant,
                                    contentColor = if (sel) colors.onPrimary else colors.onSurfaceVariant)
                            ) {
                                Text(presetLabels[idx], style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Произвольный выбор угла (0°–360°)",
                    fontSize = 13.sp,
                    color = Color(a.muted)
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

                    val arrowColor = Color(a.accent).readableOn(cols.first())
                    val arrowStroke = 2.5.dp.toPx()
                    drawLine(arrowColor, Offset(bx, by), Offset(ax, ay), arrowStroke, StrokeCap.Round)
                    drawLine(arrowColor, Offset(ax, ay), Offset(hx1, hy1), arrowStroke, StrokeCap.Round)
                    drawLine(arrowColor, Offset(ax, ay), Offset(hx2, hy2), arrowStroke, StrokeCap.Round)

                    // Draggable knob on ring
                    val kx = cx + ux * ringR
                    val ky = cy + uy * ringR
                    val knobR = 9.dp.toPx()
                    drawCircle(Color(a.accent), radius = knobR, center = Offset(kx, ky))
                    drawCircle(
                        color = Color(a.contrast(a.accent)),
                        radius = knobR,
                        center = Offset(kx, ky),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                Spacer(Modifier.height(8.dp))
                BagsuDesign.AutoPreview(a, LocalExternalRevision.current, "gradientAngle" to curDeg, Modifier.fillMaxWidth(), compact = true)
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = curDeg.toFloat(), valueRange = 0f..359f,
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "Направление градиента"
                        stateDescription = "$curDeg°"
                    },
                    onValueChange = { deg ->
                        applyAngle(deg.roundToInt())
                    }
                )

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { animateToAngle(135) }) { Text("Сброс") }
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                    androidx.compose.material3.Button(onClick = { commitAndClose() }) { Text("Готово") }
                }
            }
        }
    }
}
