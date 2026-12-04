package ru.bagsurb.schedule

import android.graphics.Color
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout

internal object SettingsScreen {
    @JvmStatic fun show(a: MainActivity) {
        a.editing = true
        a.loadTheme()
        a.appearanceBlurHeader = null
        a.appearanceBottomFade = null
        val p = a.getPreferences(0)
        val dark = a.isDarkTheme(p)
        val layoutMode = a.getSettingsLayout(p)
        val reuse = a.pendingPageAnim == 0 &&
            a.settingsRoot != null && a.pageHost != null &&
            a.settingsRoot.parent === a.pageHost &&
            a.pageHost.indexOfChild(a.settingsRoot) == a.pageHost.childCount - 1 &&
            a.settingsRoot.isAttachedToWindow &&
            a.settingsTopBox != null && a.settingsTabsSlot != null && a.settingsStage != null
        if (!reuse) {
            a.settingsRoot = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            a.settingsTopBox = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            a.settingsTabsSlot = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            a.settingsStage = FrameLayout(a).apply {
                clipChildren = true
                clipToPadding = true
            }
            a.settingsRoot.addView(a.settingsTopBox, LinearLayout.LayoutParams(-1, -2))
            a.settingsRoot.addView(a.settingsStage, LinearLayout.LayoutParams(-1, 0, 1f))
            a.settingsPage = null
        }
        a.appearanceRoot = a.settingsRoot
        a.settingsRoot.setBackgroundColor(Color.TRANSPARENT)
        a.settingsTopBox.removeAllViews()
        a.settingsTopBox.addView(a.settingsHeader("Настройки") {
            a.editing = false
            a.savedAppearanceScrollY = 0
            a.pendingPageAnim = -1
            Widget.refresh(a)
            a.show()
        }, LinearLayout.LayoutParams(-1, -2))
        a.preview = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(20) + a.insetLeft, a.dp(2), a.dp(20) + a.insetRight, a.dp(6))
        }
        a.refreshPreview()
        a.settingsTopBox.addView(a.preview, LinearLayout.LayoutParams(-1, -2))
        a.settingsTabsSlot.removeAllViews()
        if (layoutMode == 1) {
            a.settingsTabsSlot.visibility = View.VISIBLE
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(a.dp(20) + a.insetLeft, a.dp(2), a.dp(20) + a.insetRight, a.dp(6))
            a.settingsTabsSlot.addView(a.settingsTabsBar(), lp)
        } else a.settingsTabsSlot.visibility = View.GONE
        a.settingsTopBox.addView(a.settingsTabsSlot, LinearLayout.LayoutParams(-1, -2))
        if (reuse) a.applyPressFeedback(a.settingsTopBox)
        val scroll = a.FancyScrollView(a).apply {
            barTopPad = a.dp(8)
            barBotPad = maxOf(a.dp(12), a.insetBottom + a.dp(12))
            clipToPadding = false
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(a.dp(18))
        }
        a.appearanceScroll = scroll
        val panel = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            clipToPadding = false
            setPadding(a.dp(20) + a.insetLeft, a.dp(6), a.dp(20) + a.insetRight, a.insetBottom + a.dp(24))
        }
        scroll.addView(panel)
        if (layoutMode == 1) {
            a.activeSettingsTab = a.activeSettingsTab.coerceIn(0, 1)
            if (a.activeSettingsTab == 0) {
                a.addBackgroundControls(panel, scroll, p, dark)
                a.addThemeControls(panel, scroll, p, dark)
            } else {
                a.addLessonControls(panel, scroll, p)
                a.addSettingsLayoutAndAppControls(panel, p)
            }
        } else {
            a.addThemeControls(panel, scroll, p, dark)
            a.addBackgroundControls(panel, scroll, p, dark)
            a.addLessonControls(panel, scroll, p)
            a.addSettingsLayoutAndAppControls(panel, p)
        }
        val outgoing = a.settingsPage
        val direction = a.pendingSettingsTabDir
        a.pendingSettingsTabDir = 0
        val fadeLayout = a.animateModeChange
        a.animateModeChange = false
        for (i in a.settingsStage.childCount - 1 downTo 0) {
            val child = a.settingsStage.getChildAt(i)
            if (child !== outgoing) {
                child.animate().cancel()
                a.settingsStage.removeViewAt(i)
            }
        }
        a.settingsStage.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        a.settingsPage = scroll
        if (reuse) a.applyPressFeedback(scroll)
        if (reuse && outgoing != null && outgoing !== scroll && (direction != 0 || fadeLayout)) {
            outgoing.animate().cancel()
            val ease = PathInterpolator(.22f, 1f, .36f, 1f)
            if (direction != 0) {
                val w = maxOf(1f, (if (a.settingsStage.width > 0) a.settingsStage.width else a.resources.displayMetrics.widthPixels).toFloat())
                outgoing.animate().translationX(-direction * w).alpha(.92f).setDuration(280).setInterpolator(ease)
                    .withEndAction { a.settingsStage.removeView(outgoing) }.start()
                scroll.translationX = direction * w
                scroll.alpha = 1f
                scroll.animate().translationX(0f).alpha(1f).setDuration(280).setInterpolator(ease).start()
            } else {
                outgoing.animate().alpha(0f).translationY(-a.dp(8).toFloat()).setDuration(180).setInterpolator(ease)
                    .withEndAction { a.settingsStage.removeView(outgoing) }.start()
                scroll.alpha = 0f
                scroll.translationY = a.dp(14).toFloat()
                scroll.animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(ease).start()
            }
        } else if (outgoing != null && outgoing !== scroll) {
            outgoing.animate().cancel()
            a.settingsStage.removeView(outgoing)
        }
        if (!reuse) a.setContentView(a.settingsRoot)
        if (a.savedAppearanceScrollY > 0) {
            val targetY = a.savedAppearanceScrollY
            scroll.post { scroll.scrollTo(0, targetY) }
        }
    }
}
