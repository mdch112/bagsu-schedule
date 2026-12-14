package ru.bagsurb.schedule

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.util.Arrays
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.IntConsumer
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : MainActivityState() {
    class PaletteOption(
        val name: String,
        val shortName: String,
        val primary: Int,
        val secondary: Int,
        val surface: Int
    )

    internal inner class FancyScrollView(context: Context) : ScheduleScrollView(this@MainActivity, context)

    companion object {
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2
        const val BG_TONAL = 0
        const val BG_GRADIENT = 1
        const val BG_SOFT = 2
        const val BG_PURE = 3
        const val PALETTE_DYNAMIC = 0
        const val PALETTE_PRESET = 1
        const val PALETTE_CUSTOM = 2
        const val HL_BORDER_FILL = 0
        const val HL_BORDER = 1
        const val HL_FILL = 2
        const val BAGSU_INDEX = 6
        private val syncRunning = AtomicBoolean(false)
        private val syncExecutor = Executors.newSingleThreadExecutor()

        private fun runScheduleSync(context: Context) {
            syncExecutor.execute {
                try {
                    Sync.run(context)
                    Widget.refresh(context)
                } catch (error: Exception) {
                    SyncStatus.record(context, error)
                } finally {
                    syncRunning.set(false)
                    Data.prefs(context).edit().putLong("syncFinished", System.nanoTime()).apply()
                }
            }
        }

        @JvmStatic
        fun studyDay(date: LocalDate): LocalDate = ScheduleDates.studyDay(date)

        @JvmStatic
        fun shiftDay(current: LocalDate, weekly: Boolean, direction: Int): LocalDate =
            ScheduleDates.shiftDay(current, weekly, direction)
    }

    fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    fun style(): Int = 0

    fun getGradientDegrees(preferences: SharedPreferences): Int =
        GradientBackground.getDegrees(preferences)

    fun setGradientDegrees(preferences: SharedPreferences, degrees: Int) {
        GradientBackground.setDegrees(preferences, degrees)
    }

    fun gradientDrawable(colors: IntArray, degrees: Int, cornerPx: Float): Drawable =
        GradientBackground.drawable(this, colors, degrees, cornerPx)

    fun backdrop(): Drawable {
        val colors = if (bgGradientColors != null && bgGradientColors.size >= 2) {
            bgGradientColors
        } else {
            intArrayOf(bg, bg2)
        }
        return gradientDrawable(colors, getGradientDegrees(getPreferences(0)), 0f)
    }

    fun shape(color: Int, radius: Int): Drawable = CardShape.create(this, color, radius)

    fun txt(value: String?, size: Int, color: Int): TextView =
        LegacyViewFactory.text(this, value ?: "", size, color)

    fun applyPressFeedback(view: View) {
        LegacyViewFactory.applyPressFeedback(this, view)
    }

    fun ensureWindowHost() {
        if (windowHost != null) return
        windowHost = FrameLayout(this)
        backdropView = View(this).apply { background = backdrop() }
        windowHost.addView(backdropView, FrameLayout.LayoutParams(-1, -1))
        pageHost = FrameLayout(this).apply {
            clipChildren = true
            clipToPadding = true
        }
        windowHost.addView(pageHost, FrameLayout.LayoutParams(-1, -1))
        super.setContentView(windowHost)
    }

    override fun setContentView(view: View?) {
        if (view != null) WindowPages.setContent(this, view)
    }

    @Suppress("DEPRECATION")
    fun setupEdgeToEdge() {
        val window = window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 28) {
            window.navigationBarDividerColor = Color.TRANSPARENT
            val layoutParams = window.attributes
            layoutParams.layoutInDisplayCutoutMode =
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            window.attributes = layoutParams
        }
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        window.decorView.setOnApplyWindowInsetsListener { view, insets ->
            var top: Int
            var bottom: Int
            var left: Int
            var right: Int
            if (Build.VERSION.SDK_INT >= 30) {
                val systemInsets = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                top = systemInsets.top
                bottom = systemInsets.bottom
                left = systemInsets.left
                right = systemInsets.right
            } else {
                @Suppress("DEPRECATION")
                val legacyTop = insets.systemWindowInsetTop
                @Suppress("DEPRECATION")
                val legacyBottom = insets.systemWindowInsetBottom
                @Suppress("DEPRECATION")
                val legacyLeft = insets.systemWindowInsetLeft
                @Suppress("DEPRECATION")
                val legacyRight = insets.systemWindowInsetRight
                top = legacyTop
                bottom = legacyBottom
                left = legacyLeft
                right = legacyRight
            }
            if (top != insetTop || bottom != insetBottom || left != insetLeft || right != insetRight) {
                insetTop = top
                insetBottom = bottom
                insetLeft = left
                insetRight = right
                view.post {
                    if (editing) appearance() else show()
                }
            }
            insets
        }
        changesPage = savedInstanceState?.getBoolean("changesPage") ?: intent.getBooleanExtra("changes", false)
        editing = savedInstanceState?.getBoolean("editing") ?: false
        week = savedInstanceState?.getBoolean("week") ?: getPreferences(0).getBoolean("startWeek", false)
        activeSettingsTab = savedInstanceState?.getInt("settingsTab") ?: 0
        savedInstanceState?.getString("day")?.let { savedDay ->
            runCatching { LocalDate.parse(savedDay) }.getOrNull()?.let { day = it }
        }
        loadTheme()
        ensureWindowHost()
        Worker.setup(this)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        } else {
            Worker.flushPendingNotifications(this)
        }
        show()
        if (savedInstanceState == null) sync()
        AppUpdate.check(this, false)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("changesPage", changesPage)
        outState.putBoolean("editing", editing)
        outState.putBoolean("week", week)
        outState.putInt("settingsTab", activeSettingsTab)
        outState.putString("day", day.toString())
        super.onSaveInstanceState(outState)
    }

    private val refreshSchedule = Runnable {
        busy = syncRunning.get()
        ComposeUi.bumpRevision()
    }
    private val scheduleListener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
        if (key == "unread" && changesPage && !editing && prefs.getInt("unread", 0) > 0) {
            prefs.edit().putInt("unread", 0).apply()
        }
        when (key) {
            "data", "history", "status", "lastCheck", "unread", "syncFinished" -> {
                window.decorView.removeCallbacks(refreshSchedule)
                window.decorView.postOnAnimation(refreshSchedule)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Data.prefs(this).registerOnSharedPreferenceChangeListener(scheduleListener)
        busy = syncRunning.get()
        ComposeUi.bumpRevision()
    }

    override fun onStop() {
        Data.prefs(this).unregisterOnSharedPreferenceChangeListener(scheduleListener)
        window.decorView.removeCallbacks(refreshSchedule)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        Worker.flushPendingNotifications(this)
        val oldBg = bg
        val oldBg2 = bg2
        val oldCard = card
        val oldAccent = accent
        val oldSecondary = secondaryAccent
        val oldGradient = bgGradientColors?.clone()
        loadTheme()
        if (bg != oldBg || bg2 != oldBg2 || card != oldCard || accent != oldAccent ||
            secondaryAccent != oldSecondary || !Arrays.equals(oldGradient, bgGradientColors)
        ) {
            Widget.refresh(this)
            if (editing) appearance() else show()
        }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            Worker.flushPendingNotifications(this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("changes", false)) {
            changesPage = true
            editing = false
            pendingPageAnim = 1
            show()
        }
    }

    fun sync() {
        if (!syncRunning.compareAndSet(false, true)) return
        busy = true
        ComposeUi.bumpRevision()
        runScheduleSync(applicationContext)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val handled = ScheduleGestures.handle(this, event)
        return handled ?: super.dispatchTouchEvent(event)
    }

    fun dispatchOriginal(event: MotionEvent): Boolean = super.dispatchTouchEvent(event)

    fun headerIcon(gear: Boolean, click: Runnable): View = HeaderIcon.create(this, gear, click)

    fun chevronButton(right: Boolean, description: String, click: Runnable): View =
        LegacyViewFactory.chevronButton(this, right, description, click)

    fun clearDragNeighbors(keep: View?) {
        if (dragPrevPage != null && dragPrevPage !== keep) {
            dragPrevPage.animate().cancel()
            if (scheduleStage != null) scheduleStage.removeView(dragPrevPage)
            dragPrevPage = null
        }
        if (dragNextPage != null && dragNextPage !== keep) {
            dragNextPage.animate().cancel()
            if (scheduleStage != null) scheduleStage.removeView(dragNextPage)
            dragNextPage = null
        }
    }

    internal fun buildSchedulePage(targetDay: LocalDate): FancyScrollView =
        SchedulePage.build(this, targetDay)

    fun useCompose(): Boolean = true

    fun isTopComposeView(tag: String): Boolean {
        if (pendingPageAnim != 0 || pageHost == null || pageHost.childCount == 0) return false
        val top = pageHost.getChildAt(pageHost.childCount - 1)
        return top != null && tag == top.tag && top.isAttachedToWindow
    }

    private fun renderCompose() {
        ensureWindowHost()
        pendingPageAnim = 0
        val root = (0 until pageHost.childCount).map { pageHost.getChildAt(it) }
            .firstOrNull { it is androidx.compose.ui.platform.ComposeView && it.tag == "compose_root" }
            ?: ComposeUi.root(this)
        for (i in pageHost.childCount - 1 downTo 0) {
            val child = pageHost.getChildAt(i)
            child.animate().cancel()
            if (child !== root) pageHost.removeViewAt(i)
        }
        if (root.parent !== pageHost) pageHost.addView(root, FrameLayout.LayoutParams(-1, -1))
        root.alpha = 1f
        root.translationX = 0f
        root.translationY = 0f
        ComposeUi.bumpRevision()
    }

    fun show() {
        if (useCompose()) {
            composeAdvancedSettings = false
            if (changesPage && !editing) Data.prefs(this).edit().putInt("unread", 0).apply()
            renderCompose()
            return
        }
        if (editing) {
            refreshPreview()
            return
        }
        if (changesPage) {
            showChanges()
            return
        }
        loadTheme()
        clearDragNeighbors(null)

        val reuseShell = pendingPageAnim == 0 &&
            scheduleShell != null &&
            pageHost != null &&
            scheduleShell.parent === pageHost &&
            pageHost.indexOfChild(scheduleShell) == pageHost.childCount - 1 &&
            scheduleShell.isAttachedToWindow &&
            scheduleTopBox != null &&
            scheduleStage != null
        if (!reuseShell) {
            scheduleShell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            scheduleTopBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            scheduleStage = FrameLayout(this).apply {
                clipChildren = true
                clipToPadding = true
            }
            scheduleShell.addView(scheduleTopBox, LinearLayout.LayoutParams(-1, -2))
            scheduleShell.addView(scheduleStage, LinearLayout.LayoutParams(-1, 0, 1f))
            schedulePage = null
        }
        ScheduleHeader.build(this, reuseShell)
        ScheduleTransition.show(this, reuseShell)
    }

    fun modeSwitch(): View = ScheduleHeader.modeSwitch(this)

    fun showChanges() {
        if (useCompose()) {
            changesPage = true
            editing = false
            Data.prefs(this).edit().putInt("unread", 0).apply()
            renderCompose()
            return
        }
        ChangesPage.show(this)
    }

    fun navIcon(kind: String, label: String, click: Runnable, count: Int): View =
        NavIcon.create(this, kind, label, click, count)

    fun luminance(color: Int): Int = ThemeColors.luminance(color)
    fun contrast(color: Int): Int = ThemeColors.contrast(color)
    fun tone(base: Int, tint: Int, amount: Float): Int = ThemeColors.tone(base, tint, amount)
    fun colorSaturation(color: Int): Float = ThemeColors.colorSaturation(color)
    fun shiftHue(color: Int, degrees: Float): Int = ThemeColors.shiftHue(color, degrees)
    fun hueDistance(first: Int, second: Int): Float = ThemeColors.hueDistance(first, second)

    fun adaptAccent(color: Int, dark: Boolean): Int = ThemeColors.adaptAccent(color, dark)
    fun adaptBackground(color: Int, dark: Boolean): Int = ThemeColors.adaptBackground(color, dark)
    fun adaptSurface(color: Int, dark: Boolean): Int = ThemeColors.adaptSurface(color, dark)

    fun systemColor(name: String, fallback: Int): Int = SystemPalette.systemColor(this, name, fallback)
    fun readWallpaperSeeds(): IntArray? = SystemPalette.readWallpaperSeeds(this)
    fun ensureDistinctSecondary(primary: Int, candidate: Int, dark: Boolean): Int =
        SystemPalette.ensureDistinctSecondary(this, primary, candidate, dark)

    fun dynamicPalettes(dark: Boolean): Array<PaletteOption> =
        SystemPalette.dynamicPalettes(this, dark)

    fun getThemeMode(preferences: SharedPreferences): Int = ThemePreferences.themeMode(preferences)
    fun isDarkTheme(preferences: SharedPreferences): Boolean = ThemePreferences.isDarkTheme(this, preferences)
    fun getBgStyle(preferences: SharedPreferences): Int = ThemePreferences.bgStyle(preferences)
    fun getPaletteMode(preferences: SharedPreferences): Int = ThemePreferences.paletteMode(preferences)
    fun loadGradientStops(preferences: SharedPreferences): IntArray? = ThemePreferences.loadGradientStops(preferences)
    fun saveGradientStops(preferences: SharedPreferences, stops: IntArray?) {
        ThemePreferences.saveGradientStops(preferences, stops)
    }

    fun computeSchemeColors(
        primary: Int,
        secondary: Int,
        surfaceOverride: Int,
        isBagsu: Boolean,
        dark: Boolean,
        backgroundStyle: Int
    ): IntArray = ThemeColors.computeSchemeColors(
        primary, secondary, surfaceOverride, isBagsu, dark, backgroundStyle
    )

    fun circleInnerTint(dark: Boolean, primary: Int): Int =
        tone(if (dark) 0xff222532.toInt() else Color.WHITE, primary, if (dark) 0.42f else 0.30f)

    fun persistResolvedColors(preferences: SharedPreferences) {
        ThemeLoader.persistResolvedColors(this, preferences)
    }

    fun applyBrightnessToColor(color: Int, brightness: Int): Int =
        ThemeLoader.applyBrightnessToColor(this, color, brightness)

    fun loadTheme() {
        ThemeLoader.load(this)
    }

    fun selectThemeMode(mode: Int) = ThemeActions.selectThemeMode(this, mode)
    fun selectBgStyle(backgroundStyle: Int) = ThemeActions.selectBgStyle(this, backgroundStyle)
    fun selectDynamicPalette(dynamicIndex: Int) = ThemeActions.selectDynamicPalette(this, dynamicIndex)
    fun selectPresetPalette(paletteIndex: Int) = ThemeActions.selectPresetPalette(this, paletteIndex)
    fun enterCustomPaletteMode() = ThemeActions.enterCustomPaletteMode(this)

    fun action(label: String, run: Runnable): TextView = SettingsButtons.action(this, label, run)
    fun backPill(label: String, run: Runnable?): View = SettingsButtons.backPill(this, label, run)
    fun checkAction(label: String, selected: Boolean, run: Runnable?): View =
        SettingsButtons.checkAction(this, label, selected, run)

    fun buildFrostedScrollScreen(scroll: ScrollView, header: View, trackAppearanceRefs: Boolean): FrameLayout =
        FrostedScrollScreen.build(this, scroll, header, trackAppearanceRefs)

    fun refreshPreview() {
        SettingsPreview.refresh(this)
    }

    fun currentThemeSummary(): String {
        val preferences = getPreferences(0)
        val mode = getPaletteMode(preferences)
        val dark = isDarkTheme(preferences)
        if (mode == PALETTE_CUSTOM) return "Свои цвета"
        if (mode == PALETTE_DYNAMIC) {
            val dynamic = dynamicPalettes(dark)
            val index = preferences.getInt("dynamicIndex", 0).coerceIn(0, dynamic.size - 1)
            return dynamic[index].name
        }
        val index = preferences.getInt("paletteChoice", 0).coerceIn(0, paletteNames.size - 1)
        return paletteNames[index]
    }

    fun paletteCircle(primary: Int, secondary: Int, innerTint: Int, selected: Boolean): View =
        PaletteViews.circle(this, primary, secondary, innerTint, selected)

    fun paletteItem(
        shortLabel: String,
        primary: Int,
        secondary: Int,
        innerTint: Int,
        selected: Boolean,
        contentDescription: String,
        click: Runnable
    ): View = PaletteViews.item(this, shortLabel, primary, secondary, innerTint, selected, contentDescription, click)

    fun colorChip(label: String, colorValue: Int, click: Runnable): View =
        PaletteViews.colorChip(this, label, colorValue, click)

    fun sliderRow(title: String, value: Int, onLiveChange: IntConsumer, onDone: Runnable?): View =
        SettingsControls.sliderRow(this, title, value, onLiveChange, onDone)

    fun getSettingsLayout(preferences: SharedPreferences): Int =
        preferences.getInt("settingsLayout", 0).coerceIn(0, 1)

    fun settingsHeader(titleText: String, onBack: Runnable): LinearLayout =
        SettingsControls.settingsHeader(this, titleText, onBack)

    fun settingsTabsBar(): View = SettingsControls.settingsTabsBar(this)

    fun addThemeControls(panel: LinearLayout, scroll: ScrollView, preferences: SharedPreferences, dark: Boolean) {
        ThemeSettings.add(this, panel, scroll, preferences, dark)
    }

    fun addBackgroundControls(panel: LinearLayout, scroll: ScrollView, preferences: SharedPreferences, dark: Boolean) {
        val backgroundStyle = getBgStyle(preferences)
        BackgroundSettings.addStyleChoices(this, panel, scroll, backgroundStyle)
        if (backgroundStyle == BG_GRADIENT) GradientSettings.add(this, panel, scroll, preferences, dark)

        add(panel, txt("Яркость и контраст", 18, -1))
        add(
            panel,
            sliderRow(
                "Яркость фона",
                preferences.getInt("bgBrightness", 50),
                { value -> preferences.edit().putInt("bgBrightness", value).apply() },
                { Widget.refresh(this) }
            )
        )
        add(
            panel,
            sliderRow(
                "Контраст",
                preferences.getInt("themeContrast", 50),
                { value -> preferences.edit().putInt("themeContrast", value).apply() },
                { Widget.refresh(this) }
            )
        )
    }

    fun addLessonControls(panel: LinearLayout, scroll: ScrollView, preferences: SharedPreferences) {
        LessonSettings.add(this, panel, scroll, preferences)
    }

    fun addSettingsLayoutAndAppControls(panel: LinearLayout, preferences: SharedPreferences) {
        SettingsControls.addLayoutAndAppControls(this, panel, preferences)
    }

    fun appearance() {
        if (useCompose()) {
            composeAdvancedSettings = false
            editing = true
            renderCompose()
            return
        }
        SettingsScreen.show(this)
    }

    internal fun returnToSchedule() {
        if (editing) {
            editing = false
            savedAppearanceScrollY = 0
            pendingPageAnim = -1
            Widget.refresh(this)
            show()
        } else if (changesPage) {
            changesPage = false
            pendingPageAnim = -1
            show()
        }
    }

    fun openColorPicker(
        title: String,
        initial: Int,
        onColor: IntConsumer,
        onDone: Runnable?,
        onNeutralReset: Runnable?
    ) {
        ColorPicker.open(this, title, initial, onColor, onDone, onNeutralReset)
    }

    fun gradientDirectionName(degrees: Int): String = when (degrees) {
        0 -> "↑ Вверх"
        45 -> "↗ Диагональ"
        90 -> "→ Вправо"
        135 -> "↘ Диагональ"
        180 -> "↓ Вниз"
        225 -> "↙ Диагональ"
        270 -> "← Влево"
        315 -> "↖ Диагональ"
        else -> "Свой угол"
    }

    fun openGradientAngleDialog(stops: IntArray?, onChanged: IntConsumer?, onDone: Runnable?) {
        GradientAngleDialog.open(this, stops, onChanged, onDone)
    }

    fun bagsu(): Boolean = LessonHighlight.bagsu(this)
    fun resolvedPracticeAccent(): Int = LessonHighlight.practiceAccent(this)
    fun resolvedCreditAccent(): Int = LessonHighlight.creditAccent(this)
    fun highlightShape(color: Int, bagsuWarm: Boolean): GradientDrawable =
        LessonHighlight.shape(this, color, bagsuWarm)

    fun renderInto(container: LinearLayout, date: LocalDate) {
        SchedulePage.renderInto(this, container, date)
    }
}
