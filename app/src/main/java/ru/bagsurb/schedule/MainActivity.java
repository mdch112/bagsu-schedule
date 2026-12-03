package ru.bagsurb.schedule;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import java.time.*;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    LocalDate day = Data.today();
    LinearLayout root;
    boolean week = false, busy = false;
    float x, y;
    boolean pullTop = false, changesPage = false;
    ScrollView scheduleScroll;
    ScrollView appearanceScroll;
    View appearanceRoot;
    View appearanceBlurHeader;
    View appearanceBottomFade;
    int savedAppearanceScrollY = 0;
    int ink = 0xffffffff, muted = 0xffaeb4c3;
    int bg = 0xff15171e, bg2 = 0xff15171e, card = 0xff252833, accent = 0xffb9c5ff, secondaryAccent = 0xffb9c5ff;
    int[] bgGradientColors = new int[]{0xff15171e, 0xff15171e};

    static final int THEME_SYSTEM = 0;
    static final int THEME_LIGHT = 1;
    static final int THEME_DARK = 2;

    static final int BG_TONAL = 0;
    static final int BG_GRADIENT = 1;
    static final int BG_SOFT = 2;
    static final int BG_PURE = 3;

    static final int PALETTE_DYNAMIC = 0;
    static final int PALETTE_PRESET = 1;
    static final int PALETTE_CUSTOM = 2;

    static final int HL_BORDER_FILL = 0;
    static final int HL_BORDER = 1;
    static final int HL_FILL = 2;

    static final int BAGSU_INDEX = 6;

    static final class PaletteOption {
        final String name;
        final String shortName;
        final int primary;
        final int secondary;
        final int surface;

        PaletteOption(String name, String shortName, int primary, int secondary, int surface) {
            this.name = name;
            this.shortName = shortName;
            this.primary = primary;
            this.secondary = secondary;
            this.surface = surface;
        }
    }

    @RequiresApi(31)
    static final class BlurHelper {
        private android.graphics.RenderNode node;

        void drawBlurredScrollTop(android.graphics.Canvas target, int w, int h, float radiusPx,
                                  android.graphics.drawable.Drawable bgDrawable, View scrollView, int fullH) {
            if (w <= 0 || h <= 0 || !target.isHardwareAccelerated()) return;
            if (node == null) node = new android.graphics.RenderNode("headerBlur");
            node.setPosition(0, 0, w, h);
            node.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                    radiusPx, radiusPx, android.graphics.Shader.TileMode.CLAMP));
            android.graphics.RecordingCanvas rc = node.beginRecording(w, h);
            if (bgDrawable != null) {
                bgDrawable.setBounds(0, 0, w, Math.max(fullH, h));
                bgDrawable.draw(rc);
            }
            if (scrollView != null) {
                scrollView.draw(rc);
            }
            node.endRecording();
            target.drawRenderNode(node);
        }
    }

    int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density + .5f);
    }

    int style() {
        return 0;
    }

    android.graphics.drawable.Drawable backdrop() {
        GradientDrawable.Orientation[] dirs = {
                GradientDrawable.Orientation.TL_BR,
                GradientDrawable.Orientation.TOP_BOTTOM,
                GradientDrawable.Orientation.LEFT_RIGHT,
                GradientDrawable.Orientation.TR_BL
        };
        int angle = Math.max(0, Math.min(3, getPreferences(0).getInt("gradientAngle", 0)));
        int[] cols = (bgGradientColors != null && bgGradientColors.length >= 2) ? bgGradientColors : new int[]{bg, bg2};
        return new GradientDrawable(dirs[angle], cols);
    }

    android.graphics.drawable.Drawable shape(int color, int r) {
        if (color != card || style() == 0) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(color);
            d.setCornerRadius(dp(r));
            if (color == card && getPreferences(0).getInt("themeContrast", 50) >= 65) {
                d.setStroke(dp(1), (accent & 0x00ffffff) | 0x33000000);
            }
            return d;
        }
        if (style() == 1 && Build.VERSION.SDK_INT >= 33) {
            return new GlassDrawable(this, dp(r), bg, bg2, accent, color, getPreferences(0));
        }
        if (style() == 1) {
            GradientDrawable d = new GradientDrawable();
            d.setColor((color & 0xffffff) | 0x55000000);
            d.setCornerRadius(dp(r));
            d.setStroke(dp(1), contrast(bg) == -1 ? 0x55ffffff : 0x33000000);
            return d;
        }
        final int mode = style();
        final SharedPreferences p = getPreferences(0);
        return new android.graphics.drawable.Drawable() {
            final android.graphics.Paint paint = new android.graphics.Paint(3);
            final android.graphics.RectF b = new android.graphics.RectF();

            @Override
            public void draw(@NonNull android.graphics.Canvas c) {
                b.set(getBounds());
                b.inset(dp(1), dp(1));
                float rad = dp(r);
                int matte = p.getInt("matte", 25), shine = p.getInt("shine", 65), opacity = p.getInt("opacity", 70), edge = p.getInt("stroke", 65);
                boolean light = contrast(bg) != -1;
                int tint = color & 0xffffff;
                int alpha = Math.max(0, Math.min(255, (int) ((mode == 1 ? 25 + matte * .65 : 65 + matte * 1.6) * opacity / 100)));
                paint.setColor((alpha << 24) | tint);
                c.drawRoundRect(b, rad, rad, paint);
                float w = b.width(), h = b.height();
                if (w <= 0 || h <= 0) return;
                int highlight = (Math.min(255, shine * 2) << 24) | 0xffffff;
                int shade = (Math.min(100, edge) << 24) | (light ? 0x555577 : 0x000000);
                paint.setShader(new android.graphics.LinearGradient(b.left, b.top, b.right, b.bottom, new int[]{highlight, 0x00ffffff, 0x00ffffff, shade}, new float[]{0, .22f, .72f, 1}, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(b, rad, rad, paint);
                paint.setShader(null);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(mode == 1 ? 2 : 1));
                paint.setShader(new android.graphics.LinearGradient(b.left, b.top, b.right, b.bottom, new int[]{(Math.min(255, edge * 2) << 24) | (light ? 0x777799 : 0xffffff), (edge / 3 << 24) | 0x777799, (edge << 24) | (light ? 0x777799 : 0xffffff)}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(b, rad, rad, paint);
                paint.setShader(null);
                if (mode == 1) {
                    b.inset(dp(3), dp(3));
                    if (b.width() > 0 && b.height() > 0) {
                        paint.setStrokeWidth(dp(1));
                        paint.setColor(light ? 0xccffffff : 0x55ffffff);
                        c.drawRoundRect(b, Math.max(0, rad - dp(3)), Math.max(0, rad - dp(3)), paint);
                    }
                }
                paint.setStyle(android.graphics.Paint.Style.FILL);
            }

            @Override
            public void setAlpha(int a) {}

            @Override
            public void setColorFilter(android.graphics.ColorFilter f) {}

            @Override
            public int getOpacity() {
                return android.graphics.PixelFormat.TRANSLUCENT;
            }
        };
    }

    TextView txt(String s, int size, int color) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size * getPreferences(0).getInt("font", 100) / 100f);
        v.setTextColor(color == -1 ? ink : (color == 0xffaeb4c3 || color == 0xffc7c9d4 ? muted : color));
        if (size >= 18) {
            v.setTypeface(android.graphics.Typeface.create(getPreferences(0).getBoolean("fontClear", false) ? "sans-serif-medium" : "sans-serif", android.graphics.Typeface.NORMAL));
        }
        return v;
    }

    View glassSource;
    boolean animateModeChange = false;

    void applyPressFeedback(View view) {
        if (view.isClickable() && view.getForeground() == null) {
            Object tag = view.getTag();
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(0xffffffff);
            if ("circle".equals(tag)) {
                mask.setShape(GradientDrawable.OVAL);
            } else if (tag instanceof Integer) {
                mask.setCornerRadius((Integer) tag);
            } else if (view.getBackground() instanceof GradientDrawable) {
                mask.setCornerRadius(((GradientDrawable) view.getBackground()).getCornerRadius());
            } else {
                mask.setCornerRadius(dp(16));
            }
            int rippleColor = (!"circle".equals(tag) && view.isSelected())
                    ? (contrast(accent) == -1 ? 0x22ffffff : 0x14000000)
                    : ((accent & 0x00ffffff) | (contrast(bg) == -1 ? 0x24000000 : 0x16000000));
            view.setForeground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(rippleColor), null, mask));
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyPressFeedback(group.getChildAt(i));
            }
        }
    }

    @Override
    public void setContentView(View content) {
        applyPressFeedback(content);
        if (style() != 1) {
            glassSource = null;
            super.setContentView(content);
        } else {
            FrameLayout frame = new FrameLayout(this);
            glassSource = new View(this);
            glassSource.setBackground(backdrop());
            frame.addView(glassSource, new FrameLayout.LayoutParams(-1, -1));
            content.setBackgroundColor(Color.TRANSPARENT);
            frame.addView(content, new FrameLayout.LayoutParams(-1, -1));
            super.setContentView(frame);
            bindGlass(frame);
        }
        if (animateModeChange) {
            animateModeChange = false;
            content.setAlpha(0f);
            content.setTranslationY(dp(8));
            content.animate().alpha(1f).translationY(0f).setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
    }

    void bindGlass(View v) {
        if (v instanceof com.example.liquidglass.LiquidGlassView) {
            ((com.example.liquidglass.LiquidGlassView) v).setBackdropSource(glassSource);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) bindGlass(g.getChildAt(i));
        }
    }

    void add(LinearLayout l, View v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(12);
        if (style() == 1 && v.getBackground() instanceof GlassDrawable) {
            com.example.liquidglass.LiquidGlassView glass = new com.example.liquidglass.LiquidGlassView(this);
            SharedPreferences prefs = getPreferences(0);
            int q = prefs.getInt("glassQuality", 1);
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (prefs.getBoolean("glassAuto", true) && pm != null && pm.isPowerSaveMode()) q = 0;
            glass.setCornerRadius(dp(prefs.getInt("radius", 22)));
            glass.setEnableSensorHighlight(false);
            glass.setEnableDynamicBackground(q > 0);
            glass.setEnablePressEffect(q > 0);
            glass.setRefractionHeight(dp(8) * prefs.getInt("bend", 55) / 50f);
            glass.setBevelWidth(dp(14));
            glass.setDispersionStrength(q == 0 ? 0f : prefs.getInt("dispersion", 35) / 500f);
            glass.setGlassTint(card, prefs.getInt("opacity", 70) / 350f);
            v.setBackgroundColor(Color.TRANSPARENT);
            glass.addView(v, new FrameLayout.LayoutParams(-1, -2));
            if (glassSource != null) glass.setBackdropSource(glassSource);
            l.addView(glass, p);
        } else {
            l.addView(v, p);
        }
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getPreferences(0).edit().putInt("style", 0).putBoolean("glass", false).remove("font").remove("spacing").remove("radius").apply();
        changesPage = getIntent().getBooleanExtra("changes", false);
        loadTheme();
        Worker.setup(this);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
        } else {
            Worker.flushPendingNotifications(this);
        }
        show();
        sync();
        AppUpdate.check(this, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        int oldBg = bg, oldBg2 = bg2, oldCard = card, oldAccent = accent, oldSecondary = secondaryAccent;
        int[] oldGrad = bgGradientColors == null ? null : bgGradientColors.clone();
        loadTheme();
        if (bg != oldBg || bg2 != oldBg2 || card != oldCard || accent != oldAccent || secondaryAccent != oldSecondary
                || !Arrays.equals(oldGrad, bgGradientColors)) {
            Widget.refresh(this);
            if (editing) appearance();
            else show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Worker.flushPendingNotifications(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("changes", false)) {
            changesPage = true;
            editing = false;
            show();
        }
    }

    void sync() {
        if (busy) return;
        busy = true;
        show();
        new Thread(() -> {
            try {
                Sync.run(this);
                Widget.refresh(this);
            } catch (Exception e) {
                Data.prefs(this).edit().putString("status", "Ошибка обновления: " + e.getMessage()).apply();
            }
            runOnUiThread(() -> {
                busy = false;
                show();
            });
        }).start();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        if (editing || changesPage) return super.dispatchTouchEvent(e);
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            x = e.getX();
            y = e.getY();
            pullTop = scheduleScroll == null || !scheduleScroll.canScrollVertically(-1);
        }
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx = e.getX() - x, dy = e.getY() - y;
            if (Math.abs(dx) > dp(70) && Math.abs(dx) > Math.abs(dy) * 1.5) {
                day = week ? day.plusWeeks(dx < 0 ? 1 : -1) : day.plusDays(dx < 0 ? 1 : -1);
                show();
                return true;
            }
            if (dy > dp(75) && Math.abs(dy) > Math.abs(dx) * 2 && pullTop) {
                sync();
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    View headerIcon(boolean gear, Runnable click) {
        View v = new View(this) {
            final android.graphics.Paint p = new android.graphics.Paint(3);
            final android.graphics.Path path = new android.graphics.Path();
            final android.graphics.Path arrows = new android.graphics.Path();

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                c.save();
                c.translate(getWidth() / 2f, getHeight() / 2f);
                c.scale(dp(24) / 24f, dp(24) / 24f);
                p.setColor(accent);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(1.8f);
                p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                if (gear) {
                    path.reset();
                    for (int i = 0; i < 8; i++) {
                        for (int j = 0; j < 4; j++) {
                            double a = (i * 45 + j * 11.25 - 90) * Math.PI / 180;
                            float r = (j == 1 || j == 2) ? 10 : 7.8f;
                            float px = (float) Math.cos(a) * r, py = (float) Math.sin(a) * r;
                            if (i == 0 && j == 0) path.moveTo(px, py);
                            else path.lineTo(px, py);
                        }
                    }
                    path.close();
                    c.drawPath(path, p);
                    c.drawCircle(0, 0, 3.2f, p);
                } else {
                    arrows.reset();
                    arrows.moveTo(-8, -3);
                    arrows.cubicTo(-6, -9, 2, -11, 8, -4);
                    arrows.moveTo(8, -10);
                    arrows.lineTo(8, -4);
                    arrows.lineTo(2, -4);
                    arrows.moveTo(8, 3);
                    arrows.cubicTo(6, 9, -2, 11, -8, 4);
                    arrows.moveTo(-8, 10);
                    arrows.lineTo(-8, 4);
                    arrows.lineTo(-2, 4);
                    c.drawPath(arrows, p);
                }
                if (gear && AppUpdate.available(MainActivity.this)) {
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    c.drawCircle(10, -10, 2.4f, p);
                }
                c.restore();
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        v.setTag("circle");
        v.setContentDescription(gear ? "Настройки" : "Обновить расписание");
        v.setOnClickListener(view -> click.run());
        return v;
    }

    View chevronButton(boolean right, String desc, Runnable click) {
        View v = new View(this) {
            final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Path path = new android.graphics.Path();

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f, dx = dp(3) * (right ? 1 : -1), dy = dp(5);
                p.setColor(accent);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(2));
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                path.reset();
                path.moveTo(cx - dx, cy - dy);
                path.lineTo(cx + dx, cy);
                path.lineTo(cx - dx, cy + dy);
                c.drawPath(path, p);
            }
        };
        v.setTag("circle");
        v.setContentDescription(desc);
        v.setOnClickListener(view -> click.run());
        return v;
    }

    void show() {
        if (editing) {
            refreshPreview();
            return;
        }
        if (changesPage) {
            showChanges();
            return;
        }
        loadTheme();
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(20));
        LinearLayout refreshRow = new LinearLayout(this);
        refreshRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        if (busy) {
            LinearLayout state = new LinearLayout(this);
            state.setGravity(Gravity.CENTER_VERTICAL);
            state.setPadding(dp(12), dp(8), dp(12), dp(8));
            ProgressBar spinner = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
            spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(accent));
            state.addView(spinner, new LinearLayout.LayoutParams(dp(20), dp(20)));
            TextView caption = txt("  Обновление", 14, muted);
            state.addView(caption);
            refreshRow.addView(state);
        }
        if (busy) add(root, refreshRow);
        TextView group = txt("ОГБ-21-3", 22, accent);
        group.setGravity(Gravity.CENTER);
        group.setTypeface(null, android.graphics.Typeface.BOLD);
        add(root, group);
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = txt("Расписание", 30, -1);
        head.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        head.addView(navIcon("history", "Изменения", () -> {
            changesPage = true;
            showChanges();
        }, Data.prefs(this).getInt("unread", 0)));
        head.addView(headerIcon(false, this::sync));
        head.addView(headerIcon(true, () -> {
            savedAppearanceScrollY = 0;
            appearance();
        }));
        add(root, head);
        add(root, modeSwitch());
        LocalDate start = day.minusDays(day.getDayOfWeek().getValue() - 1);
        if (week) {
            LinearLayout range = new LinearLayout(this);
            range.setGravity(Gravity.CENTER_VERTICAL);
            View prev = chevronButton(false, "Предыдущая неделя", () -> {
                day = day.minusWeeks(1);
                show();
            }), next = chevronButton(true, "Следующая неделя", () -> {
                day = day.plusWeeks(1);
                show();
            });
            range.addView(prev, new LinearLayout.LayoutParams(dp(40), dp(40)));
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"));
            TextView dates = txt(start.format(fmt) + " — " + start.plusDays(6).format(fmt), 14, ink);
            dates.setGravity(Gravity.CENTER);
            range.addView(dates, new LinearLayout.LayoutParams(0, -2, 1));
            range.addView(next, new LinearLayout.LayoutParams(dp(40), dp(40)));
            add(root, range);
            LinearLayout nav = new LinearLayout(this);
            for (int i = 0; i < 7; i++) {
                LocalDate d = start.plusDays(i);
                TextView t = txt(new String[]{"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"}[i] + "\n" + d.getDayOfMonth(), 15, d.equals(day) ? contrast(accent) : ink);
                t.setTextColor(d.equals(day) ? contrast(accent) : ink);
                t.setSelected(d.equals(day));
                t.setGravity(Gravity.CENTER);
                t.setPadding(0, dp(9), 0, dp(9));
                t.setBackground(shape(d.equals(day) ? accent : card, 14));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
                p.setMargins(2, 0, 2, 0);
                nav.addView(t, p);
                t.setOnClickListener(v -> {
                    day = d;
                    show();
                });
            }
            add(root, nav);
            for (int i = 0; i < 7; i++) render(start.plusDays(i));
        } else {
            render(day);
        }
        add(root, txt(busy ? "Обновление…" : Data.prefs(this).getString("status", "Нет загруженного расписания"), 12, 0xffaeb4c3));
        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setVerticalFadingEdgeEnabled(true);
        sc.setFadingEdgeLength(dp(22));
        sc.setBackground(backdrop());
        scheduleScroll = sc;
        sc.addView(root);
        setContentView(sc);
    }

    View modeSwitch() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        GradientDrawable track = new GradientDrawable();
        track.setColor(tone(card, accent, contrast(card) == -1 ? .12f : .08f));
        track.setCornerRadius(dp(28));
        bar.setBackground(track);
        for (int i = 0; i < 2; i++) {
            final boolean weekly = i == 1;
            boolean selected = week == weekly;
            TextView tab = txt(weekly ? "Неделя" : "Сегодня", 15, selected ? contrast(accent) : ink);
            tab.setTextColor(selected ? contrast(accent) : ink);
            tab.setGravity(Gravity.CENTER);
            tab.setMinHeight(dp(48));
            tab.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            if (selected) {
                GradientDrawable selectedBackground = new GradientDrawable();
                selectedBackground.setColor(accent);
                selectedBackground.setCornerRadius(dp(24));
                tab.setBackground(selectedBackground);
            }
            tab.setTag(dp(24));
            tab.setSelected(selected);
            tab.setContentDescription((weekly ? "Неделя" : "Сегодня") + (selected ? ", выбрано" : ""));
            bar.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
            tab.setOnClickListener(v -> {
                if (week == weekly) return;
                week = weekly;
                if (!weekly) day = Data.today();
                animateModeChange = true;
                show();
            });
        }
        return bar;
    }

    void showChanges() {
        loadTheme();
        SharedPreferences p = Data.prefs(this);
        p.edit().putInt("unread", 0).apply();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(74), dp(20), dp(28));
        page.setClipToPadding(false);
        add(page, txt("Изменения", 30, -1));
        add(page, txt(busy ? "Проверяем расписание…" : p.getString("status", "Проверок пока нет"), 14, muted));
        if (!busy && p.getLong("lastCheck", 0) > 0 && !p.getString("status", "").startsWith("Ошибка")) {
            add(page, txt(p.getInt("lastChanges", 0) == 0 ? "При последней проверке изменений не найдено" : "Последняя проверка: изменений " + p.getInt("lastChanges", 0), 15, accent));
        }
        add(page, action("Проверить сейчас", this::sync));
        try {
            JSONArray a = new JSONArray(p.getString("history", "[]"));
            if (a.length() == 0) add(page, txt("История пока пуста. Здесь появятся изменения после следующих успешных проверок.", 16, muted));
            for (int i = a.length() - 1; i >= 0; i--) {
                JSONObject o = a.getJSONObject(i);
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(14), dp(14), dp(14), dp(14));
                tile.setBackground(shape(card, 20));
                String old = o.optString("before"), now = o.optString("after");
                add(tile, txt(Data.date(LocalDate.parse(o.getString("date"))) + " · " + o.optInt("pair") + " пара", 17, accent));
                add(tile, txt(old.isEmpty() ? "Добавлено" : now.isEmpty() ? "Отменено" : "Изменено", 16, -1));
                if (!old.isEmpty()) add(tile, txt("Было: " + old, 14, muted));
                if (!now.isEmpty()) add(tile, txt("Стало: " + now, 15, -1));
                add(tile, txt(o.optString("time"), 12, muted));
                add(page, tile);
            }
        } catch (Exception ignored) {
        }
        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setClipToPadding(false);
        sc.addView(page);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(14), dp(20), dp(10));
        header.addView(backPill("Расписание", () -> {
            changesPage = false;
            show();
        }));

        FrameLayout screen = buildFrostedScrollScreen(sc, header, false);
        setContentView(screen);
    }

    View navIcon(String kind, String label, Runnable click, int count) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setTag("circle");
        item.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        item.setContentDescription(label + (count > 0 ? " " + count : ""));
        View glyph = new View(this) {
            final android.graphics.Paint p = new android.graphics.Paint(3);
            final android.graphics.Path path = new android.graphics.Path();

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                super.onDraw(c);
                c.save();
                c.translate((getWidth() - dp(24)) / 2f, (getHeight() - dp(24)) / 2f);
                c.scale(dp(24) / 24f, dp(24) / 24f);
                p.setColor(accent);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(1.8f);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                if (kind.equals("today") || kind.equals("week")) {
                    c.drawRoundRect(3, 5, 21, 21, 3, 3, p);
                    c.drawLine(3, 10, 21, 10, p);
                    c.drawLine(7, 3, 7, 7, p);
                    c.drawLine(17, 3, 17, 7, p);
                    if (kind.equals("week")) {
                        for (int j = 7; j <= 17; j += 5) c.drawLine(j, 14, j, 17, p);
                    } else {
                        p.setStyle(android.graphics.Paint.Style.FILL);
                        c.drawCircle(12, 15, 2, p);
                    }
                } else if (kind.equals("pdf")) {
                    c.drawRoundRect(5, 2, 19, 22, 2, 2, p);
                    c.drawLine(8, 9, 16, 9, p);
                    c.drawLine(8, 13, 16, 13, p);
                    c.drawLine(8, 17, 14, 17, p);
                } else {
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    path.reset();
                    if (kind.equals("history")) {
                        path.moveTo(13, 3);
                        path.cubicTo(8.03f, 3, 4, 7.03f, 4, 12);
                        path.lineTo(1, 12);
                        path.lineTo(4.89f, 15.89f);
                        path.lineTo(5, 16);
                        path.lineTo(9, 12);
                        path.lineTo(6, 12);
                        path.cubicTo(6, 8.13f, 9.13f, 5, 13, 5);
                        path.cubicTo(16.87f, 5, 20, 8.13f, 20, 12);
                        path.cubicTo(20, 15.87f, 16.87f, 19, 13, 19);
                        path.cubicTo(11.07f, 19, 9.32f, 18.21f, 8.06f, 16.94f);
                        path.lineTo(6.64f, 18.36f);
                        path.cubicTo(8.27f, 20, 10.51f, 21, 13, 21);
                        path.cubicTo(17.97f, 21, 22, 16.97f, 22, 12);
                        path.cubicTo(22, 7.03f, 17.97f, 3, 13, 3);
                        path.close();
                        path.moveTo(12, 7);
                        path.lineTo(12, 13);
                        path.lineTo(17, 16);
                        path.lineTo(18, 14.5f);
                        path.lineTo(14, 12);
                        path.lineTo(14, 7);
                        path.close();
                    } else {
                        path.moveTo(17.65f, 6.35f);
                        path.cubicTo(16.2f, 4.9f, 14.21f, 4, 12, 4);
                        path.cubicTo(7.58f, 4, 4, 7.58f, 4, 12);
                        path.cubicTo(4, 16.42f, 7.58f, 20, 12, 20);
                        path.cubicTo(15.73f, 20, 18.84f, 17.45f, 19.73f, 14);
                        path.lineTo(17.65f, 14);
                        path.cubicTo(16.83f, 16.33f, 14.61f, 18, 12, 18);
                        path.cubicTo(8.69f, 18, 6, 15.31f, 6, 12);
                        path.cubicTo(6, 8.69f, 8.69f, 6, 12, 6);
                        path.cubicTo(13.66f, 6, 15.14f, 6.69f, 16.22f, 7.78f);
                        path.lineTo(13, 11);
                        path.lineTo(20, 11);
                        path.lineTo(20, 4);
                        path.close();
                    }
                    c.drawPath(path, p);
                }
                if (count > 0) {
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    p.setColor(accent);
                    c.drawCircle(21, 3, 6, p);
                    p.setColor(contrast(accent));
                    p.setTextSize(8);
                    p.setTextAlign(android.graphics.Paint.Align.CENTER);
                    c.drawText(count > 9 ? "9+" : String.valueOf(count), 21, 6, p);
                }
                c.restore();
            }
        };
        item.addView(glyph, new LinearLayout.LayoutParams(dp(40), dp(32)));
        if (!kind.equals("history")) {
            TextView caption = txt(label, 11, muted);
            caption.setGravity(Gravity.CENTER);
            caption.setSingleLine(true);
            item.addView(caption, new LinearLayout.LayoutParams(-1, -2));
        }
        item.setOnClickListener(v -> click.run());
        return item;
    }

    int luminance(int c) {
        return (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000;
    }

    int contrast(int c) {
        return luminance(c) > 145 ? 0xff171717 : 0xffffffff;
    }

    int tone(int base, int tint, float amount) {
        return (Integer) new android.animation.ArgbEvaluator().evaluate(Math.max(0f, Math.min(1f, amount)), base, tint);
    }

    float colorSaturation(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        return hsv[1];
    }

    int shiftHue(int color, float deg) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + deg + 360f) % 360f;
        if (hsv[1] < 0.34f) hsv[1] = 0.50f;
        return Color.HSVToColor(hsv);
    }

    float hueDistance(int c1, int c2) {
        float[] h1 = new float[3], h2 = new float[3];
        Color.colorToHSV(c1, h1);
        Color.colorToHSV(c2, h2);
        if (h1[1] < 0.1f || h2[1] < 0.1f) return 180f;
        float diff = Math.abs(h1[0] - h2[0]);
        return Math.min(diff, 360f - diff);
    }

    int adaptAccent(int color, boolean dark) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (dark) {
            if (hsv[1] > 0.64f) hsv[1] = 0.54f;
            else if (hsv[1] > 0.08f && hsv[1] < 0.28f) hsv[1] = 0.36f;
            hsv[2] = Math.max(0.86f, hsv[2]);
            for (int i = 0; i < 12 && luminance(Color.HSVToColor(hsv)) < 168; i++) {
                hsv[2] = Math.min(1f, hsv[2] + 0.04f);
                hsv[1] = Math.max(0.15f, hsv[1] - 0.05f);
            }
        } else {
            if (hsv[1] > 0.08f) hsv[1] = Math.max(0.45f, Math.min(0.86f, hsv[1]));
            hsv[2] = Math.min(0.68f, Math.max(0.36f, hsv[2]));
            for (int i = 0; i < 12 && luminance(Color.HSVToColor(hsv)) > 112; i++) {
                hsv[2] = Math.max(0.24f, hsv[2] - 0.05f);
            }
        }
        return Color.HSVToColor(hsv);
    }

    int adaptBackground(int color, boolean dark) {
        boolean isDark = luminance(color) <= 145;
        if (isDark == dark) return color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (dark) {
            hsv[1] = Math.min(0.55f, hsv[1]);
            hsv[2] = 0.12f;
        } else {
            hsv[1] = Math.min(0.24f, hsv[1]);
            hsv[2] = 0.96f;
        }
        return Color.HSVToColor(hsv);
    }

    int adaptSurface(int color, boolean dark) {
        boolean isDark = luminance(color) <= 145;
        if (isDark == dark) return color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (dark) {
            hsv[1] = Math.min(0.45f, hsv[1]);
            hsv[2] = 0.20f;
        } else {
            hsv[1] = Math.min(0.16f, hsv[1]);
            hsv[2] = 0.99f;
        }
        return Color.HSVToColor(hsv);
    }

    int systemColor(String name, int fallback) {
        if (Build.VERSION.SDK_INT >= 31) {
            int id = switch (name) {
                case "system_neutral1_900" -> android.R.color.system_neutral1_900;
                case "system_neutral1_800" -> android.R.color.system_neutral1_800;
                case "system_neutral1_50" -> android.R.color.system_neutral1_50;
                case "system_neutral1_10" -> android.R.color.system_neutral1_10;
                case "system_neutral2_800" -> android.R.color.system_neutral2_800;
                case "system_neutral2_700" -> android.R.color.system_neutral2_700;
                case "system_neutral2_200" -> android.R.color.system_neutral2_200;
                case "system_neutral2_50" -> android.R.color.system_neutral2_50;
                case "system_accent1_100" -> android.R.color.system_accent1_100;
                case "system_accent1_200" -> android.R.color.system_accent1_200;
                case "system_accent1_600" -> android.R.color.system_accent1_600;
                case "system_accent1_700" -> android.R.color.system_accent1_700;
                case "system_accent2_100" -> android.R.color.system_accent2_100;
                case "system_accent2_200" -> android.R.color.system_accent2_200;
                case "system_accent2_600" -> android.R.color.system_accent2_600;
                case "system_accent2_700" -> android.R.color.system_accent2_700;
                case "system_accent3_100" -> android.R.color.system_accent3_100;
                case "system_accent3_200" -> android.R.color.system_accent3_200;
                case "system_accent3_600" -> android.R.color.system_accent3_600;
                case "system_accent3_700" -> android.R.color.system_accent3_700;
                default -> 0;
            };
            if (id != 0) {
                try {
                    return getResources().getColor(id, getTheme());
                } catch (Exception ignored) {
                }
            }
        }
        return fallback;
    }

    int[] readWallpaperSeeds() {
        if (Build.VERSION.SDK_INT >= 27) {
            try {
                WallpaperManager wm = WallpaperManager.getInstance(this);
                if (wm != null) {
                    WallpaperColors wc = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
                    if (wc != null) {
                        int p = wc.getPrimaryColor().toArgb();
                        int s = wc.getSecondaryColor() != null ? wc.getSecondaryColor().toArgb() : 0;
                        int t = wc.getTertiaryColor() != null ? wc.getTertiaryColor().toArgb() : 0;
                        return new int[]{p, s, t};
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    int ensureDistinctSecondary(int primary, int candidate, boolean dark) {
        int sec = adaptAccent(candidate, dark);
        if (colorSaturation(sec) < 0.14f || hueDistance(primary, sec) < 34f) {
            sec = adaptAccent(shiftHue(primary, 48f), dark);
        }
        return sec;
    }

    PaletteOption[] dynamicPalettes(boolean dark) {
        int[] wp = readWallpaperSeeds();
        List<Integer> wpColors = new ArrayList<>();
        if (wp != null) {
            for (int c : wp) {
                if (c != 0 && colorSaturation(c) >= 0.14f) wpColors.add(c);
            }
        }

        if (Build.VERSION.SDK_INT >= 31) {
            int a1 = systemColor(dark ? "system_accent1_200" : "system_accent1_600", 0);
            int a2 = systemColor(dark ? "system_accent2_200" : "system_accent2_600", 0);
            int a3 = systemColor(dark ? "system_accent3_200" : "system_accent3_600", 0);

            boolean monetMuted = (a1 == 0 || colorSaturation(a1) < 0.14f)
                    && (a2 == 0 || colorSaturation(a2) < 0.14f)
                    && (a3 == 0 || colorSaturation(a3) < 0.14f);

            if (!monetMuted) {
                int p1 = colorSaturation(a1) >= 0.14f ? a1 : (!wpColors.isEmpty() ? adaptAccent(wpColors.get(0), dark) : (dark ? 0xffb5c5ff : 0xff3659a7));
                int p2 = colorSaturation(a2) >= 0.16f ? a2 : adaptAccent(shiftHue(p1, 35f), dark);
                int p3 = colorSaturation(a3) >= 0.14f ? a3 : adaptAccent(shiftHue(p1, -48f), dark);
                int p4 = !wpColors.isEmpty() ? adaptAccent(wpColors.get(0), dark) : adaptAccent(shiftHue(p1, 130f), dark);
                int s1 = ensureDistinctSecondary(p1, p3, dark);
                int s2 = ensureDistinctSecondary(p2, p1, dark);
                int s3 = ensureDistinctSecondary(p3, p1, dark);
                int s4 = ensureDistinctSecondary(p4, wpColors.size() > 1 ? wpColors.get(1) : shiftHue(p4, 52f), dark);
                int n1Surface = dark
                        ? tone(systemColor("system_neutral1_800", 0xff22242c), p1, 0.24f)
                        : tone(systemColor("system_neutral1_50", 0xffffffff), p1, 0.14f);
                return new PaletteOption[]{
                        new PaletteOption("Обои · Основной", "Основной", p1, s1, n1Surface),
                        new PaletteOption("Обои · Мягкий", "Мягкий", p2, s2, 0),
                        new PaletteOption("Обои · Контраст", "Контраст", p3, s3, 0),
                        new PaletteOption("Обои · Насыщенный", "Обои", p4, s4, 0)
                };
            }
        }

        if (!wpColors.isEmpty()) {
            int base0 = wpColors.get(0);
            int base1 = wpColors.size() > 1 ? wpColors.get(1) : shiftHue(base0, 45f);
            int base2 = wpColors.size() > 2 ? wpColors.get(2) : shiftHue(base0, -52f);
            int p1 = adaptAccent(base0, dark);
            int p2 = adaptAccent(base1, dark);
            if (hueDistance(p1, p2) < 26f) p2 = adaptAccent(shiftHue(p1, 44f), dark);
            int p3 = adaptAccent(base2, dark);
            if (hueDistance(p1, p3) < 26f || hueDistance(p2, p3) < 20f) p3 = adaptAccent(shiftHue(p1, -55f), dark);
            int p4 = adaptAccent(shiftHue(base0, 150f), dark);
            return new PaletteOption[]{
                    new PaletteOption("Обои · Основной", "Основной", p1, ensureDistinctSecondary(p1, p2, dark), 0),
                    new PaletteOption("Обои · Второй тон", "Второй", p2, ensureDistinctSecondary(p2, p1, dark), 0),
                    new PaletteOption("Обои · Тёплый/Холод", "Третич.", p3, ensureDistinctSecondary(p3, p1, dark), 0),
                    new PaletteOption("Обои · Контраст", "Контраст", p4, ensureDistinctSecondary(p4, p1, dark), 0)
            };
        }

        return new PaletteOption[]{
                new PaletteOption("Система · Основной", "Основной", dark ? 0xffb5c5ff : 0xff3659a7, dark ? 0xffffd477 : 0xff816000, 0),
                new PaletteOption("Система · Мягкий", "Мягкий", dark ? 0xffb8c8e8 : 0xff4c5d7e, dark ? 0xff70d9c4 : 0xff006b5f, 0),
                new PaletteOption("Система · Контраст", "Контраст", dark ? 0xffd0bcff : 0xff6750a4, dark ? 0xffffb1c8 : 0xffa43f60, 0),
                new PaletteOption("Система · Свежий", "Свежий", dark ? 0xff70d9c4 : 0xff006b5f, dark ? 0xffffb77b : 0xff984c16, 0)
        };
    }

    int getThemeMode(SharedPreferences p) {
        int mode = p.getInt("themeMode", -1);
        if (mode == -1) {
            if (p.contains("themeDark")) return p.getBoolean("themeDark", false) ? THEME_DARK : THEME_LIGHT;
            return THEME_SYSTEM;
        }
        return Math.max(THEME_SYSTEM, Math.min(THEME_DARK, mode));
    }

    boolean isDarkTheme(SharedPreferences p) {
        int mode = getThemeMode(p);
        if (mode == THEME_LIGHT) return false;
        if (mode == THEME_DARK) return true;
        return (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    int getBgStyle(SharedPreferences p) {
        return Math.max(BG_TONAL, Math.min(BG_PURE, p.getInt("bgStyle", BG_TONAL)));
    }

    int getPaletteMode(SharedPreferences p) {
        int mode = p.getInt("paletteMode", -1);
        if (mode == -1) return p.contains("paletteChoice") ? PALETTE_PRESET : PALETTE_DYNAMIC;
        return Math.max(PALETTE_DYNAMIC, Math.min(PALETTE_CUSTOM, mode));
    }

    int[] loadGradientStops(SharedPreferences p) {
        String raw = p.getString("gradientStops", "");
        if (raw.isEmpty()) return null;
        try {
            JSONArray a = new JSONArray(raw);
            if (a.length() < 2) return null;
            int[] out = new int[a.length()];
            for (int i = 0; i < a.length(); i++) out[i] = a.getInt(i);
            return out;
        } catch (Exception ignored) {
            return null;
        }
    }

    void saveGradientStops(SharedPreferences p, int[] stops) {
        if (stops == null || stops.length < 2) {
            p.edit().remove("gradientStops").apply();
            return;
        }
        JSONArray a = new JSONArray();
        for (int c : stops) a.put(c);
        p.edit().putString("gradientStops", a.toString()).apply();
    }

    int[] computeSchemeColors(int primary, int secondary, int surfaceOverride, boolean isBagsu, boolean dark, int bgStyle) {
        int resolvedCard;
        int resolvedBg;
        int resolvedBg2;

        if (isBagsu) {
            if (bgStyle == BG_TONAL || bgStyle == BG_GRADIENT) {
                resolvedCard = dark ? 0xff291d45 : 0xfffaf7ff;
            } else {
                resolvedCard = dark ? 0xff271c40 : 0xffede5ff;
            }
        } else if (surfaceOverride != 0 && (bgStyle == BG_SOFT || bgStyle == BG_PURE)) {
            resolvedCard = surfaceOverride;
        } else if (bgStyle == BG_TONAL || bgStyle == BG_GRADIENT) {
            resolvedCard = dark ? tone(0xff161820, primary, 0.28f) : tone(0xffffffff, primary, 0.04f);
        } else if (bgStyle == BG_SOFT) {
            resolvedCard = dark ? tone(0xff1b1d24, primary, 0.18f) : tone(0xffffffff, primary, 0.15f);
        } else {
            resolvedCard = dark ? tone(0xff14151a, primary, 0.22f) : tone(0xffffffff, primary, 0.13f);
        }

        switch (bgStyle) {
            case BG_GRADIENT -> {
                resolvedBg = isBagsu
                        ? (dark ? 0xff19102e : 0xffe8ddff)
                        : (dark ? tone(0xff0a0b10, primary, 0.26f) : tone(0xffffffff, primary, 0.24f));
                resolvedBg2 = isBagsu
                        ? (dark ? 0xff142112 : 0xffe4f0d8)
                        : (dark ? tone(0xff0a0b10, secondary, 0.24f) : tone(0xffffffff, secondary, 0.22f));
            }
            case BG_SOFT -> {
                resolvedBg = isBagsu
                        ? (dark ? 0xff12101a : 0xfffaf8ff)
                        : (dark ? tone(0xff101116, primary, 0.08f) : tone(0xfffafafa, primary, 0.06f));
                resolvedBg2 = resolvedBg;
            }
            case BG_PURE -> {
                resolvedBg = dark ? 0xff000000 : 0xffffffff;
                resolvedBg2 = resolvedBg;
            }
            default -> {
                resolvedBg = isBagsu
                        ? (dark ? 0xff140e24 : 0xffebe2ff)
                        : (dark ? tone(0xff0b0c10, primary, 0.18f) : tone(0xffffffff, primary, 0.20f));
                resolvedBg2 = resolvedBg;
            }
        }

        int resolvedInk = tone(dark ? 0xfffafafa : 0xff151515, primary, 0.10f);
        int resolvedMuted = dark ? 0xffc7c9d4 : 0xff555555;
        return new int[]{resolvedBg, resolvedBg2, resolvedCard, primary, secondary, resolvedInk, resolvedMuted};
    }

    int circleInnerTint(boolean dark, int primary) {
        return tone(dark ? 0xff222532 : 0xffffffff, primary, dark ? 0.42f : 0.30f);
    }

    void persistResolvedColors(SharedPreferences p) {
        if (p.getInt("background", 0) != bg
                || p.getInt("background2", 0) != bg2
                || p.getInt("surface", 0) != card
                || p.getInt("accent", 0) != accent
                || p.getInt("secondaryAccent", 0) != secondaryAccent
                || p.getInt("ink", 0) != ink
                || p.getInt("muted", 0) != muted) {
            p.edit()
                    .putInt("background", bg)
                    .putInt("background2", bg2)
                    .putInt("surface", card)
                    .putInt("accent", accent)
                    .putInt("secondaryAccent", secondaryAccent)
                    .putInt("ink", ink)
                    .putInt("muted", muted)
                    .apply();
        }
    }

    int applyBrightnessToColor(int color, int brightness) {
        float b = (brightness - 50) / 50f;
        if (Math.abs(b) < 0.01f) return color;
        return b < 0 ? tone(color, 0xff000000, -b * 0.72f) : tone(color, 0xffffffff, b * 0.72f);
    }

    void loadTheme() {
        SharedPreferences p = getPreferences(0);
        boolean dark = isDarkTheme(p);
        int bgStyle = getBgStyle(p);
        int paletteMode = getPaletteMode(p);

        if (paletteMode == PALETTE_CUSTOM) {
            bg = p.getInt("background", dark ? 0xff15171e : 0xfff5f5f5);
            bg2 = p.getInt("background2", bg);
            card = p.getInt("surface", dark ? 0xff252833 : 0xffffffff);
            accent = p.getInt("accent", dark ? 0xffb9c5ff : 0xff5036aa);
            secondaryAccent = p.getInt("secondaryAccent", accent);
        } else if (paletteMode == PALETTE_DYNAMIC) {
            PaletteOption[] dyn = dynamicPalettes(dark);
            int idx = Math.max(0, Math.min(dyn.length - 1, p.getInt("dynamicIndex", 0)));
            PaletteOption opt = dyn[idx];
            int[] c = computeSchemeColors(opt.primary, opt.secondary, opt.surface, false, dark, bgStyle);
            bg = c[0];
            bg2 = c[1];
            card = c[2];
            accent = c[3];
            secondaryAccent = c[4];
        } else {
            int idx = Math.max(0, Math.min(paletteNames.length - 1, p.getInt("paletteChoice", 0)));
            int[] pair = (dark ? PALETTE_DARK : PALETTE_LIGHT)[idx];
            int[] c = computeSchemeColors(pair[0], pair[1], 0, idx == BAGSU_INDEX, dark, bgStyle);
            bg = c[0];
            bg2 = c[1];
            card = c[2];
            accent = c[3];
            secondaryAccent = c[4];
        }

        int[] customGrad = bgStyle == BG_GRADIENT ? loadGradientStops(p) : null;
        if (customGrad != null && customGrad.length >= 2) {
            bgGradientColors = customGrad;
        } else {
            bgGradientColors = new int[]{bg, bg2};
        }

        int brightness = Math.max(0, Math.min(100, p.getInt("bgBrightness", 50)));
        if (brightness != 50) {
            for (int i = 0; i < bgGradientColors.length; i++) {
                bgGradientColors[i] = applyBrightnessToColor(bgGradientColors[i], brightness);
            }
        }

        int contrastVal = Math.max(0, Math.min(100, p.getInt("themeContrast", 50)));
        float ct = (contrastVal - 50) / 50f;
        if (ct > 0.01f) {
            if (bgStyle != BG_PURE) {
                int pushBg = dark ? 0xff000000 : 0xffffffff;
                for (int i = 0; i < bgGradientColors.length; i++) {
                    bgGradientColors[i] = tone(bgGradientColors[i], pushBg, ct * 0.28f);
                }
            }
            card = tone(card, dark ? 0xffffffff : accent, ct * (dark ? 0.08f : 0.06f));
            accent = adaptAccent(accent, dark);
        } else if (ct < -0.01f) {
            float soft = -ct;
            card = tone(card, bgGradientColors[0], soft * 0.34f);
            accent = tone(accent, card, soft * 0.18f);
            secondaryAccent = tone(secondaryAccent, card, soft * 0.18f);
        }

        bg = bgGradientColors[0];
        bg2 = bgGradientColors[bgGradientColors.length - 1];
        boolean cardDark = contrast(card) == -1;
        ink = tone(cardDark ? 0xfffafafa : 0xff151515, accent, 0.08f);
        muted = cardDark ? 0xffc7c9d4 : 0xff555555;

        persistResolvedColors(p);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg2);
        if (Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
        if (Build.VERSION.SDK_INT >= 28) getWindow().setNavigationBarDividerColor(bg2);
        int flags = 0;
        if (contrast(bg) != -1) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (contrast(bg2) != -1) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    void selectThemeMode(int mode) {
        SharedPreferences p = getPreferences(0);
        int prevMode = getThemeMode(p);
        boolean nextDark = mode == THEME_DARK || (mode == THEME_SYSTEM && (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES);
        SharedPreferences.Editor ed = p.edit()
                .putInt("themeMode", mode)
                .putBoolean("themeDark", nextDark)
                .putInt("style", 0)
                .putBoolean("glass", false);
        if (getPaletteMode(p) == PALETTE_CUSTOM && prevMode != mode) {
            ed.putInt("background", adaptBackground(bg, nextDark))
              .putInt("background2", adaptBackground(bg2, nextDark))
              .putInt("surface", adaptSurface(card, nextDark))
              .putInt("accent", adaptAccent(accent, nextDark))
              .putInt("secondaryAccent", adaptAccent(secondaryAccent, nextDark));
        }
        int[] grad = loadGradientStops(p);
        if (grad != null && prevMode != mode) {
            for (int i = 0; i < grad.length; i++) grad[i] = adaptBackground(grad[i], nextDark);
            JSONArray a = new JSONArray();
            for (int c : grad) a.put(c);
            ed.putString("gradientStops", a.toString());
        }
        ed.apply();
        loadTheme();
        Widget.refresh(this);
    }

    void selectBgStyle(int bgStyle) {
        SharedPreferences p = getPreferences(0);
        SharedPreferences.Editor ed = p.edit()
                .putInt("bgStyle", bgStyle)
                .putInt("style", 0)
                .putBoolean("glass", false);
        if (getPaletteMode(p) == PALETTE_CUSTOM) {
            boolean dark = isDarkTheme(p);
            int[] c = computeSchemeColors(accent, secondaryAccent, 0, false, dark, bgStyle);
            ed.putInt("background", c[0]).putInt("background2", c[1]).putInt("surface", c[2]);
        }
        ed.apply();
        loadTheme();
        Widget.refresh(this);
    }

    void selectDynamicPalette(int dynamicIndex) {
        SharedPreferences p = getPreferences(0);
        p.edit()
                .putInt("style", 0)
                .putBoolean("glass", false)
                .putInt("paletteMode", PALETTE_DYNAMIC)
                .putInt("dynamicIndex", dynamicIndex)
                .remove("gradientStops")
                .apply();
        loadTheme();
        Widget.refresh(this);
    }

    void selectPresetPalette(int paletteIndex) {
        SharedPreferences p = getPreferences(0);
        p.edit()
                .putInt("style", 0)
                .putBoolean("glass", false)
                .putInt("paletteMode", PALETTE_PRESET)
                .putInt("paletteChoice", paletteIndex)
                .remove("gradientStops")
                .apply();
        loadTheme();
        Widget.refresh(this);
    }

    void enterCustomPaletteMode() {
        SharedPreferences p = getPreferences(0);
        loadTheme();
        p.edit()
                .putInt("paletteMode", PALETTE_CUSTOM)
                .putInt("background", bg)
                .putInt("background2", bg2)
                .putInt("surface", card)
                .putInt("accent", accent)
                .putInt("secondaryAccent", secondaryAccent)
                .putInt("ink", ink)
                .putInt("muted", muted)
                .apply();
    }

    boolean editing = false;
    LinearLayout preview;

    TextView action(String label, Runnable run) {
        TextView t = txt(label, 15, accent);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), dp(14), dp(12), dp(14));
        t.setBackground(shape(card, 18));
        t.setOnClickListener(v -> run.run());
        return t;
    }

    View backPill(String label, Runnable run) {
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(12), dp(10), dp(16), dp(10));
        pill.setBackground(shape(card, 20));
        pill.setContentDescription("Назад к " + label);
        View chevron = new View(this) {
            final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Path path = new android.graphics.Path();

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                float w = getWidth(), h = getHeight();
                paint.setColor(accent);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                path.reset();
                path.moveTo(w * .62f, h * .22f);
                path.lineTo(w * .32f, h * .5f);
                path.lineTo(w * .62f, h * .78f);
                c.drawPath(path, paint);
            }
        };
        pill.addView(chevron, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView text = txt(label, 14, accent);
        text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.leftMargin = dp(4);
        pill.addView(text, tlp);
        pill.setOnClickListener(v -> run.run());
        return pill;
    }

    View checkAction(String label, boolean selected, Runnable run) {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(12), dp(12), dp(12), dp(12));
        btn.setBackground(shape(card, 16));
        btn.setContentDescription(label + (selected ? ", выбрана" : ""));
        if (selected) {
            View badge = new View(this) {
                final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                final android.graphics.Path check = new android.graphics.Path();

                @Override
                protected void onDraw(@NonNull android.graphics.Canvas c) {
                    float s = Math.min(getWidth(), getHeight()) / 24f;
                    c.save();
                    c.translate((getWidth() - 24f * s) / 2f, (getHeight() - 24f * s) / 2f);
                    c.scale(s, s);
                    paint.setStyle(android.graphics.Paint.Style.FILL);
                    paint.setColor(accent);
                    c.drawCircle(12f, 12f, 10.5f, paint);
                    paint.setStyle(android.graphics.Paint.Style.STROKE);
                    paint.setColor(contrast(accent));
                    paint.setStrokeWidth(2.3f);
                    paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                    check.reset();
                    check.moveTo(7.4f, 12.4f);
                    check.lineTo(10.5f, 15.5f);
                    check.lineTo(16.8f, 9.1f);
                    c.drawPath(check, paint);
                    c.restore();
                }
            };
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(18), dp(18));
            blp.rightMargin = dp(7);
            btn.addView(badge, blp);
        }
        TextView text = txt(label, 14, selected ? accent : muted);
        text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        text.setSingleLine(true);
        btn.addView(text, new LinearLayout.LayoutParams(-2, -2));
        btn.setOnClickListener(v -> run.run());
        return btn;
    }

    FrameLayout buildFrostedScrollScreen(ScrollView scroll, View header, boolean trackAppearanceRefs) {
        FrameLayout screen = new FrameLayout(this);
        screen.setBackground(backdrop());
        if (trackAppearanceRefs) appearanceRoot = screen;

        screen.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        final int topH = dp(86);
        final BlurHelper blurHelper = Build.VERSION.SDK_INT >= 31 ? new BlurHelper() : null;
        View blurOverlay = new View(this) {
            final android.graphics.Paint tintPaint = new android.graphics.Paint();
            final android.graphics.Paint maskPaint = new android.graphics.Paint();
            boolean inBlurDraw = false;

            {
                maskPaint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            }

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                int w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                if (Build.VERSION.SDK_INT >= 31 && blurHelper != null && c.isHardwareAccelerated() && !inBlurDraw) {
                    inBlurDraw = true;
                    try {
                        int save = c.saveLayer(0, 0, w, h, null);
                        blurHelper.drawBlurredScrollTop(c, w, h, dp(14), backdrop(), scroll, screen.getHeight());
                        int bgAlphaHi = (bg & 0x00ffffff) | 0x8c000000;
                        int bgAlphaMid = (bg & 0x00ffffff) | 0x44000000;
                        int bgAlphaZero = (bg & 0x00ffffff);
                        tintPaint.setShader(new android.graphics.LinearGradient(
                                0, 0, 0, h,
                                new int[]{bgAlphaHi, bgAlphaMid, bgAlphaZero},
                                new float[]{0f, 0.62f, 1f},
                                android.graphics.Shader.TileMode.CLAMP));
                        c.drawRect(0, 0, w, h, tintPaint);
                        maskPaint.setShader(new android.graphics.LinearGradient(
                                0, 0, 0, h,
                                new int[]{0xff000000, 0xff000000, 0x00000000},
                                new float[]{0f, 0.62f, 1f},
                                android.graphics.Shader.TileMode.CLAMP));
                        c.drawRect(0, 0, w, h, maskPaint);
                        c.restoreToCount(save);
                    } finally {
                        inBlurDraw = false;
                    }
                } else {
                    int bgTop = (bg & 0x00ffffff) | 0xf0000000;
                    int bgMid = (bg & 0x00ffffff) | 0xa8000000;
                    int bgZero = (bg & 0x00ffffff);
                    tintPaint.setShader(new android.graphics.LinearGradient(
                            0, 0, 0, h,
                            new int[]{bgTop, bgMid, bgZero},
                            new float[]{0f, 0.64f, 1f},
                            android.graphics.Shader.TileMode.CLAMP));
                    c.drawRect(0, 0, w, h, tintPaint);
                }
            }
        };
        if (trackAppearanceRefs) appearanceBlurHeader = blurOverlay;
        screen.addView(blurOverlay, new FrameLayout.LayoutParams(-1, topH, Gravity.TOP));

        View bottomFade = new View(this) {
            final android.graphics.Paint p = new android.graphics.Paint();

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                int w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                int c0 = (bg2 & 0x00ffffff);
                int c1 = (bg2 & 0x00ffffff) | 0xd8000000;
                p.setShader(new android.graphics.LinearGradient(0, 0, 0, h, c0, c1, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
            }
        };
        if (trackAppearanceRefs) appearanceBottomFade = bottomFade;
        screen.addView(bottomFade, new FrameLayout.LayoutParams(-1, dp(26), Gravity.BOTTOM));

        screen.addView(header, new FrameLayout.LayoutParams(-1, dp(68), Gravity.TOP));

        scroll.getViewTreeObserver().addOnScrollChangedListener(blurOverlay::invalidate);
        return screen;
    }

    void refreshPreview() {
        loadTheme();
        if (appearanceRoot != null) appearanceRoot.setBackground(backdrop());
        if (appearanceBlurHeader != null) appearanceBlurHeader.invalidate();
        if (appearanceBottomFade != null) appearanceBottomFade.invalidate();
        if (preview == null) return;
        preview.removeAllViews();
        preview.setBackgroundColor(Color.TRANSPARENT);
        SharedPreferences p = getPreferences(0);
        add(preview, txt("Предпросмотр · " + currentThemeSummary(), 13, accent));

        int pad = 6 + p.getInt("spacing", 50) / 5;
        LinearLayout sample = new LinearLayout(this);
        sample.setOrientation(LinearLayout.VERTICAL);
        sample.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
        sample.setBackground(shape(card, p.getInt("radius", 22)));
        add(sample, txt("2 пара  •  10:10–11:40", 13, accent));
        add(sample, txt("История государственного и муниципального управления", 18, -1));
        add(sample, txt("Севастьянов С. А.  ·  401Ц", 14, secondaryAccent));
        add(preview, sample);

        boolean hlPractice = p.getBoolean("highlightPractice", true);
        int pCol = resolvedPracticeAccent();
        LinearLayout practical = new LinearLayout(this);
        practical.setOrientation(LinearLayout.VERTICAL);
        practical.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
        practical.setBackground(hlPractice
                ? highlightShape(pCol, bagsu() && p.getInt("practiceColorCustom", 0) == 0)
                : shape(card, p.getInt("radius", 22)));
        add(practical, txt("3 пара  •  12:30–14:00  Практическое занятие", 13, hlPractice ? pCol : accent));
        add(practical, txt("Самоменеджмент", 17, -1));
        add(preview, practical);

        boolean hlCredit = p.getBoolean("highlightCredit", true);
        int cCol = resolvedCreditAccent();
        LinearLayout credit = new LinearLayout(this);
        credit.setOrientation(LinearLayout.VERTICAL);
        credit.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
        credit.setBackground(hlCredit
                ? highlightShape(cCol, false)
                : shape(card, p.getInt("radius", 22)));
        add(credit, txt("4 пара  •  14:10–15:40  Зачёт", 13, hlCredit ? cCol : accent));
        add(credit, txt("Философия", 17, -1));
        add(preview, credit);
    }

    String currentThemeSummary() {
        SharedPreferences p = getPreferences(0);
        int mode = getPaletteMode(p);
        boolean dark = isDarkTheme(p);
        if (mode == PALETTE_CUSTOM) return "Свои цвета";
        if (mode == PALETTE_DYNAMIC) {
            PaletteOption[] dyn = dynamicPalettes(dark);
            int idx = Math.max(0, Math.min(dyn.length - 1, p.getInt("dynamicIndex", 0)));
            return dyn[idx].name;
        }
        int idx = Math.max(0, Math.min(paletteNames.length - 1, p.getInt("paletteChoice", 0)));
        return paletteNames[idx];
    }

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
            "Индиго и золото",
            "Сирень и роза",
            "Мята и терракота",
            "Роза и синий",
            "Янтарь и бирюза",
            "Небо и коралл",
            "БАГСУ",
            "Изумруд и слива",
            "Графит и циан"
    };
    String[] paletteShortNames = {
            "Индиго",
            "Сирень",
            "Мята",
            "Роза",
            "Янтарь",
            "Небо",
            "БАГСУ",
            "Изумруд",
            "Графит"
    };

    View paletteCircle(int primary, int secondary, int innerTint, boolean selected) {
        return new View(this) {
            final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f, r = dp(18);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(primary);
                canvas.drawCircle(cx, cy, r, paint);
                paint.setColor(secondary);
                canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 0, 90, true, paint);
                paint.setColor(innerTint);
                canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 90, 90, true, paint);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1));
                paint.setColor(contrast(bg) == -1 ? 0x33ffffff : 0x22000000);
                canvas.drawCircle(cx, cy, r, paint);
                if (selected) {
                    paint.setStrokeWidth(dp(2));
                    paint.setColor(primary);
                    canvas.drawCircle(cx, cy, r + dp(4), paint);
                }
            }
        };
    }

    View paletteItem(String shortLabel, int primary, int secondary, int innerTint, boolean selected, String contentDesc, Runnable click) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(4), dp(2), dp(4), dp(2));
        View sample = paletteCircle(primary, secondary, innerTint, selected);
        sample.setTag("circle");
        sample.setContentDescription(contentDesc);
        sample.setSelected(selected);
        sample.setFocusable(true);
        sample.setOnClickListener(v -> click.run());
        col.addView(sample, new LinearLayout.LayoutParams(dp(54), dp(54)));
        TextView cap = txt(shortLabel, 11, selected ? accent : muted);
        cap.setGravity(Gravity.CENTER);
        cap.setSingleLine(true);
        cap.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (selected) cap.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        col.addView(cap, new LinearLayout.LayoutParams(dp(62), -2));
        return col;
    }

    View colorChip(String label, int colorValue, Runnable click) {
        LinearLayout chip = new LinearLayout(this);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(10), dp(11), dp(10), dp(11));
        chip.setBackground(shape(card, 16));
        chip.setTag(dp(16));
        View dot = new View(this) {
            final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy) - dp(1);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(colorValue);
                c.drawCircle(cx, cy, r, paint);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1));
                paint.setColor(contrast(card) == -1 ? 0x55ffffff : 0x33000000);
                c.drawCircle(cx, cy, r, paint);
            }
        };
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(16), dp(16));
        dlp.rightMargin = dp(6);
        chip.addView(dot, dlp);
        TextView t = txt(label, 13, -1);
        t.setSingleLine(true);
        chip.addView(t, new LinearLayout.LayoutParams(-2, -2));
        chip.setOnClickListener(v -> click.run());
        return chip;
    }

    View sliderRow(String title, int value, java.util.function.IntConsumer onLiveChange, Runnable onDone) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(12), dp(14), dp(10));
        box.setBackground(shape(card, 18));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = txt(title, 14, -1);
        top.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        TextView valText = txt(value + "%", 13, accent);
        valText.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        top.addView(valText);
        box.addView(top);

        SeekBar sb = new SeekBar(this);
        sb.setMax(100);
        sb.setProgress(Math.max(0, Math.min(100, value)));
        sb.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        sb.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));
        sb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(tone(card, ink, 0.25f)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                valText.setText(progress + "%");
                onLiveChange.accept(progress);
                refreshPreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (onDone != null) onDone.run();
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(6);
        box.addView(sb, slp);
        return box;
    }

    void appearance() {
        editing = true;
        loadTheme();
        SharedPreferences p = getPreferences(0);
        int themeMode = getThemeMode(p);
        boolean dark = isDarkTheme(p);
        int bgStyle = getBgStyle(p);
        int paletteMode = getPaletteMode(p);
        int dynamicIdx = p.getInt("dynamicIndex", 0);
        int chosenPreset = Math.max(0, Math.min(paletteNames.length - 1, p.getInt("paletteChoice", 0)));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(14), dp(20), dp(10));
        View back = chevronButton(false, "Назад", () -> {
            editing = false;
            savedAppearanceScrollY = 0;
            Widget.refresh(this);
            show();
        });
        back.setBackground(shape(card, 20));
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        backLp.rightMargin = dp(12);
        header.addView(back, backLp);
        TextView title = txt("Персонализация", 24, -1);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        appearanceScroll = scroll;
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(74), dp(20), dp(28));
        panel.setClipToPadding(false);
        scroll.addView(panel);

        preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.VERTICAL);
        preview.setPadding(dp(4), dp(2), dp(4), dp(2));
        add(panel, preview);
        refreshPreview();

        add(panel, txt("Тема", 18, -1));
        LinearLayout themes = new LinearLayout(this);
        String[] themeLabels = {"Система", "Белая", "Чёрная"};
        for (int i = 0; i < 3; i++) {
            final int m = i;
            boolean sel = themeMode == m;
            TextView v = txt(themeLabels[i], 14, sel ? contrast(accent) : ink);
            v.setTextColor(sel ? contrast(accent) : ink);
            v.setSelected(sel);
            v.setGravity(Gravity.CENTER);
            v.setSingleLine(true);
            v.setPadding(dp(6), dp(12), dp(6), dp(12));
            v.setBackground(shape(sel ? accent : card, 16));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            themes.addView(v, lp);
            v.setContentDescription(themeLabels[i] + (sel ? ", выбрана" : ""));
            v.setOnClickListener(view -> {
                savedAppearanceScrollY = scroll.getScrollY();
                selectThemeMode(m);
                appearance();
            });
        }
        add(panel, themes);

        add(panel, txt("Стиль фона", 18, -1));
        LinearLayout bgStyles = new LinearLayout(this);
        String[] bgLabels = {"В тон", "Градиент", "Мягкий", "Чистый"};
        for (int i = 0; i < 4; i++) {
            final int sIdx = i;
            boolean sel = bgStyle == sIdx;
            TextView v = txt(bgLabels[i], 13, sel ? contrast(accent) : ink);
            v.setTextColor(sel ? contrast(accent) : ink);
            v.setSelected(sel);
            v.setGravity(Gravity.CENTER);
            v.setSingleLine(true);
            v.setPadding(dp(4), dp(11), dp(4), dp(11));
            v.setBackground(shape(sel ? accent : card, 14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            bgStyles.addView(v, lp);
            v.setContentDescription("Фон: " + bgLabels[i] + (sel ? ", выбран" : ""));
            v.setOnClickListener(view -> {
                savedAppearanceScrollY = scroll.getScrollY();
                selectBgStyle(sIdx);
                appearance();
            });
        }
        add(panel, bgStyles);

        if (bgStyle == BG_GRADIENT) {
            add(panel, txt("Цвета и направление градиента", 16, -1));
            int[] currentStops = loadGradientStops(p);
            final int[] activeStops = (currentStops != null && currentStops.length >= 2) ? currentStops : bgGradientColors;

            HorizontalScrollView gradStrip = new HorizontalScrollView(this);
            gradStrip.setHorizontalScrollBarEnabled(false);
            LinearLayout gradRow = new LinearLayout(this);
            gradStrip.addView(gradRow);
            for (int i = 0; i < activeStops.length; i++) {
                final int stopIndex = i;
                Runnable onDel = activeStops.length > 2 ? () -> {
                    int[] next = new int[activeStops.length - 1];
                    int ptr = 0;
                    for (int j = 0; j < activeStops.length; j++) {
                        if (j != stopIndex) next[ptr++] = activeStops[j];
                    }
                    saveGradientStops(p, next);
                    Widget.refresh(this);
                    appearance();
                } : null;
                View stopChip = colorChip("Цвет " + (i + 1), activeStops[i], () -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    int[] working = activeStops.clone();
                    openColorPicker("Цвет градиента " + (stopIndex + 1), working[stopIndex], c -> {
                        working[stopIndex] = c;
                        saveGradientStops(p, working);
                    }, () -> {
                        Widget.refresh(this);
                        appearance();
                    }, onDel);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.rightMargin = dp(6);
                gradRow.addView(stopChip, lp);
            }
            if (activeStops.length < 5) {
                TextView addStop = txt("+ Цвет", 13, accent);
                addStop.setGravity(Gravity.CENTER);
                addStop.setPadding(dp(12), dp(11), dp(12), dp(11));
                addStop.setBackground(shape(card, 16));
                addStop.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
                addStop.setOnClickListener(v -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    int last = activeStops[activeStops.length - 1];
                    int nextColor = adaptBackground(shiftHue(last, 42f), dark);
                    int[] next = Arrays.copyOf(activeStops, activeStops.length + 1);
                    next[next.length - 1] = nextColor;
                    saveGradientStops(p, next);
                    Widget.refresh(this);
                    appearance();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.rightMargin = dp(6);
                gradRow.addView(addStop, lp);
            }
            if (currentStops != null) {
                TextView resetGrad = txt("Сброс", 13, muted);
                resetGrad.setGravity(Gravity.CENTER);
                resetGrad.setPadding(dp(12), dp(11), dp(12), dp(11));
                resetGrad.setBackground(shape(card, 16));
                resetGrad.setOnClickListener(v -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    saveGradientStops(p, null);
                    Widget.refresh(this);
                    appearance();
                });
                gradRow.addView(resetGrad);
            }
            add(panel, gradStrip);

            LinearLayout dirRow = new LinearLayout(this);
            int curAngle = Math.max(0, Math.min(3, p.getInt("gradientAngle", 0)));
            String[] dirLabels = {"↘ Диаг.", "↓ Вниз", "→ Вправо", "↙ Обр."};
            for (int i = 0; i < 4; i++) {
                final int aIdx = i;
                boolean sel = curAngle == aIdx;
                TextView dBtn = txt(dirLabels[i], 13, sel ? contrast(accent) : ink);
                dBtn.setTextColor(sel ? contrast(accent) : ink);
                dBtn.setSelected(sel);
                dBtn.setGravity(Gravity.CENTER);
                dBtn.setSingleLine(true);
                dBtn.setPadding(dp(4), dp(10), dp(4), dp(10));
                dBtn.setBackground(shape(sel ? accent : card, 14));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
                lp.setMargins(dp(3), 0, dp(3), 0);
                dirRow.addView(dBtn, lp);
                dBtn.setOnClickListener(v -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    p.edit().putInt("gradientAngle", aIdx).apply();
                    appearance();
                });
            }
            add(panel, dirRow);
        }

        add(panel, txt("Яркость и контраст", 18, -1));
        add(panel, sliderRow("Яркость фона", p.getInt("bgBrightness", 50),
                val -> p.edit().putInt("bgBrightness", val).apply(),
                () -> Widget.refresh(this)));
        add(panel, sliderRow("Контраст", p.getInt("themeContrast", 50),
                val -> p.edit().putInt("themeContrast", val).apply(),
                () -> Widget.refresh(this)));

        add(panel, txt("Из системы и обоев", 18, -1));
        add(panel, txt("Подбирается автоматически под ваши обои и палитру Android.", 13, muted));
        PaletteOption[] dyn = dynamicPalettes(dark);
        HorizontalScrollView dynStrip = new HorizontalScrollView(this);
        dynStrip.setHorizontalScrollBarEnabled(false);
        LinearLayout dynChoices = new LinearLayout(this);
        dynStrip.addView(dynChoices);
        for (int i = 0; i < dyn.length; i++) {
            final int idx = i;
            PaletteOption opt = dyn[i];
            boolean sel = paletteMode == PALETTE_DYNAMIC && dynamicIdx == idx;
            View item = paletteItem(opt.shortName, opt.primary, opt.secondary, circleInnerTint(dark, opt.primary), sel,
                    opt.name + (sel ? ", выбран" : ""), () -> {
                        savedAppearanceScrollY = scroll.getScrollY();
                        selectDynamicPalette(idx);
                        appearance();
                    });
            dynChoices.addView(item);
            if (sel) dynStrip.post(() -> dynStrip.smoothScrollTo(item.getLeft() - dynStrip.getWidth() / 2 + item.getWidth() / 2, 0));
        }
        add(panel, dynStrip);

        add(panel, txt("Готовые темы", 18, -1));
        add(panel, checkAction("Фирменная тема БАГСУ", paletteMode == PALETTE_PRESET && chosenPreset == BAGSU_INDEX, () -> {
            savedAppearanceScrollY = scroll.getScrollY();
            selectPresetPalette(BAGSU_INDEX);
            appearance();
        }));
        add(panel, txt("Цвет меняется и для белой, и для чёрной темы.", 13, muted));
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        LinearLayout choices = new LinearLayout(this);
        strip.addView(choices);
        for (int i = 0; i < paletteNames.length; i++) {
            final int index = i;
            int[] pair = (dark ? PALETTE_DARK : PALETTE_LIGHT)[index];
            boolean sel = paletteMode == PALETTE_PRESET && chosenPreset == index;
            View item = paletteItem(paletteShortNames[index], pair[0], pair[1], circleInnerTint(dark, pair[0]), sel,
                    paletteNames[index] + (sel ? ", выбран" : ""), () -> {
                        savedAppearanceScrollY = scroll.getScrollY();
                        selectPresetPalette(index);
                        appearance();
                    });
            choices.addView(item);
            if (sel) strip.post(() -> strip.smoothScrollTo(item.getLeft() - strip.getWidth() / 2 + item.getWidth() / 2, 0));
        }
        add(panel, strip);

        add(panel, txt("Свои цвета", 18, -1));
        add(panel, txt("Нажмите на элемент, чтобы выбрать точный цвет вручную.", 13, muted));
        LinearLayout customRow1 = new LinearLayout(this);
        String[] keys1 = {"background", "surface"};
        String[] labels1 = {"Фон", "Карточка"};
        int[] vals1 = {bg, card};
        for (int i = 0; i < 2; i++) {
            final String k = keys1[i];
            final String lbl = labels1[i];
            final int v0 = vals1[i];
            View chip = colorChip(lbl, v0, () -> {
                savedAppearanceScrollY = scroll.getScrollY();
                enterCustomPaletteMode();
                openColorPicker(lbl, v0, c -> {
                    SharedPreferences.Editor ed = p.edit().putInt(k, c);
                    if ("background".equals(k) && getBgStyle(p) != BG_GRADIENT) {
                        ed.putInt("background2", c);
                    }
                    ed.apply();
                }, () -> {
                    Widget.refresh(this);
                    appearance();
                }, null);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            customRow1.addView(chip, lp);
        }
        add(panel, customRow1);

        LinearLayout customRow2 = new LinearLayout(this);
        String[] keys2 = {"accent", "secondaryAccent"};
        String[] labels2 = {"Акцент", "Аудитории"};
        int[] vals2 = {accent, secondaryAccent};
        for (int i = 0; i < 2; i++) {
            final String k = keys2[i];
            final String lbl = labels2[i];
            final int v0 = vals2[i];
            View chip = colorChip(lbl, v0, () -> {
                savedAppearanceScrollY = scroll.getScrollY();
                enterCustomPaletteMode();
                openColorPicker(lbl, v0, c -> p.edit().putInt(k, c).apply(), () -> {
                    Widget.refresh(this);
                    appearance();
                }, null);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            customRow2.addView(chip, lp);
        }
        add(panel, customRow2);

        add(panel, txt("Выделение пар", 18, -1));
        add(panel, txt("Раздельные цвета и настройки для практик и зачётов.", 13, muted));
        boolean hlPractice = p.getBoolean("highlightPractice", true);
        boolean hlCredit = p.getBoolean("highlightCredit", true);
        LinearLayout hlToggleRow = new LinearLayout(this);
        View pToggle = checkAction("Практика", hlPractice, () -> {
            savedAppearanceScrollY = scroll.getScrollY();
            p.edit().putBoolean("highlightPractice", !hlPractice).apply();
            appearance();
        });
        View cToggle = checkAction("Зачёты", hlCredit, () -> {
            savedAppearanceScrollY = scroll.getScrollY();
            p.edit().putBoolean("highlightCredit", !hlCredit).apply();
            appearance();
        });
        LinearLayout.LayoutParams tlp1 = new LinearLayout.LayoutParams(0, -2, 1);
        tlp1.setMargins(dp(3), 0, dp(3), 0);
        LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, -2, 1);
        tlp2.setMargins(dp(3), 0, dp(3), 0);
        hlToggleRow.addView(pToggle, tlp1);
        hlToggleRow.addView(cToggle, tlp2);
        add(panel, hlToggleRow);

        if (hlPractice || hlCredit) {
            LinearLayout hlStyleRow = new LinearLayout(this);
            int curHlStyle = Math.max(HL_BORDER_FILL, Math.min(HL_FILL, p.getInt("highlightStyle", HL_BORDER_FILL)));
            String[] hlStyleLabels = {"Рамка + фон", "Рамка", "Заливка"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                boolean sel = curHlStyle == idx;
                TextView btn = txt(hlStyleLabels[i], 13, sel ? contrast(accent) : ink);
                btn.setTextColor(sel ? contrast(accent) : ink);
                btn.setSelected(sel);
                btn.setGravity(Gravity.CENTER);
                btn.setSingleLine(true);
                btn.setPadding(dp(4), dp(11), dp(4), dp(11));
                btn.setBackground(shape(sel ? accent : card, 14));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
                lp.setMargins(dp(3), 0, dp(3), 0);
                hlStyleRow.addView(btn, lp);
                btn.setOnClickListener(v -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    p.edit().putInt("highlightStyle", idx).apply();
                    appearance();
                });
            }
            add(panel, hlStyleRow);

            add(panel, sliderRow("Интенсивность выделения", p.getInt("highlightStrength", 55),
                    val -> p.edit().putInt("highlightStrength", val).apply(),
                    null));

            LinearLayout hlColorRow = new LinearLayout(this);
            int curPracticeColor = resolvedPracticeAccent();
            int curCreditColor = resolvedCreditAccent();
            View pColorChip = colorChip("Цвет практики", curPracticeColor, () -> {
                savedAppearanceScrollY = scroll.getScrollY();
                Runnable resetP = p.getInt("practiceColorCustom", 0) != 0 ? () -> {
                    p.edit().remove("practiceColorCustom").apply();
                    appearance();
                } : null;
                openColorPicker("Цвет практики", curPracticeColor,
                        c -> p.edit().putInt("practiceColorCustom", c).apply(),
                        this::appearance, resetP);
            });
            View cColorChip = colorChip("Цвет зачёта", curCreditColor, () -> {
                savedAppearanceScrollY = scroll.getScrollY();
                Runnable resetC = p.getInt("creditColorCustom", 0) != 0 ? () -> {
                    p.edit().remove("creditColorCustom").apply();
                    appearance();
                } : null;
                openColorPicker("Цвет зачёта", curCreditColor,
                        c -> p.edit().putInt("creditColorCustom", c).apply(),
                        this::appearance, resetC);
            });
            LinearLayout.LayoutParams hlp1 = new LinearLayout.LayoutParams(0, -2, 1);
            hlp1.setMargins(dp(3), 0, dp(3), 0);
            LinearLayout.LayoutParams hlp2 = new LinearLayout.LayoutParams(0, -2, 1);
            hlp2.setMargins(dp(3), 0, dp(3), 0);
            hlColorRow.addView(pColorChip, hlp1);
            hlColorRow.addView(cColorChip, hlp2);
            add(panel, hlColorRow);

            if (p.getInt("practiceColorCustom", 0) != 0 || p.getInt("creditColorCustom", 0) != 0) {
                add(panel, action("Сбросить цвета выделения", () -> {
                    savedAppearanceScrollY = scroll.getScrollY();
                    p.edit().remove("practiceColorCustom").remove("creditColorCustom").apply();
                    appearance();
                }));
            }
        }

        add(panel, txt("Начертание текста", 18, -1));
        LinearLayout fontOptions = new LinearLayout(this);
        boolean clear = p.getBoolean("fontClear", false);
        for (int i = 0; i < 2; i++) {
            final boolean choice = i == 1;
            TextView option = txt(choice ? "Чёткое" : "Мягкое", 15, clear == choice ? contrast(accent) : ink);
            option.setTextColor(clear == choice ? contrast(accent) : ink);
            option.setSelected(clear == choice);
            option.setGravity(Gravity.CENTER);
            option.setPadding(dp(8), dp(14), dp(8), dp(14));
            option.setTypeface(android.graphics.Typeface.create(choice ? "sans-serif-medium" : "sans-serif", android.graphics.Typeface.NORMAL));
            option.setBackground(shape(clear == choice ? accent : card, 16));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(4), 0, dp(4), 0);
            fontOptions.addView(option, lp);
            option.setContentDescription((choice ? "Чёткое" : "Мягкое") + (clear == choice ? ", выбрано" : ""));
            option.setOnClickListener(v -> {
                savedAppearanceScrollY = scroll.getScrollY();
                p.edit().putBoolean("fontClear", choice).apply();
                appearance();
            });
        }
        add(panel, fontOptions);
        add(panel, txt("Приложение", 18, -1));
        add(panel, action(AppUpdate.label(this), () -> AppUpdate.action(this)));
        add(panel, txt(AppUpdate.info(this), 13, muted));

        FrameLayout screen = buildFrostedScrollScreen(scroll, header, true);
        setContentView(screen);
        if (savedAppearanceScrollY > 0) {
            final int targetY = savedAppearanceScrollY;
            scroll.post(() -> {
                scroll.scrollTo(0, targetY);
                if (appearanceBlurHeader != null) appearanceBlurHeader.invalidate();
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (editing) {
            editing = false;
            savedAppearanceScrollY = 0;
            Widget.refresh(this);
            show();
        } else if (changesPage) {
            changesPage = false;
            show();
        } else {
            super.onBackPressed();
        }
    }

    void openColorPicker(String title, int initial, java.util.function.IntConsumer onColor, Runnable onDone, Runnable onNeutralReset) {
        float[] hsv = new float[3];
        Color.colorToHSV(initial, hsv);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(12), dp(20), dp(12));
        View swatch = new View(this);
        panel.addView(swatch, new LinearLayout.LayoutParams(-1, dp(44)));
        EditText hex = new EditText(this);
        hex.setSingleLine(true);
        panel.addView(hex);
        final boolean[] updating = {false};
        Runnable saveColor = () -> {
            int c = Color.HSVToColor(hsv);
            onColor.accept(c);
            swatch.setBackgroundColor(c);
            updating[0] = true;
            hex.setText(String.format(Locale.ROOT, "#%06X", c & 0xffffff));
            updating[0] = false;
            refreshPreview();
        };
        View palette = new View(this) {
            final android.graphics.Paint paint = new android.graphics.Paint(3);
            final float[] hueHsv = new float[]{0f, 1f, 1f};
            android.graphics.LinearGradient satShader, valShader;
            float lastHue = -1f;
            int lastW = -1, lastH = -1;

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas canvas) {
                int iw = getWidth(), ih = getHeight();
                if (iw <= 0 || ih <= 0) return;
                float w = iw, h = ih;
                if (satShader == null || iw != lastW || hsv[0] != lastHue) {
                    hueHsv[0] = hsv[0];
                    satShader = new android.graphics.LinearGradient(0, 0, w, 0, 0xffffffff, Color.HSVToColor(hueHsv), android.graphics.Shader.TileMode.CLAMP);
                    lastHue = hsv[0];
                }
                if (valShader == null || ih != lastH) {
                    valShader = new android.graphics.LinearGradient(0, 0, 0, h, 0x00000000, 0xff000000, android.graphics.Shader.TileMode.CLAMP);
                }
                lastW = iw;
                lastH = ih;
                paint.setShader(satShader);
                canvas.drawRect(0, 0, w, h, paint);
                paint.setShader(valShader);
                canvas.drawRect(0, 0, w, h, paint);
                paint.setShader(null);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(0xffffffff);
                canvas.drawCircle(hsv[1] * w, (1 - hsv[2]) * h, dp(7), paint);
                paint.setColor(0xff000000);
                canvas.drawCircle(hsv[1] * w, (1 - hsv[2]) * h, dp(9), paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
            }

            @Override
            public boolean performClick() {
                return super.performClick();
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_UP) performClick();
                hsv[1] = Math.max(0, Math.min(1, e.getX() / getWidth()));
                hsv[2] = 1 - Math.max(0, Math.min(1, e.getY() / getHeight()));
                saveColor.run();
                invalidate();
                return true;
            }
        };
        panel.addView(palette, new LinearLayout.LayoutParams(-1, dp(180)));
        View hue = new View(this) {
            final android.graphics.Paint paint = new android.graphics.Paint(3);
            final int[] hueColors = new int[]{0xffff0000, 0xffffff00, 0xff00ff00, 0xff00ffff, 0xff0000ff, 0xffff00ff, 0xffff0000};
            android.graphics.LinearGradient hueShader;
            int lastW = -1;

            @Override
            protected void onDraw(@NonNull android.graphics.Canvas c) {
                int iw = getWidth(), ih = getHeight();
                if (iw <= 0 || ih <= 0) return;
                if (hueShader == null || iw != lastW) {
                    hueShader = new android.graphics.LinearGradient(0, 0, iw, 0, hueColors, null, android.graphics.Shader.TileMode.CLAMP);
                    lastW = iw;
                }
                paint.setShader(hueShader);
                c.drawRect(0, 0, iw, ih, paint);
                paint.setShader(null);
                paint.setColor(0xffffffff);
                paint.setStrokeWidth(dp(3));
                float hx = hsv[0] / 360 * iw;
                c.drawLine(hx, 0, hx, ih, paint);
            }

            @Override
            public boolean performClick() {
                return super.performClick();
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_UP) performClick();
                hsv[0] = Math.max(0, Math.min(359.99f, e.getX() / getWidth() * 360));
                saveColor.run();
                palette.invalidate();
                invalidate();
                return true;
            }
        };
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(32));
        hp.topMargin = dp(12);
        panel.addView(hue, hp);
        hex.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (!updating[0] && s.toString().matches("#[0-9a-fA-F]{6}")) {
                    int color = Color.parseColor(s.toString());
                    Color.colorToHSV(color, hsv);
                    onColor.accept(color);
                    swatch.setBackgroundColor(color);
                    palette.invalidate();
                    hue.invalidate();
                    refreshPreview();
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable e) {}
        });
        saveColor.run();
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(panel)
                .setPositiveButton("Готово", (d, w) -> {
                    if (onDone != null) onDone.run();
                })
                .setOnCancelListener(d -> {
                    if (onDone != null) onDone.run();
                });
        if (onNeutralReset != null) {
            builder.setNeutralButton("Убрать / Сброс", (d, w) -> onNeutralReset.run());
        }
        builder.show();
    }

    boolean bagsu() {
        SharedPreferences p = getPreferences(0);
        return getPaletteMode(p) == PALETTE_PRESET && p.getInt("paletteChoice", 0) == BAGSU_INDEX;
    }

    int resolvedPracticeAccent() {
        SharedPreferences p = getPreferences(0);
        int custom = p.getInt("practiceColorCustom", 0);
        if (custom != 0) return custom;
        boolean dark = contrast(card) == -1;
        return bagsu() ? (dark ? 0xffffc247 : 0xff9a6200) : accent;
    }

    int resolvedCreditAccent() {
        SharedPreferences p = getPreferences(0);
        int custom = p.getInt("creditColorCustom", 0);
        if (custom != 0) return custom;
        boolean dark = contrast(card) == -1;
        if (bagsu()) return dark ? 0xff6ee79c : 0xff167942;
        int prac = resolvedPracticeAccent();
        if (hueDistance(secondaryAccent, prac) >= 42f && colorSaturation(secondaryAccent) >= 0.14f) {
            return secondaryAccent;
        }
        return adaptAccent(shiftHue(prac, 138f), dark);
    }

    GradientDrawable highlightShape(int color, boolean bagsuWarm) {
        SharedPreferences p = getPreferences(0);
        int hlStyle = Math.max(HL_BORDER_FILL, Math.min(HL_FILL, p.getInt("highlightStyle", HL_BORDER_FILL)));
        int strength = Math.max(0, Math.min(100, p.getInt("highlightStrength", 55)));
        boolean dark = contrast(card) == -1;
        float fillAmount = (dark ? 0.08f : 0.05f) + (strength / 100f) * (dark ? 0.28f : 0.18f);
        int strokeDp = strength < 25 ? 1 : (strength > 78 ? 3 : 2);

        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(p.getInt("radius", 22)));
        if (hlStyle == HL_BORDER) {
            d.setColor(card);
        } else if (bagsuWarm) {
            int warmFill = dark ? 0xff39290f : 0xfffff2d5;
            d.setColor(tone(card, warmFill, Math.min(1f, 0.45f + strength / 160f)));
        } else {
            float amt = hlStyle == HL_FILL ? Math.min(0.42f, fillAmount * 1.35f) : fillAmount;
            d.setColor(tone(card, color, amt));
        }

        if (hlStyle != HL_FILL) {
            int strokeCol = bagsuWarm ? (dark ? 0xffffc247 : 0xffc18416) : color;
            d.setStroke(dp(strokeDp), strokeCol);
        }
        return d;
    }

    void render(LocalDate d) {
        SharedPreferences p = getPreferences(0);
        boolean hlPractice = p.getBoolean("highlightPractice", true);
        boolean hlCredit = p.getBoolean("highlightCredit", true);
        add(root, txt(Data.date(d), 22, -1));
        JSONArray a = Data.rows(this, d);
        if (a == null || a.length() == 0) {
            add(root, txt(a == null ? "Нет подтверждённых данных" : "Нет занятий", 16, 0xffaeb4c3));
            return;
        }
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            int pair = o.optInt("pair");
            LinearLayout l = new LinearLayout(this);
            l.setOrientation(LinearLayout.VERTICAL);
            int pad = 6 + p.getInt("spacing", 50) / 5;
            l.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
            String lessonType = Data.lessonType(o.optString("type"), o.optString("title"));
            boolean isPractice = "Практическое занятие".equals(lessonType);
            boolean isCredit = "Зачёт".equals(lessonType) || "Дифференцированный зачёт".equals(lessonType);
            boolean highlighted = (isPractice && hlPractice) || (isCredit && hlCredit);
            int headColor = accent;
            if (highlighted) {
                headColor = isCredit ? resolvedCreditAccent() : resolvedPracticeAccent();
                l.setBackground(highlightShape(headColor, isPractice && bagsu() && p.getInt("practiceColorCustom", 0) == 0));
            } else {
                l.setBackground(shape(card, p.getInt("radius", 22)));
            }
            String time = (pair >= 1 && pair <= Data.TIMES.length) ? Data.TIMES[pair - 1] : "";
            String headerText = pair + " пара  •  " + time + (lessonType.isEmpty() ? "" : "  " + lessonType);
            add(l, txt(headerText, 13, headColor));
            add(l, txt(o.optString("title"), 19, -1));
            String teacher = Data.teacherLabel(o.optString("teacher"));
            if (!teacher.isEmpty()) add(l, txt(teacher, 14, 0xffc7c9d4));
            if (!o.optString("room").isEmpty()) add(l, txt("Аудитория " + o.optString("room"), 14, secondaryAccent));
            add(root, l);
        }
    }
}
