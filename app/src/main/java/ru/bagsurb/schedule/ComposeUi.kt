package ru.bagsurb.schedule

import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.window.Dialog

import androidx.compose.material3.ButtonDefaults

import android.content.SharedPreferences
import android.graphics.Paint
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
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
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
internal fun MaterialSegmentedChoices(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(scheme.surfaceVariant).padding(4.dp)) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                .background(if (selected) scheme.primary else Color.Transparent)
                .selectable(selected) { onSelect(index) }.defaultMinSize(minHeight = 40.dp).padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center) {
                Text(label, fontSize = 13.sp, lineHeight = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = if (selected) scheme.onPrimary else scheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
            }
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
                    Screen.Schedule -> {
                        if (JuiceDesign.mode(a, revision) == 6) ScheduleScreen(a) else JuiceDesign.Schedule(a, revision)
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
        if (JuiceDesign.mode(a, revision) == 6) ScheduleScreen(a) else JuiceDesign.Schedule(a, revision)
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

private fun txtColor(a: MainActivity, color: Int): Color = when (color) {
    -1 -> Color(a.ink)
    0xffaeb4c3.toInt(), 0xffc7c9d4.toInt() -> Color(a.muted)
    else -> Color(color)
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
    val rippleColor = if (!circle && selected) {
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
            onClick = onClick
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
private fun HeaderGlyphHistory(
    accent: Int,
    badgeTextColor: Int,
    unread: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = 24.dp.toPx() / 24f
        val ox = (w - 24.dp.toPx()) / 2f
        val oy = (h - 24.dp.toPx()) / 2f
        translate(ox, oy) {
            scale(s, s, pivot = Offset.Zero) {
                val path = Path().apply {
                    moveTo(13f, 3f)
                    cubicTo(8.03f, 3f, 4f, 7.03f, 4f, 12f)
                    lineTo(1f, 12f)
                    lineTo(4.89f, 15.89f)
                    lineTo(5f, 16f)
                    lineTo(9f, 12f)
                    lineTo(6f, 12f)
                    cubicTo(6f, 8.13f, 9.13f, 5f, 13f, 5f)
                    cubicTo(16.87f, 5f, 20f, 8.13f, 20f, 12f)
                    cubicTo(20f, 15.87f, 16.87f, 19f, 13f, 19f)
                    cubicTo(11.07f, 19f, 9.32f, 18.21f, 8.06f, 16.94f)
                    lineTo(6.64f, 18.36f)
                    cubicTo(8.27f, 20f, 10.51f, 21f, 13f, 21f)
                    cubicTo(17.97f, 21f, 22f, 16.97f, 22f, 12f)
                    cubicTo(22f, 7.03f, 17.97f, 3f, 13f, 3f)
                    close()
                    moveTo(12f, 7f)
                    lineTo(12f, 13f)
                    lineTo(17f, 16f)
                    lineTo(18f, 14.5f)
                    lineTo(14f, 12f)
                    lineTo(14f, 7f)
                    close()
                }
                drawPath(path, Color(accent))
                if (unread > 0) {
                    drawCircle(Color(accent), radius = 6f, center = Offset(21f, 3f))
                    val text = if (unread > 9) "9+" else unread.toString()
                    drawIntoCanvas { canvas ->
                        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = badgeTextColor
                            textSize = 8f
                            textAlign = Paint.Align.CENTER
                        }
                        canvas.nativeCanvas.drawText(text, 21f, 6f, tp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderGlyphRefresh(accent: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = 24.dp.toPx() / 24f
        translate(size.width / 2f, size.height / 2f) {
            scale(s, s, pivot = Offset.Zero) {
                val arrows = Path().apply {
                    moveTo(-8f, -3f)
                    cubicTo(-6f, -9f, 2f, -11f, 8f, -4f)
                    moveTo(8f, -10f)
                    lineTo(8f, -4f)
                    lineTo(2f, -4f)
                    moveTo(8f, 3f)
                    cubicTo(6f, 9f, -2f, 11f, -8f, 4f)
                    moveTo(-8f, 10f)
                    lineTo(-8f, 4f)
                    lineTo(-2f, 4f)
                }
                drawPath(
                    arrows,
                    Color(accent),
                    style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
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
private fun ChevronGlyph(right: Boolean, color: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val dx = 3.dp.toPx() * if (right) 1f else -1f
        val dy = 5.dp.toPx()
        val path = Path().apply {
            moveTo(cx - dx, cy - dy)
            lineTo(cx + dx, cy)
            lineTo(cx - dx, cy + dy)
        }
        drawPath(
            path,
            Color(color),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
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
private fun SyncSpinnerArc(accent: Int, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "syncSpin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "syncAngle"
    )
    Canvas(modifier = modifier) {
        val strokePx = 2.dp.toPx()
        val pad = strokePx / 2f + 1.dp.toPx()
        val arcW = size.width - pad * 2f
        val arcH = size.height - pad * 2f
        if (arcW <= 0f || arcH <= 0f) return@Canvas
        drawOval(
            color = Color((accent and 0x00ffffff) or 0x33000000),
            topLeft = Offset(pad, pad),
            size = Size(arcW, arcH),
            style = Stroke(width = strokePx)
        )
        drawArc(
            color = Color(accent),
            startAngle = angle - 90f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(arcW, arcH),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}

private fun dateAt(base: LocalDate, offset: Int, weekly: Boolean): LocalDate {
    if (weekly) return MainActivity.studyDay(base.plusWeeks(offset.toLong()))
    val monday = base.minusDays((base.dayOfWeek.value - 1).toLong())
    val n = base.dayOfWeek.value - 1 + offset
    return monday.plusWeeks(Math.floorDiv(n, 6).toLong()).plusDays(Math.floorMod(n, 6).toLong())
}

@Composable
private fun ModeSwitch(
    a: MainActivity,
    weekly: Boolean,
    onSelect: (Boolean) -> Unit
) {
    MaterialSegmentedChoices(
        options = listOf("Сегодня", "Неделя"),
        selectedIndex = if (weekly) 1 else 0,
        onSelect = { onSelect(it == 1) }
    )
}

@Composable
private fun ScheduleScreen(a: MainActivity) {
    @Suppress("UNUSED_VARIABLE")
    val extRev = LocalExternalRevision.current
    val density = LocalDensity.current
    val insetLeft = with(density) { a.insetLeft.toDp() }
    val insetTop = with(density) { a.insetTop.toDp() }
    val insetRight = with(density) { a.insetRight.toDp() }
    val insetBottom = with(density) { a.insetBottom.toDp() }

    var weekly by rememberSaveable { mutableStateOf(a.week) }
    var selected by remember { mutableStateOf(MainActivity.studyDay(a.day)) }
    val unread = Data.prefs(a).getInt("unread", 0)
    val updateAvail = AppUpdate.available(a)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // scheduleTopBox
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp + insetLeft,
                    top = insetTop + 10.dp,
                    end = 20.dp + insetRight,
                    bottom = 4.dp
                )
        ) {
            // groupRow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 32.dp)
            ) {
                Text(
                    text = "ОГБ-21-3",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(a.accent),
                    modifier = Modifier.align(Alignment.Center)
                )
                if (a.busy) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(a.tone(a.card, a.accent, 0.14f)))
                            .padding(start = 8.dp, top = 4.dp, end = 9.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SyncSpinnerArc(
                            accent = a.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Обновление",
                            fontSize = with(density) { 11.dp.toSp() },
                            color = Color(a.ink),
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // head row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Расписание",
                    fontSize = 30.sp,
                    fontWeight = fontWeightForSize(a, 30),
                    color = Color(a.ink),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .javaRippleClick(
                            a = a,
                            circle = true,
                            contentDesc = "Изменения${if (unread > 0) " $unread" else ""}"
                        ) {
                            a.changesPage = true
                            a.pendingPageAnim = 1
                            a.showChanges()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    HeaderGlyphHistory(
                        accent = a.accent,
                        badgeTextColor = a.contrast(a.accent),
                        unread = unread,
                        modifier = Modifier.size(width = 40.dp, height = 32.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .javaRippleClick(
                            a = a,
                            circle = true,
                            contentDesc = "Обновить расписание"
                        ) { a.sync() },
                    contentAlignment = Alignment.Center
                ) {
                    HeaderGlyphRefresh(accent = a.accent, modifier = Modifier.fillMaxSize())
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .javaRippleClick(
                            a = a,
                            circle = true,
                            contentDesc = "Настройки"
                        ) {
                            a.savedAppearanceScrollY = 0
                            a.pendingPageAnim = 1
                            a.appearance()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    HeaderGlyphGear(
                        accent = a.accent,
                        updateAvailable = updateAvail,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            ModeSwitch(
                a = a,
                weekly = weekly,
                onSelect = { isWeekly ->
                    if (weekly == isWeekly) return@ModeSwitch
                    weekly = isWeekly
                    a.week = isWeekly
                    if (!isWeekly) {
                        val today = MainActivity.studyDay(Data.today())
                        selected = today
                        a.day = today
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
        }

        // scheduleStage
        AnimatedContent(
            targetState = weekly,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(260, easing = SmoothEase)) +
                    slideInVertically(tween(260, easing = SmoothEase)) { with(density) { 14.dp.roundToPx() } })
                    .togetherWith(
                        fadeOut(tween(180, easing = SmoothEase)) +
                            slideOutVertically(tween(180, easing = SmoothEase)) { with(density) { -8.dp.roundToPx() } }
                    )
            },
            label = "scheduleMode"
        ) { isWeekly ->
            val baseText = rememberSaveable(isWeekly) { selected.toString() }
            val base = LocalDate.parse(baseText)
            val pager = rememberPagerState(initialPage = 5000) { 10001 }
            val scope = rememberCoroutineScope()

            LaunchedEffect(pager.settledPage, isWeekly) {
                val newDay = dateAt(base, pager.settledPage - 5000, isWeekly)
                selected = newDay
                a.day = newDay
            }

            HorizontalPager(
                state = pager,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val pageDate = dateAt(base, page - 5000, isWeekly)
                SchedulePage(
                    a = a,
                    targetDay = pageDate,
                    weekly = isWeekly,
                    onShiftWeek = { dir ->
                        scope.launch {
                            val next = (pager.currentPage + dir).coerceIn(0, 10000)
                            pager.animateScrollToPage(
                                next,
                                animationSpec = tween(durationMillis = 290, easing = SmoothEase)
                            )
                        }
                    },
                    onSelectDay = { pickedDay ->
                        if (page == pager.settledPage) {
                            a.day = pickedDay
                            selected = pickedDay
                        }
                    },
                    insetLeft = insetLeft,
                    insetRight = insetRight,
                    insetBottom = insetBottom
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SchedulePage(
    a: MainActivity,
    targetDay: LocalDate,
    weekly: Boolean,
    onShiftWeek: (Int) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    insetLeft: Dp,
    insetRight: Dp,
    insetBottom: Dp
) {
    @Suppress("UNUSED_VARIABLE")
    val extRev = LocalExternalRevision.current
    val density = LocalDensity.current
    val curDay = MainActivity.studyDay(targetDay)
    val start = curDay.minusDays((curDay.dayOfWeek.value - 1).toLong())
    val days = remember(curDay, weekly) {
        if (weekly) (0..5).map { start.plusDays(it.toLong()) } else listOf(curDay)
    }
    var pickedDay by remember(curDay) { mutableStateOf(curDay) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val dayOffsets = remember(days) { mutableStateListOf(*Array(days.size) { 0 }) }
    val pullState = rememberPullToRefreshState()

    val prefs = Data.prefs(a)
    val dataSnapshot = prefs.getString("data", "{}")
    val statusText = if (a.busy) "Обновление…" else SyncStatus.display(a)
    val rowsList = remember(days, dataSnapshot) { days.map { Data.rows(a, it) } }
    var nowMinute by remember { mutableStateOf(java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Yekaterinburg")).toLocalDateTime()) }
    LaunchedEffect(Unit) { while(true) { delay(15000); nowMinute = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Yekaterinburg")).toLocalDateTime() } }
    val timingClock = nowMinute

    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = a.busy,
            onRefresh = { a.sync() },
            state = pullState,
            indicator = {
                PullRefreshPill(pullState.distanceFraction, a.busy, Color(a.card), Color(a.ink), Modifier.align(Alignment.TopCenter))
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = pullRefreshSpace(pullState.distanceFraction, a.busy))
                    .verticalFadingEdges(14.dp)
                    .verticalScroll(scrollState)
                    .padding(
                        start = 20.dp + insetLeft,
                        top = 4.dp,
                        end = 20.dp + insetRight,
                        bottom = insetBottom + 20.dp
                    )
            ) {
                if (weekly) {
                    val fmt = remember { DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru")) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .javaRippleClick(
                                    a = a,
                                    circle = true,
                                    contentDesc = "Предыдущая неделя"
                                ) { onShiftWeek(-1) },
                            contentAlignment = Alignment.Center
                        ) {
                            ChevronGlyph(right = false, color = a.accent, modifier = Modifier.fillMaxSize())
                        }
                        Text(
                            text = start.format(fmt) + " — " + start.plusDays(5).format(fmt),
                            fontSize = 14.sp,
                            color = Color(a.ink),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .javaRippleClick(
                                    a = a,
                                    circle = true,
                                    contentDesc = "Следующая неделя"
                                ) { onShiftWeek(1) },
                            contentAlignment = Alignment.Center
                        ) {
                            ChevronGlyph(right = true, color = a.accent, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    val shortDays = remember { listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб") }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        days.forEachIndexed { idx, d ->
                            val sel = d == pickedDay
                            val bgCol = if (sel) Color(a.accent) else Color(a.card)
                            val fgCol = if (sel) Color(a.contrast(a.accent)) else Color(a.ink)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bgCol)
                                    .let { m ->
                                        val b = if (!sel) cardBorder(a) else null
                                        if (b != null) m.border(b, RoundedCornerShape(14.dp)) else m
                                    }
                                    .javaRippleClick(a = a, cornerRadiusDp = 14, selected = sel) {
                                        pickedDay = d
                                        onSelectDay(d)
                                        val targetY = (dayOffsets.getOrNull(idx) ?: 0) - with(density) { 4.dp.roundToPx() }
                                        scope.launch {
                                            scrollState.animateScrollTo(targetY.coerceAtLeast(0))
                                        }
                                    }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${shortDays[idx]}\n${d.dayOfMonth}",
                                    fontSize = 15.sp,
                                    color = fgCol,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                days.forEachIndexed { i, d ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                if (i < dayOffsets.size) {
                                    dayOffsets[i] = coords.positionInParent().y.roundToInt()
                                }
                            }
                    ) {
                        Text(
                            text = Data.date(d),
                            fontSize = 22.sp,
                            fontWeight = fontWeightForSize(a, 22),
                            color = Color(a.ink)
                        )
                        Spacer(Modifier.height(12.dp))
                        val arr = rowsList[i]
                        if (arr == null || arr.length() == 0) {
                            Text(
                                text = if (arr == null) "Нет подтверждённых данных" else "Нет занятий",
                                fontSize = 16.sp,
                                color = Color(a.muted)
                            )
                            Spacer(Modifier.height(12.dp))
                        } else {
                            for (j in 0 until arr.length()) {
                                val o = arr.optJSONObject(j) ?: continue
                                val timing = UiPreferences.timing(d, o.optInt("pair"), timingClock)
                                val past = a.getPreferences(0).getInt("pastLessons", 0)
                                if (!weekly && timing.first && past == 2) continue
                                LessonCard(a, o, timing.second, !weekly && timing.first && past == 1)
                                Spacer(Modifier.height((12*UiPreferences.density(a)).dp))
                            }
                        }
                    }
                }

                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    color = Color(a.muted)
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        FancyScrollbar(
            a = a,
            scrollState = scrollState,
            topPad = 8.dp,
            bottomPad = max(12f, insetBottom.value + 12f).dp
        )
    }
}

@Composable
private fun LessonCard(a: MainActivity, o: JSONObject, countdown: String?, dimmed: Boolean = false) {
    val p = a.getPreferences(0)
    val pair = o.optInt("pair")
    val radius = p.getInt("radius", 22)
    val scale = UiPreferences.density(a)
    val pad = ((6 + p.getInt("spacing", 50) / 5)*scale).dp
    val hlPractice = p.getBoolean("highlightPractice", true)
    val hlCredit = p.getBoolean("highlightCredit", true)
    val title = o.optString("title")
    val lessonType = Data.lessonType(o.optString("type"), title)
    val isPractice = lessonType == "Практическое занятие"
    val isCredit = lessonType == "Зачёт" || lessonType == "Дифференцированный зачёт"
    val highlighted = (isPractice && hlPractice) || (isCredit && hlCredit)

    val headColor: Int
    val bgColor: Color
    val border: BorderStroke?

    if (highlighted) {
        headColor = if (isCredit) a.resolvedCreditAccent() else a.resolvedPracticeAccent()
        val bagsuWarm = isPractice && a.bagsu() && p.getInt("practiceColorCustom", 0) == 0
        val hlStyle = p.getInt("highlightStyle", MainActivity.HL_BORDER_FILL)
            .coerceIn(MainActivity.HL_BORDER_FILL, MainActivity.HL_FILL)
        val strength = p.getInt("highlightStrength", 55).coerceIn(0, 100)
        val dark = a.contrast(a.card) == -1
        val fillAmount = (if (dark) 0.08f else 0.05f) + (strength / 100f) * (if (dark) 0.28f else 0.18f)
        val strokeDp = if (strength < 25) 1 else if (strength > 78) 3 else 2

        bgColor = when {
            hlStyle == MainActivity.HL_BORDER -> Color(a.card)
            bagsuWarm -> {
                val warmFill = if (dark) 0xff39290f.toInt() else 0xfffff2d5.toInt()
                Color(a.tone(a.card, warmFill, min(1f, 0.45f + strength / 160f)))
            }
            else -> {
                val amt = if (hlStyle == MainActivity.HL_FILL) min(0.42f, fillAmount * 1.35f) else fillAmount
                Color(a.tone(a.card, headColor, amt))
            }
        }
        border = if (hlStyle != MainActivity.HL_FILL) {
            val strokeCol = if (bagsuWarm) (if (dark) 0xffffc247.toInt() else 0xffc18416.toInt()) else headColor
            BorderStroke(strokeDp.dp, Color(strokeCol))
        } else {
            null
        }
    } else {
        headColor = a.accent
        bgColor = Color(a.card)
        border = cardBorder(a)
    }

    val time = if (pair in 1..Data.TIMES.size) Data.TIMES[pair - 1] else ""
    val headerText = "$pair пара  •  $time" + if (lessonType.isEmpty() || !p.getBoolean("showLessonType", true)) "" else "  $lessonType"
    val teacher = Data.teacherLabel(o.optString("teacher"))
    val room = o.optString("room")

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(radius.dp),
        border = border,
        modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if(dimmed) .55f else 1f }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = pad, top = pad, end = pad, bottom = pad + 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = headerText,
                fontSize = (13*scale).sp,
                color = txtColor(a, headColor)
            )
            Text(
                text = title,
                fontSize = (19*scale).sp,
                fontWeight = fontWeightForSize(a, 19),
                color = Color(a.ink)
            )
            if(p.getBoolean("lessonCountdown",false)) countdown?.let {
                Text(it, fontSize = (12*scale).sp, color = Color(a.muted))
            }
            if (teacher.isNotEmpty() && p.getBoolean("showTeacher",true)) {
                Text(
                    text = teacher,
                    fontSize = (14*scale).sp,
                    color = Color(a.muted)
                )
            }
            if (room.isNotEmpty()) {
                Text(
                    text = "Аудитория $room",
                    fontSize = (14*scale).sp,
                    color = Color(a.secondaryAccent)
                )
            }
        }
    }
}

@Composable
private fun BackPill(a: MainActivity, label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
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
    FilledTonalButton(
        onClick = onClick,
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
    var localRevision by remember { mutableIntStateOf(0) }
    var layoutMode by remember { mutableIntStateOf(a.getSettingsLayout(p)) }
    var activeTab by remember { mutableIntStateOf(a.activeSettingsTab.coerceIn(0, 1)) }
    var gearAnimMode by remember { mutableIntStateOf(0) }
    var colorPickerRequest by remember { mutableStateOf<ColorPickerRequest?>(null) }
    var showGradientDialog by remember { mutableStateOf(false) }
    var fullPreview by remember { mutableStateOf(false) }

    fun refreshThemeAndUi() {
        a.loadTheme()
        ComposeUi.bumpRevision()
        localRevision++
        preview.changed()
    }

    val ui = JuiceDesign.settingsScheme(a, extRev + localRevision)
    MaterialTheme(colorScheme = ui) {
    CompositionLocalProvider(LocalSettingsPreview provides preview) {
    @Suppress("UNUSED_VARIABLE")
    val revRead = localRevision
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
                                contentColor = Color(UiPreferences.readable(a.accent,a.card,4.5)))) { Text("Закрыть") }
                        }
                        JuiceDesign.FullPreview(a, extRev, Modifier.weight(1f).fillMaxWidth()) { pair, title, type, teacher, room, countdown ->
                            LessonCard(a, JSONObject().put("pair",pair).put("title",title).put("type",type)
                                .put("teacher",teacher).put("room",room), countdown)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ui.background)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(start = insetLeft + 12.dp, end = insetRight + 16.dp,
                top = insetTop + 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.IconButton(onClick = {
                    a.savedAppearanceScrollY = 0
                    a.returnToSchedule()
                }) { Icon(Icons.Default.ArrowBack, "Назад", tint = ui.onSurface) }
                Text("Настройки", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ui.onSurface,
                    modifier = Modifier.weight(1f))
                val hasUpdate = AppUpdate.available(a)
                TextButton(onClick = { AppUpdate.action(a) }) {
                    Text(if (hasUpdate) "Обновить" else "Версия", color = ui.primary)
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

        // Keep a single settings content tree, including during rapid tab changes.
        val stageKey = if (layoutMode == 1) Pair(1, activeTab) else Pair(0, 0)
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
        key(stageKey) {
            val (mode, tab) = stageKey
            val scrollState = rememberScrollState()
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(
                            start = 20.dp + insetLeft,
                            top = 6.dp,
                            end = 20.dp + insetRight,
                            bottom = insetBottom + 24.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JuiceDesign.Settings(a, extRev) { fullPreview = true }
                    if (mode == 0 || tab == 0) {
                        if (JuiceDesign.mode(a, revRead) != 6) {
                            val ref = p.getBoolean("juiceReferenceColors", true)
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(ui.surface)
                                .clickable {
                                    p.edit().putBoolean("juiceReferenceColors", !ref).apply()
                                    refreshThemeAndUi()
                                }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Цвета макета", fontSize = 16.sp, color = ui.onSurface, fontWeight = FontWeight.Medium)
                                    Text(if (ref) "Своя палитра расписания" else "Используется тема приложения",
                                        color = ui.onSurfaceVariant, fontSize = 13.sp)
                                }
                                Switch(checked = ref, onCheckedChange = {
                                    p.edit().putBoolean("juiceReferenceColors", it).apply()
                                    refreshThemeAndUi()
                                })
                            }
                        }
                    }
                    if (mode == 1) {
                        if (tab == 0) {
                            SettingsSection(a, "Фон") {
BackgroundControlsSection(
                                a = a,
                                p = p,
                                dark = dark,
                                gearAnimMode = gearAnimMode,
                                onConsumeGearAnim = { gearAnimMode = 0 },
                                onSetGearAnim = { gearAnimMode = it },
                                onOpenGradientDialog = { showGradientDialog = true },
                                onOpenColorPicker = { colorPickerRequest = it },
                                onChanged = { refreshThemeAndUi() }
                            )
                            }
                            SettingsSection(a, "Тема и цвета") {
ThemeControlsSection(
                                a = a,
                                p = p,
                                dark = dark,
                                onOpenColorPicker = { colorPickerRequest = it },
                                onChanged = { refreshThemeAndUi() }
                            )
                            }
                        } else {
                            SettingsSection(a, "Карточки и расписание") {
LessonControlsSection(
                                a = a,
                                p = p,
                                onOpenColorPicker = { colorPickerRequest = it },
                                onChanged = { refreshThemeAndUi() }
                            )
                            }
                            SettingsSection(a, "Приложение") {
SettingsLayoutAndAppSection(
                                a = a,
                                layoutMode = layoutMode,
                                onSelectLayout = { m ->
                                    if (layoutMode != m) {
                                        activeTab = 0
                                        a.activeSettingsTab = 0
                                        p.edit().putInt("settingsLayout", m).apply()
                                        layoutMode = m
                                        preview.changed()
                                    }
                                }
                            )
                            }
                        }
                    } else {
                        SettingsSection(a, "Тема и цвета") {
ThemeControlsSection(
                            a = a,
                            p = p,
                            dark = dark,
                            onOpenColorPicker = { colorPickerRequest = it },
                            onChanged = { refreshThemeAndUi() }
                        )
                            }
                        SettingsSection(a, "Фон") {
BackgroundControlsSection(
                            a = a,
                            p = p,
                            dark = dark,
                            gearAnimMode = gearAnimMode,
                            onConsumeGearAnim = { gearAnimMode = 0 },
                            onSetGearAnim = { gearAnimMode = it },
                            onOpenGradientDialog = { showGradientDialog = true },
                            onOpenColorPicker = { colorPickerRequest = it },
                            onChanged = { refreshThemeAndUi() }
                        )
                            }
                        SettingsSection(a, "Карточки и расписание") {
LessonControlsSection(
                            a = a,
                            p = p,
                            onOpenColorPicker = { colorPickerRequest = it },
                            onChanged = { refreshThemeAndUi() }
                        )
                            }
                        SettingsSection(a, "Приложение") {
SettingsLayoutAndAppSection(
                            a = a,
                            layoutMode = layoutMode,
                            onSelectLayout = { m ->
                                if (layoutMode != m) {
                                    activeTab = 0
                                    a.activeSettingsTab = 0
                                    p.edit().putInt("settingsLayout", m).apply()
                                    layoutMode = m
                                        preview.changed()
                                }
                            }
                        )
                            }
                    }
                    Spacer(Modifier.height(0.dp))
                }

                FancyScrollbar(
                    a = a,
                    scrollState = scrollState,
                    topPad = 8.dp,
                    bottomPad = max(12f, insetBottom.value + 12f).dp
                )
            }
        }
            AutoSettingsPreview(a, extRev, preview, Modifier.align(Alignment.TopCenter)
                .padding(start = 16.dp + insetLeft, end = 16.dp + insetRight, top = 6.dp))
        }
    }

    val activePicker = colorPickerRequest
    if (activePicker != null) {
        ColorPickerDialog(
            a = a,
            request = activePicker,
            onLiveUpdated = { color ->
                val key = activePicker.previewKey
                if(key != null) preview.update(key,color) else preview.changed()
            },
            onDismiss = {
                colorPickerRequest = null
                activePicker.onDone()
                preview.finish()
                refreshThemeAndUi()
            }
        )
    }

    if (showGradientDialog) {
        GradientAngleDialog(
            a = a,
            p = p,
            onAngleChanged = { angle -> preview.update("gradientAngle",angle) },
            onDismiss = {
                showGradientDialog = false
                preview.finish()
                Widget.refresh(a)
                refreshThemeAndUi()
            }
        )
    }
}
}

}

@Composable
private fun AutoSettingsPreview(a: MainActivity, revision: Int, state: SettingsPreviewState, modifier: Modifier) {
    val trigger = state.trigger
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(trigger) {
        if(trigger > 0) {
            visible = true
            delay(2200)
            visible = false
        }
    }
    AnimatedVisibility(visible = visible, modifier = modifier,
        enter = slideInVertically(tween(190, easing = FastOutSlowInEasing)) { -it / 3 } + fadeIn(tween(150)),
        exit = slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { -it / 3 } + fadeOut(tween(150))) {
        Surface(modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(20.dp)),
            color = Color(a.card), shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(a.muted).copy(alpha=.2f))) {
            JuiceDesign.AutoPreview(a, revision, state.draft, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SettingsSection(a: MainActivity, title: String, content: @Composable () -> Unit) {
    val ui = MaterialTheme.colorScheme
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    val (icon, summary) = when (title) {
        "Тема и цвета" -> Icons.Default.Palette to "Режим темы и палитра"
        "Фон" -> Icons.Default.Wallpaper to "Яркость, контраст и градиент"
        "Карточки и расписание" -> Icons.Default.CalendarMonth to "Вид пар, анимации и уведомления"
        else -> Icons.Default.Tune to "Вид настроек и обновления"
    }
    val accent = ui.primary
    val duration = UiPreferences.motion(a)
    Surface(color = ui.surface, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(42.dp).background(lerp(ui.surface, accent, .14f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center) { Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ui.onSurface)
                    if (!expanded) Text(summary, fontSize = 13.sp, lineHeight = 17.sp, color = ui.onSurfaceVariant)
                }
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    if (expanded) "Свернуть" else "Развернуть", tint = ui.onSurfaceVariant)
            }
            AnimatedVisibility(expanded, enter = androidx.compose.animation.expandVertically(tween(duration)),
                exit = androidx.compose.animation.shrinkVertically(tween(duration))) {
                Column(Modifier.fillMaxWidth().background(ui.background).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
            }
        }
    }
}

@Composable
private fun SettingsPreviewBlock(
    a: MainActivity,
    p: SharedPreferences,
    modifier: Modifier = Modifier,
    expanded: Boolean = false
) {
    val rev = LocalExternalRevision.current
    if (JuiceDesign.mode(a, rev) != 6) {
        JuiceDesign.Preview(a, rev, modifier, expanded)
        return
    }
    val radius = p.getInt("radius", 22)
    val hlPractice = p.getBoolean("highlightPractice", true)
    val hlCredit = p.getBoolean("highlightCredit", true)
    val dark = a.contrast(a.card) == -1
    val hlStyle = p.getInt("highlightStyle", MainActivity.HL_BORDER_FILL)
        .coerceIn(MainActivity.HL_BORDER_FILL, MainActivity.HL_FILL)
    val strength = p.getInt("highlightStrength", 55).coerceIn(0, 100)
    val fillAmount = (if (dark) 0.08f else 0.05f) + (strength / 100f) * (if (dark) 0.28f else 0.18f)
    val strokeDp = if (strength < 25) 1 else if (strength > 78) 3 else 2

    fun previewCardStyle(color: Int, bagsuWarm: Boolean): Pair<Color, BorderStroke?> {
        val bgCol = when {
            hlStyle == MainActivity.HL_BORDER -> Color(a.card)
            bagsuWarm -> {
                val warmFill = if (dark) 0xff39290f.toInt() else 0xfffff2d5.toInt()
                Color(a.tone(a.card, warmFill, min(1f, 0.45f + strength / 160f)))
            }
            else -> {
                val amt = if (hlStyle == MainActivity.HL_FILL) min(0.42f, fillAmount * 1.35f) else fillAmount
                Color(a.tone(a.card, color, amt))
            }
        }
        val b = if (hlStyle != MainActivity.HL_FILL) {
            val strokeCol = if (bagsuWarm) (if (dark) 0xffffc247.toInt() else 0xffc18416.toInt()) else color
            BorderStroke(strokeDp.dp, Color(strokeCol))
        } else {
            null
        }
        return bgCol to b
    }

    Column(modifier = modifier.background(Color(a.card), RoundedCornerShape(12.dp)).padding(8.dp)) {
        Text("БАГСУ · ОГБ-21-3", fontSize = 11.sp, color = Color(UiPreferences.readable(a.muted,a.card,4.5)))
        Text(Data.date(Data.today()), fontSize = if(expanded) 22.sp else 15.sp,
            fontWeight = FontWeight.SemiBold, color = Color(UiPreferences.readable(a.ink,a.card,4.5)))
        Text(
            text = "Предпросмотр · ${a.currentThemeSummary()}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(a.accent)
        )
        Spacer(Modifier.height(4.dp))

        Surface(
            color = Color(a.card),
            shape = RoundedCornerShape(radius.dp),
            border = cardBorder(a),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                Text(text = "2 пара  •  10:10–11:40", fontSize = 11.sp, color = Color(a.accent))
                Text(
                    text = "История государственного и муниципального управления",
                    fontSize = 14.sp,
                    color = Color(a.ink),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Севастьянов С. А.  ·  401Ц",
                    fontSize = 11.sp,
                    color = Color(a.secondaryAccent),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(5.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val pCol = a.resolvedPracticeAccent()
            val (pBg, pBorder) = if (hlPractice) {
                previewCardStyle(pCol, a.bagsu() && p.getInt("practiceColorCustom", 0) == 0)
            } else {
                Color(a.card) to cardBorder(a)
            }
            Surface(
                color = pBg,
                shape = RoundedCornerShape(radius.dp),
                border = pBorder,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = "3 пара · Практика",
                        fontSize = 11.sp,
                        color = Color(if (hlPractice) pCol else a.accent),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Самоменеджмент",
                        fontSize = 13.sp,
                        color = Color(a.ink),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val cCol = a.resolvedCreditAccent()
            val (cBg, cBorder) = if (hlCredit) {
                previewCardStyle(cCol, false)
            } else {
                Color(a.card) to cardBorder(a)
            }
            Surface(
                color = cBg,
                shape = RoundedCornerShape(radius.dp),
                border = cBorder,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = "4 пара · Зачёт",
                        fontSize = 11.sp,
                        color = Color(if (hlCredit) cCol else a.accent),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Философия",
                        fontSize = 13.sp,
                        color = Color(a.ink),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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

    Text(
        text = "Из системы и обоев",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    Text(
        text = "Подбирается автоматически под ваши обои и палитру Android.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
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
        color = MaterialTheme.colorScheme.onSurfaceVariant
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
        text = "Нажмите на элемент, чтобы выбрать точный цвет вручную.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            Triple("background", "Фон", a.bg),
            Triple("surface", "Карточка", a.card)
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
                            if (key == "background" && a.getBgStyle(p) != MainActivity.BG_GRADIENT) {
                                ed.putInt("background2", c).putInt("customBase_background2", c)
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
    SliderCardRow(
        a = a,
        title = "Яркость фона",
        previewKey = "bgBrightness",
        value = p.getInt("bgBrightness", 50),
        onLiveChange = { valPct ->
            p.edit().putInt("bgBrightness", valPct).apply()
            onChanged()
        },
        onDone = { Widget.refresh(a) }
    )
    SliderCardRow(
        a = a,
        title = "Контраст",
        previewKey = "themeContrast",
        value = p.getInt("themeContrast", 50),
        onLiveChange = { valPct ->
            p.edit().putInt("themeContrast", valPct).apply()
            onChanged()
        },
        onDone = { Widget.refresh(a) }
    )
    val bgStyle = a.getBgStyle(p)

    Text(
        text = "Стиль фона",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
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
        val activeStops = if (currentStops != null && currentStops.size >= 2) currentStops else a.bgGradientColors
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
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(a.card))
                        .let { m ->
                            val b = cardBorder(a)
                            if (b != null) m.border(b, RoundedCornerShape(14.dp)) else m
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
                        accent = a.accent,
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
                        color = Color(a.accent),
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
                            .background(Color(a.card))
                            .let { m ->
                                val b = cardBorder(a)
                                if (b != null) m.border(b, RoundedCornerShape(16.dp)) else m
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
                            color = Color(a.accent),
                            maxLines = 1
                        )
                    }
                }

                if (currentStops != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(a.card))
                            .let { m ->
                                val b = cardBorder(a)
                                if (b != null) m.border(b, RoundedCornerShape(16.dp)) else m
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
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

    @Composable fun Choice(label: String, key: String, items: List<String>, default: Int = 0) {
        Text(label, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
        MaterialSegmentedChoices(options = items, selectedIndex = p.getInt(key, default).coerceIn(items.indices),
            onSelect = { p.edit().putInt(key, it).apply(); onChanged() })
    }
    @Composable fun Toggle(label: String, key: String, default: Boolean) {
        val enabled = p.getBoolean(key, default)
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            .clickable { p.edit().putBoolean(key, !enabled).apply(); onChanged() },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = { p.edit().putBoolean(key, it).apply(); onChanged() },
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant))
        }
    }
    Text("Стартовый экран", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
    MaterialSegmentedChoices(options = listOf("День", "Неделя"), selectedIndex = if(p.getBoolean("startWeek",false)) 1 else 0,
        onSelect = { p.edit().putBoolean("startWeek", it == 1).apply(); onChanged() })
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
    JuiceDesign.LiveIndicatorSettings(a, p, onChanged)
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
        color = MaterialTheme.colorScheme.onSurfaceVariant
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

    Text(
        text = "Начертание текста",
        fontSize = 18.sp,
        fontWeight = fontWeightForSize(a, 18),
        color = MaterialTheme.colorScheme.onBackground
    )
    val clear = p.getBoolean("fontClear", false)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(false to "Мягкое", true to "Чёткое").forEach { (choice, label) ->
            val sel = clear == choice
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(if (sel) a.accent else a.card))
                    .let { mod ->
                        val b = if (!sel) cardBorder(a) else null
                        if (b != null) mod.border(b, RoundedCornerShape(16.dp)) else mod
                    }
                    .javaRippleClick(
                        a = a,
                        cornerRadiusDp = 16,
                        selected = sel,
                        contentDesc = "$label${if (sel) ", выбрано" else ""}"
                    ) {
                        p.edit().putBoolean("fontClear", choice).apply()
                        onChanged()
                    }
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 15.sp,
                    fontWeight = if (choice) FontWeight.Medium else FontWeight.Normal,
                    color = Color(if (sel) a.contrast(a.accent) else a.ink),
                    maxLines = 1
                )
            }
        }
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
        color = MaterialTheme.colorScheme.onSurfaceVariant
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
            color = Color(if (selected) a.accent else a.muted),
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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(a.card))
            .let { m ->
                val b = cardBorder(a)
                if (b != null) m.border(b, RoundedCornerShape(16.dp)) else m
            }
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
            color = Color(a.ink),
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
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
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
    val source = remember { MutableInteractionSource() }
    val dragging by source.collectIsDraggedAsState()
    val accent = Color(accentColor)
    Slider(
        value = value.coerceIn(0, safeMax).toFloat(),
        onValueChange = { onValueChange(it.roundToInt().coerceIn(0, safeMax)) },
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
        valueRange = 0f..safeMax.toFloat(),
        interactionSource = source,
        onValueChangeFinished = onValueChangeFinished,
        thumb = {
            Box(Modifier.width(14.dp).height(if (dragging) 40.dp else 34.dp)
                .background(accent, RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
                Spacer(Modifier.size(2.dp, 14.dp).background(MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(1.dp)))
            }
        },
        track = { state ->
            val fraction = (state.value / safeMax).coerceIn(0f, 1f)
            Row(Modifier.fillMaxWidth().height(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (fraction > 0) Spacer(Modifier.weight(fraction).fillMaxSize().padding(end = 11.dp)
                    .background(accent, RoundedCornerShape(10.dp, 3.dp, 3.dp, 10.dp)))
                if (fraction < 1) Box(Modifier.weight(1 - fraction).fillMaxSize().padding(start = 11.dp)
                    .background(Color(trackColor), RoundedCornerShape(3.dp, 10.dp, 10.dp, 3.dp)),
                    contentAlignment = Alignment.CenterEnd) {
                    if (fraction < .88f) Spacer(Modifier.padding(end = 6.dp).size(4.dp).background(accent, RoundedCornerShape(2.dp)))
                }
            }
        }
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
    val preview = LocalSettingsPreview.current
    val ui = MaterialTheme.colorScheme
    var localValue by remember(previewKey) { mutableIntStateOf(value) }
    var dragging by remember(previewKey) { mutableStateOf(false) }
    LaunchedEffect(value, dragging) { if(!dragging) localValue = value }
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
                modifier = Modifier.background(lerp(ui.surface, ui.primary, .16f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                text = "$localValue%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ui.primary
            )
        }
        Spacer(Modifier.height(6.dp))
        JavaSeekBar(
            value = localValue,
            max = 100,
            accentColor = ui.primary.toArgb(),
            trackColor = lerp(ui.surface, ui.onSurface, .18f).toArgb(),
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
            color = Color(a.bg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(a.tone(a.bg, a.ink, 0.16f))),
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
                    color = Color(a.ink)
                )
                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(currentColor))
                        .border(1.dp, Color(a.tone(a.bg, a.ink, 0.18f)), RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(a.card))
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
                        textStyle = TextStyle(fontSize = 15.sp, color = Color(a.ink)),
                        cursorBrush = SolidColor(Color(a.accent)),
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
                                .background(Color(a.card))
                                .javaRippleClick(a = a, cornerRadiusDp = 14) {
                                    request.onNeutralReset.invoke()
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Убрать / Сброс", fontSize = 14.sp, color = Color(a.ink))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(a.accent))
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
                            color = Color(a.contrast(a.accent))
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
    val cols = remember(a.bgGradientColors, a.bg, a.bg2) {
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
            color = Color(a.bg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(a.tone(a.bg, a.ink, 0.16f))),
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

                    val arrowColor = Color(a.accent)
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
                JuiceDesign.AutoPreview(a, LocalExternalRevision.current, "gradientAngle" to curDeg, Modifier.fillMaxWidth(), compact = true)
                Spacer(Modifier.height(8.dp))
                JavaSeekBar(
                    value = curDeg,
                    max = 360,
                    accentColor = a.accent,
                    trackColor = a.tone(a.card, a.ink, 0.25f),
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
                            .background(Color(a.card))
                            .javaRippleClick(a = a, cornerRadiusDp = 14) { animateToAngle(135) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Сброс (135°)", fontSize = 14.sp, color = Color(a.ink))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(a.accent))
                            .javaRippleClick(a = a, cornerRadiusDp = 14, selected = true) { commitAndClose() }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Готово",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(a.contrast(a.accent))
                        )
                    }
                }
            }
        }
    }
}
