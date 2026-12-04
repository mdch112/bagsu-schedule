package ru.bagsurb.schedule;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.PowerManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.view.View;
import java.time.LocalDate;

/** Java field bridge while the activity implementation is Kotlin. */
public class MainActivityState extends androidx.activity.ComponentActivity {
    boolean composeAdvancedSettings = false;
    LocalDate day = ScheduleDates.studyDay(Data.today());
    LinearLayout root;
    boolean week = false, busy = false;

    float x, y;
    boolean pullTop = false, changesPage = false;
    FrameLayout windowHost;
    View backdropView;
    FrameLayout pageHost;
    int pendingPageAnim = 0;
    LinearLayout scheduleShell;
    LinearLayout scheduleTopBox;
    FrameLayout scheduleStage;
    View schedulePage;
    int pendingScheduleDir = 0;
    boolean draggingSchedule = false;
    float dragBaseX = 0f;
    ScheduleScrollView dragPrevPage, dragNextPage;
    ScheduleScrollView scheduleScroll;
    ScheduleScrollView appearanceScroll;
    View appearanceRoot;
    LinearLayout settingsRoot;
    LinearLayout settingsTopBox;
    LinearLayout settingsTabsSlot;
    FrameLayout settingsStage;
    View settingsPage;
    int pendingSettingsTabDir = 0;
    int animateGradientGear = 0;
    View appearanceBlurHeader;
    View appearanceBottomFade;
    int savedAppearanceScrollY = 0;
    int activeSettingsTab = 0;
    int insetTop = 0, insetBottom = 0, insetLeft = 0, insetRight = 0;
    int ink = 0xffffffff, muted = 0xffaeb4c3;
    int bg = 0xff15171e, bg2 = 0xff15171e, card = 0xff252833, accent = 0xffb9c5ff, secondaryAccent = 0xffb9c5ff;
    int[] bgGradientColors = new int[]{0xff15171e, 0xff15171e};
    View glassSource;
    boolean animateModeChange = false;
    boolean editing = false;
    LinearLayout preview;

    int[][] PALETTE_LIGHT = {
            {0xff3659a7, 0xff816000},
            {0xff6750a4, 0xffa43f60},
            {0xff006b5f, 0xff984c16},
            {0xff9a4059, 0xff425da7},
            {0xff805500, 0xff006b61},
            {0xff00658a, 0xff944b50},
            {0xff5321b5, 0xff426d0c},
            {0xff1b6b3a, 0xff7b3e86},
            {0xff37474f, 0xff007799}
    };
    int[][] PALETTE_DARK = {
            {0xffb5c5ff, 0xffffd477},
            {0xffd0bcff, 0xffffb1c8},
            {0xff70d9c4, 0xffffb77b},
            {0xffffb1c2, 0xffb4c5ff},
            {0xffffd18a, 0xff70d8c6},
            {0xff91d0f4, 0xffffb2ad},
            {0xffc9b4ff, 0xffb4f455},
            {0xff7ee39f, 0xffe4b7f0},
            {0xffb0bec5, 0xff7ad7f0}
    };
    String[] paletteNames = {
            "Индиго и золото", "Сирень и роза", "Мята и терракота", "Роза и синий",
            "Янтарь и бирюза", "Небо и коралл", "БАГСУ", "Изумруд и слива", "Графит и циан"
    };
    String[] paletteShortNames = {
            "Индиго", "Сирень", "Мята", "Роза", "Янтарь", "Небо", "БАГСУ", "Изумруд", "Графит"
    };

    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;
    public static final int BG_TONAL = 0;
    public static final int BG_GRADIENT = 1;
    public static final int BG_SOFT = 2;
    public static final int BG_PURE = 3;
    public static final int PALETTE_DYNAMIC = 0;
    public static final int PALETTE_PRESET = 1;
    public static final int PALETTE_CUSTOM = 2;
    public static final int HL_BORDER_FILL = 0;
    public static final int HL_BORDER = 1;
    public static final int HL_FILL = 2;
    public static final int BAGSU_INDEX = 6;


    void bindGlass(View view) {
        if (view instanceof com.example.liquidglass.LiquidGlassView) {
            ((com.example.liquidglass.LiquidGlassView) view).setBackdropSource(glassSource);
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) bindGlass(group.getChildAt(i));
        }
    }

    void add(LinearLayout layout, View view) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = (int) (12 * getResources().getDisplayMetrics().density + 0.5f);
        if (styleForGlass() == 1 && view.getBackground() instanceof GlassDrawable) {
            com.example.liquidglass.LiquidGlassView glass = new com.example.liquidglass.LiquidGlassView(this);
            SharedPreferences preferences = getPreferences(0);
            int quality = preferences.getInt("glassQuality", 1);
            PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
            if (preferences.getBoolean("glassAuto", true) && power != null && power.isPowerSaveMode()) quality = 0;
            glass.setCornerRadius((int) (preferences.getInt("radius", 22) * getResources().getDisplayMetrics().density + 0.5f));
            glass.setEnableSensorHighlight(false);
            glass.setEnableDynamicBackground(quality > 0);
            glass.setEnablePressEffect(quality > 0);
            glass.setRefractionHeight((int) (8 * getResources().getDisplayMetrics().density + 0.5f) * preferences.getInt("bend", 55) / 50f);
            glass.setBevelWidth((int) (14 * getResources().getDisplayMetrics().density + 0.5f));
            glass.setDispersionStrength(quality == 0 ? 0f : preferences.getInt("dispersion", 35) / 500f);
            glass.setGlassTint(card, preferences.getInt("opacity", 70) / 350f);
            view.setBackgroundColor(Color.TRANSPARENT);
            glass.addView(view, new android.widget.FrameLayout.LayoutParams(-1, -2));
            if (glassSource != null) glass.setBackdropSource(glassSource);
            layout.addView(glass, params);
        } else {
            layout.addView(view, params);
        }
    }

    int styleForGlass() {
        return 0;
    }
}
