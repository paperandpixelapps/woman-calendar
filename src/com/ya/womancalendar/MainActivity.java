package com.ya.womancalendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowInsets;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Scroller;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.Locale;
import java.util.TreeSet;

public class MainActivity extends Activity {
    private static final int REQ_EXPORT = 1001;
    private static final int REQ_IMPORT = 1002;

    // Palette sampled in spirit from the reference screenshot (own drawing,
    // no assets). Fields rather than constants: applyPalette() fills them
    // for the light or the dark theme before any view is built.
    private int HEADER_BG, BAND, SEGMENT_ACTIVE, CAL_BG, FLOWER, FIRST_DAY,
            PERIOD_DAY, HATCH, CYCLE_NUM, INFO_BG, NAV_BG, INK, GREY,
            CARD, SURFACE, NOTE_BG, ICON_BG, DIVIDER, CELL_BG, CELL_BORDER, CELL_STROKE,
            RING_GREY, RING_TODAY, CENTER_GREY, FORECAST_DOT, FORECAST_RING,
            NOTE_PAGE, NOTE_OUTLINE, NOTE_FOLD;

    // Theme: 0 = follow system (default), 1 = light, 2 = dark.
    private int themeMode = 0;
    private boolean darkTheme = false;

    private void applyPalette() {
        if (!darkTheme) {
            HEADER_BG = Color.parseColor("#F9E3EA");
            BAND = Color.parseColor("#EE8CA6");
            SEGMENT_ACTIVE = Color.parseColor("#E75480");
            CAL_BG = Color.parseColor("#F5C6D3");
            FLOWER = Color.parseColor("#EFA9BE");
            FIRST_DAY = Color.parseColor("#E85D4D");
            PERIOD_DAY = Color.parseColor("#F2A18E");
            HATCH = Color.parseColor("#D96A5F");
            CYCLE_NUM = Color.parseColor("#C2436B");
            INFO_BG = Color.parseColor("#F0A6BB");
            NAV_BG = Color.parseColor("#FDEEF2");
            INK = Color.parseColor("#2B2B2B");
            GREY = Color.parseColor("#8A7A80");
            CARD = Color.WHITE;
            SURFACE = Color.WHITE;
            NOTE_BG = Color.parseColor("#FDE7EE");
            ICON_BG = Color.parseColor("#FDE7EE");
            DIVIDER = Color.parseColor("#F3DCE4");
            CELL_BG = Color.WHITE;
            CELL_BORDER = Color.WHITE;
            CELL_STROKE = Color.BLACK;
            RING_GREY = Color.parseColor("#BDBDBD");
            RING_TODAY = Color.parseColor("#757575");
            CENTER_GREY = Color.parseColor("#9E9E9E");
            FORECAST_DOT = Color.WHITE;
            FORECAST_RING = Color.parseColor("#E8A0A8");
            NOTE_PAGE = Color.WHITE;
            NOTE_OUTLINE = Color.parseColor("#7A4A5E");
            NOTE_FOLD = Color.parseColor("#F5C6D3");
        } else {
            // Same pink identity on a deep plum ground; period reds stay
            // bright enough to read at a glance in the dark.
            // Keep the floral decoration as a faint ground layer and lift
            // every interactive surface well above it. In 1.6.8 the cells
            // and petals had nearly the same plum value, so they visually
            // merged wherever a flower passed behind the calendar grid.
            HEADER_BG = Color.parseColor("#21161F");
            BAND = Color.parseColor("#8A3A5C");
            SEGMENT_ACTIVE = Color.parseColor("#E75480");
            CAL_BG = Color.parseColor("#171017");
            FLOWER = Color.parseColor("#2B1825");
            FIRST_DAY = Color.parseColor("#E85D4D");
            PERIOD_DAY = Color.parseColor("#C96A5A");
            HATCH = Color.parseColor("#FF8A7A");
            CYCLE_NUM = Color.parseColor("#FF9EBB");
            INFO_BG = Color.parseColor("#7A3550");
            NAV_BG = Color.parseColor("#21161F");
            INK = Color.parseColor("#F6EAF0");
            GREY = Color.parseColor("#C9AEBB");
            CARD = Color.parseColor("#3A2C3A");
            SURFACE = Color.parseColor("#171017");
            NOTE_BG = Color.parseColor("#463345");
            ICON_BG = Color.parseColor("#513A4D");
            DIVIDER = Color.parseColor("#6B4B61");
            CELL_BG = Color.parseColor("#41303F");
            CELL_BORDER = Color.parseColor("#73536A");
            CELL_STROKE = Color.parseColor("#F6EAF0");
            RING_GREY = Color.parseColor("#7A6472");
            RING_TODAY = Color.parseColor("#E8CBD9");
            CENTER_GREY = Color.parseColor("#D8BCC8");
            FORECAST_DOT = Color.parseColor("#41303F");
            FORECAST_RING = Color.parseColor("#FF9EBB");
            NOTE_PAGE = Color.parseColor("#F6EAF0");
            NOTE_OUTLINE = Color.parseColor("#2B1B28");
            NOTE_FOLD = Color.parseColor("#E8A0B8");
        }
    }

    // Languages live in I18n (11 languages). tr() takes ru/en/de/fr inline;
    // other languages are looked up by the English string.
    private static final String[] LANG_CODES = I18n.LANG_CODES;
    private static final String[] LANG_NAMES = I18n.LANG_NAMES;
    private static final String[][] MONTHS = I18n.MONTHS;
    private static final String[][] MONTHS_GEN = I18n.MONTHS_GEN;
    private static final String[][] WEEKDAYS = I18n.WEEKDAYS;
    private static final String[][] WEEKDAYS_FULL = I18n.WEEKDAYS_FULL;
    private static final String[][] MONTHS_ABBR = I18n.MONTHS_ABBR;
    private int lang = 1;

    // Support link comes from BuildFlags: set in the GitHub/F-Droid
    // build, empty in store builds (STORE=1), where the card is hidden.
    private static final String SUPPORT_URL = BuildFlags.SUPPORT_URL;

    private String tr(String ru, String en, String de, String fr) {
        switch (lang) {
            case 0: return ru;
            case 2: return de;
            case 3: return fr;
            case 1: return en;
            default: return I18n.extra(lang, en);
        }
    }

    private final TreeSet<LocalDate> marked = new TreeSet<>();
    private final TreeMap<LocalDate, String> notes = new TreeMap<>();
    private LocalDate selected = LocalDate.now();
    private LocalDate pendingStart = null;
    private boolean yearsMode = false;

    // Precomputed for drawing
    private Set<LocalDate> predicted = new TreeSet<>();
    private List<LocalDate> combinedStarts = new ArrayList<>();
    private LocalDate firstActualStart = null;

    private int currentTab = 1; // 0 = Home, 1 = Calendar, 2 = Settings; opens on calendar
    private LinearLayout calendarScreen;
    private ScrollView homeScreen;
    private ScrollView settingsScreen;
    private TextView homeDate;
    private TextView homeNoteText;
    private TextView homeStats;
    private CircleView circleView;
    private CalendarView calendarView;
    private ScrollView yearsScroll;
    private LinearLayout yearsBody;
    private TextView infoText;
    private TextView segYears;
    private TextView segMonths;
    private final List<TextView> navLabels = new ArrayList<>();
    private final List<TextView> navIcons = new ArrayList<>();

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private float dpf(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (saved != null) {
            String s = saved.getString("selected");
            String p = saved.getString("pending");
            if (s != null) selected = LocalDate.parse(s);
            if (p != null) pendingStart = LocalDate.parse(p);
            yearsMode = saved.getBoolean("yearsMode", false);
            currentTab = saved.getInt("currentTab", 1);
        }
        loadLanguage();
        loadTheme();
        loadData();
        // Deprecated and a no-op under enforced edge-to-edge (API 35+),
        // where the header background shows through instead.
        if (Build.VERSION.SDK_INT < 35) getWindow().setStatusBarColor(HEADER_BG);
        buildUi();
        refresh();
        calendarView.post(() -> calendarView.scrollToToday(false));
    }

    private void loadLanguage() {
        // First install: device language if supported, else English.
        // A manually saved choice always overrides the device language.
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        lang = I18n.resolveLanguage(prefs.getString("language", null),
                Locale.getDefault().getLanguage());
    }

    private void setLanguage(int newLang) {
        if (newLang == lang) return;
        lang = newLang;
        getSharedPreferences("settings", MODE_PRIVATE).edit()
                .putString("language", LANG_CODES[lang]).apply();
        navLabels.clear();
        navIcons.clear();
        buildUi();
        refresh();
        if (currentTab == 1) calendarView.post(() -> calendarView.scrollToToday(false));
    }

    private void loadTheme() {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        String saved = prefs.getString("theme", "system");
        themeMode = "light".equals(saved) ? 1 : "dark".equals(saved) ? 2 : 0;
        resolveTheme();
    }

    /** Resolve themeMode against the system night mode and apply it. */
    private void resolveTheme() {
        boolean systemDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        darkTheme = themeMode == 2 || (themeMode == 0 && systemDark);
        applyPalette();
        // Dialogs and the note editor follow the same theme.
        setTheme(darkTheme ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        // Do not touch WindowInsetsController here: resolveTheme() runs
        // from loadTheme() in onCreate(), before setContentView(), when
        // PhoneWindow has no decor view yet. On Android 11+ calling
        // getWindow().getInsetsController() in that state throws an NPE
        // inside PhoneWindow (the null check cannot help), which made
        // 1.6.7 crash on launch. buildUi() applies the system-bar
        // appearance right after setContentView() instead.
    }

    /** Light/dark system-bar icons. Call only after setContentView(). */
    private void applySystemBarsAppearance() {
        if (Build.VERSION.SDK_INT < 30) return;
        if (getWindow().peekDecorView() == null) return;
        android.view.WindowInsetsController c =
                getWindow().getInsetsController();
        if (c != null) {
            int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            c.setSystemBarsAppearance(darkTheme ? 0 : mask, mask);
        }
    }

    private void setThemeMode(int mode) {
        if (mode == themeMode) return;
        themeMode = mode;
        getSharedPreferences("settings", MODE_PRIVATE).edit()
                .putString("theme", mode == 1 ? "light" : mode == 2 ? "dark" : "system")
                .apply();
        resolveTheme();
        if (Build.VERSION.SDK_INT < 35) getWindow().setStatusBarColor(HEADER_BG);
        navLabels.clear();
        navIcons.clear();
        buildUi();
        refresh();
        if (currentTab == 1) calendarView.post(() -> calendarView.scrollToToday(false));
    }

    private String themeName(int mode) {
        switch (mode) {
            case 1: return tr("Светлая", "Light", "Hell", "Clair");
            case 2: return tr("Тёмная", "Dark", "Dunkel", "Sombre");
            default: return tr("Системная", "System", "System", "Système");
        }
    }

    private void showThemePicker() {
        // Order shown: Light, Dark, System.
        String[] names = {themeName(1), themeName(2), themeName(0)};
        int checked = themeMode == 1 ? 0 : themeMode == 2 ? 1 : 2;
        new AlertDialog.Builder(this)
                .setTitle(tr("Тема", "Theme", "Design", "Thème"))
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    d.dismiss();
                    setThemeMode(which == 0 ? 1 : which == 1 ? 2 : 0);
                })
                .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), null)
                .show();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // System dark mode toggled while running: follow it live when the
        // theme is set to System (uiMode is in configChanges).
        if (themeMode != 0) return;
        boolean wasDark = darkTheme;
        resolveTheme();
        if (wasDark != darkTheme) {
            if (Build.VERSION.SDK_INT < 35) getWindow().setStatusBarColor(HEADER_BG);
            navLabels.clear();
            navIcons.clear();
            buildUi();
            refresh();
            if (currentTab == 1) calendarView.post(() -> calendarView.scrollToToday(false));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("selected", selected.toString());
        if (pendingStart != null) out.putString("pending", pendingStart.toString());
        out.putBoolean("yearsMode", yearsMode);
        out.putInt("currentTab", currentTab);
    }

    // ---------- UI skeleton ----------
    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(CAL_BG);

        // Header: app title + Today button
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(HEADER_BG);
        header.setPadding(dp(16), dp(10), dp(12), dp(10));
        TextView title = new TextView(this);
        title.setText(tr("Мой календарь", "My Calendar", "Mein Kalender", "Mon calendrier"));
        title.setTextColor(INK);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        TextView todayBtn = new TextView(this);
        todayBtn.setText(tr("Сегодня", "Today", "Heute", "Aujourd'hui"));
        todayBtn.setTextColor(SEGMENT_ACTIVE);
        todayBtn.setTextSize(16);
        todayBtn.setTypeface(Typeface.DEFAULT_BOLD);
        todayBtn.setPadding(dp(14), dp(9), dp(14), dp(9));
        todayBtn.setBackground(roundedBg(CARD, darkTheme ? CELL_BORDER : BAND, dp(20)));
        todayBtn.setOnClickListener(v -> goToday());
        header.addView(todayBtn);
        root.addView(header);

        // Screens: home / calendar (header and bottom nav are common)
        FrameLayout screens = new FrameLayout(this);
        screens.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(screens);

        calendarScreen = new LinearLayout(this);
        calendarScreen.setOrientation(LinearLayout.VERTICAL);
        screens.addView(calendarScreen, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        homeScreen = buildHomeScreen();
        screens.addView(homeScreen, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        settingsScreen = buildSettingsScreen();
        screens.addView(settingsScreen, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Pink band: segmented Years | Months, then weekday row
        LinearLayout band = new LinearLayout(this);
        band.setOrientation(LinearLayout.VERTICAL);
        band.setBackgroundColor(BAND);
        band.setPadding(dp(10), dp(10), dp(10), dp(6));

        LinearLayout segment = new LinearLayout(this);
        segment.setOrientation(LinearLayout.HORIZONTAL);
        segment.setBackground(roundedBg(CARD, darkTheme ? CELL_BORDER : 0, dp(8)));
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(dp(260),
                LinearLayout.LayoutParams.WRAP_CONTENT);
        segLp.gravity = Gravity.CENTER_HORIZONTAL;
        segment.setLayoutParams(segLp);
        segYears = segmentButton(tr("Годы", "Years", "Jahre", "Années"), v -> setYearsMode(true));
        segMonths = segmentButton(tr("Месяцы", "Months", "Monate", "Mois"), v -> setYearsMode(false));
        segment.addView(segYears);
        segment.addView(segMonths);
        band.addView(segment);

        LinearLayout weekdays = new LinearLayout(this);
        weekdays.setOrientation(LinearLayout.HORIZONTAL);
        weekdays.setPadding(0, dp(10), 0, dp(2));
        for (String wd : WEEKDAYS[lang]) {
            TextView t = new TextView(this);
            t.setText(wd);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(INK);
            t.setTextSize(15);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            weekdays.addView(t);
        }
        band.addView(weekdays);
        calendarScreen.addView(band);

        // Content: continuous months / years
        FrameLayout content = new FrameLayout(this);
        content.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        calendarView = new CalendarView(this);
        content.addView(calendarView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        yearsScroll = new ScrollView(this);
        yearsScroll.setBackgroundColor(CAL_BG);
        yearsBody = new LinearLayout(this);
        yearsBody.setOrientation(LinearLayout.VERTICAL);
        yearsBody.setPadding(dp(10), dp(8), dp(10), dp(16));
        yearsScroll.addView(yearsBody);
        yearsScroll.setVisibility(View.GONE);
        content.addView(yearsScroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        calendarScreen.addView(content);

        // Bottom pink info bar (tap cancels a pending selection)
        infoText = new TextView(this);
        infoText.setTextColor(Color.WHITE);
        infoText.setTextSize(17);
        infoText.setBackgroundColor(INFO_BG);
        infoText.setPadding(dp(16), dp(10), dp(16), dp(10));
        infoText.setMinHeight(dp(56));
        infoText.setOnClickListener(v -> {
            if (pendingStart != null) {
                pendingStart = null;
                refresh();
            }
        });
        calendarScreen.addView(infoText);

        // Bottom navigation: Home / Calendar / Settings
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(NAV_BG);
        nav.setPadding(dp(4), dp(6), dp(4), dp(8));
        nav.addView(navItem("⌂", tr("Главная", "Home", "Start", "Accueil"), v -> showTab(0)));
        nav.addView(navItem("▦", tr("Календарь", "Calendar", "Kalender", "Calendrier"), v -> showTab(1)));
        nav.addView(navItem("⚙", tr("Настройки", "Settings", "Einstellungen", "Paramètres"), v -> showTab(2)));
        root.addView(nav);

        setContentView(root);
        applySystemBarsAppearance();
        applySystemBarInsets(root, header, nav);
        setYearsMode(yearsMode);
        showTab(currentTab);
    }

    // Edge-to-edge is enforced for targetSdk 35+ on Android 15+ (no opt-out
    // at 36): without this the header would draw under the status bar and
    // the bottom nav under the gesture/navigation bar. On older Android the
    // system already insets the content, so only pad on API 35+.
    // The header keeps its pink background behind the status bar and the
    // nav its light background behind the navigation bar.
    private void applySystemBarInsets(LinearLayout root, LinearLayout header,
                                      LinearLayout nav) {
        if (Build.VERSION.SDK_INT < 35) return;
        final int headerTop = header.getPaddingTop();
        final int navBottom = nav.getPaddingBottom();
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            nav.setPadding(nav.getPaddingLeft(), nav.getPaddingTop(),
                    nav.getPaddingRight(), navBottom + bars.bottom);
            root.setPadding(bars.left, 0, bars.right, 0);
            return WindowInsets.CONSUMED;
        });
        root.requestApplyInsets();
    }

    private TextView segmentButton(String text, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(17);
        t.setPadding(0, dp(9), 0, dp(9));
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        t.setOnClickListener(listener);
        return t;
    }

    private LinearLayout navItem(String icon, String label, View.OnClickListener listener) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        item.setPadding(0, dp(2), 0, dp(2));
        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setGravity(Gravity.CENTER);
        iconView.setTextSize(24);
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setGravity(Gravity.CENTER);
        labelView.setTextSize(13);
        item.addView(iconView);
        item.addView(labelView);
        item.setOnClickListener(listener);
        navIcons.add(iconView);
        navLabels.add(labelView);
        return item;
    }

    private GradientDrawable roundedBg(int fill, int strokeColor, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radiusPx);
        d.setColor(fill);
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private void setYearsMode(boolean years) {
        yearsMode = years;
        if (calendarView == null) return;
        calendarView.setVisibility(years ? View.GONE : View.VISIBLE);
        yearsScroll.setVisibility(years ? View.VISIBLE : View.GONE);
        styleSegment(segYears, years);
        styleSegment(segMonths, !years);
        if (years) buildYears();
    }

    private void styleSegment(TextView t, boolean active) {
        if (t == null) return;
        t.setBackground(active ? roundedBg(SEGMENT_ACTIVE, 0, dp(8)) : null);
        t.setTextColor(active ? Color.WHITE : INK);
        t.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    private void goToday() {
        selected = LocalDate.now();
        showTab(1);
        setYearsMode(false);
        refresh();
        calendarView.post(() -> calendarView.scrollToToday(true));
    }


    // ---------- Tabs ----------
    private void showTab(int tab) {
        currentTab = tab;
        if (homeScreen != null) homeScreen.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        if (calendarScreen != null) {
            calendarScreen.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        }
        if (settingsScreen != null) {
            settingsScreen.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        }
        refreshNav();
        if (tab == 0) refreshHome();
    }

    private void refreshNav() {
        for (int i = 0; i < navLabels.size(); i++) {
            boolean active = i == currentTab;
            navLabels.get(i).setTextColor(active ? SEGMENT_ACTIVE : INK);
            navLabels.get(i).setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            navIcons.get(i).setTextColor(active ? SEGMENT_ACTIVE : INK);
        }
    }

    // ---------- Home screen ----------
    private ScrollView buildHomeScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(SURFACE);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);

        homeDate = new TextView(this);
        homeDate.setBackgroundColor(BAND);
        homeDate.setTextColor(Color.WHITE);
        homeDate.setTextSize(18);
        homeDate.setTypeface(Typeface.DEFAULT_BOLD);
        homeDate.setGravity(Gravity.CENTER);
        homeDate.setPadding(dp(12), dp(10), dp(12), dp(10));
        body.addView(homeDate);

        FrameLayout circleFrame = new FrameLayout(this);
        circleFrame.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(370)));
        circleView = new CircleView(this);
        circleFrame.addView(circleView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        body.addView(circleFrame);

        // Note bar for today: light pink, pencil button on the right
        LinearLayout noteBar = new LinearLayout(this);
        noteBar.setOrientation(LinearLayout.HORIZONTAL);
        noteBar.setGravity(Gravity.CENTER_VERTICAL);
        noteBar.setBackground(roundedBg(NOTE_BG, darkTheme ? CELL_BORDER : 0, dp(26)));
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteLp.setMargins(dp(14), dp(6), dp(14), dp(6));
        noteBar.setLayoutParams(noteLp);
        noteBar.setPadding(dp(18), dp(10), dp(10), dp(10));
        homeNoteText = new TextView(this);
        homeNoteText.setTextSize(17);
        homeNoteText.setMaxLines(2);
        homeNoteText.setEllipsize(TextUtils.TruncateAt.END);
        homeNoteText.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        noteBar.addView(homeNoteText);
        TextView pencil = new TextView(this);
        pencil.setText("✎");
        pencil.setTextColor(Color.WHITE);
        pencil.setTextSize(24);
        pencil.setGravity(Gravity.CENTER);
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(SEGMENT_ACTIVE);
        pencil.setBackground(circleBg);
        pencil.setLayoutParams(new LinearLayout.LayoutParams(dp(54), dp(54)));
        noteBar.addView(pencil);
        View.OnClickListener editToday = v -> editNote(LocalDate.now());
        noteBar.setOnClickListener(editToday);
        pencil.setOnClickListener(editToday);
        body.addView(noteBar);

        homeStats = new TextView(this);
        homeStats.setTextColor(INK);
        homeStats.setTextSize(16);
        homeStats.setPadding(dp(20), dp(12), dp(20), dp(24));
        body.addView(homeStats);
        return scroll;
    }

    private void refreshHome() {
        if (homeDate == null) return;
        LocalDate today = LocalDate.now();
        homeDate.setText(homeDateText(today));
        String note = notes.get(today);
        if (note != null && !note.isEmpty()) {
            homeNoteText.setText(note);
            homeNoteText.setTextColor(INK);
        } else {
            homeNoteText.setText(tr("Заметка на сегодня", "Note for today", "Notiz für heute", "Note du jour"));
            homeNoteText.setTextColor(GREY);
        }
        StringBuilder sb = new StringBuilder();
        if (marked.isEmpty()) {
            sb.append(tr("Отметьте первый и последний день месячных в календаре — здесь появятся день цикла и прогноз.",
                    "Mark the first and last day of your period in the calendar — the cycle day and forecast will appear here.",
                    "Markieren Sie den ersten und letzten Tag Ihrer Periode im Kalender — Zyklustag und Prognose erscheinen dann hier.",
                    "Marquez le premier et le dernier jour de vos règles dans le calendrier — le jour du cycle et la prévision apparaîtront ici."));
        } else {
            LocalDate next = CycleLogic.nextForecastStart(marked, today);
            if (next != null && next.isAfter(today)) {
                sb.append(tr("Осталось (дней): ", "Days left: ", "Verbleibende Tage: ", "Jours restants : "))
                  .append(ChronoUnit.DAYS.between(today, next));
                sb.append("\n").append(tr("Ожидаемое начало: ", "Expected start: ", "Erwarteter Beginn: ", "Début prévu : "))
                  .append(fmt(next));
            } else if (next != null) {
                sb.append(tr("По прогнозу начало: ", "Forecast start: ", "Prognostizierter Beginn: ", "Début prévu : "))
                  .append(fmt(next));
            } else {
                sb.append(tr("Последнее начало: ", "Last start: ", "Letzter Beginn: ", "Dernier début : "))
                  .append(fmt(CycleLogic.lastPeriodStart(marked)));
                sb.append("\n").append(tr("Отметьте ещё один период — появится прогноз.",
                        "Mark one more period to see a forecast.",
                        "Markieren Sie eine weitere Periode, um eine Prognose zu sehen.",
                        "Marquez une période de plus pour voir une prévision."));
            }
            long avgCycle = CycleLogic.averageCycle(marked);
            long avgPeriod = CycleLogic.averagePeriod(marked);
            if (avgCycle > 0) sb.append("\n")
                    .append(tr("Средний цикл: ", "Average cycle: ", "Durchschnittlicher Zyklus: ", "Cycle moyen : "))
                    .append(avgCycle)
                    .append(tr(" дн.", " days", " Tage", " jours"));
            if (avgPeriod > 0) sb.append("  •  ")
                    .append(tr("Средняя длительность: ", "Average length: ", "Durchschnittliche Dauer: ", "Durée moyenne : "))
                    .append(avgPeriod)
                    .append(tr(" дн.", " days", " Tage", " jours"));
        }
        homeStats.setText(sb.toString());
        if (circleView != null) circleView.invalidate();
    }

    /** Cycle ring widget: one dot per cycle day, drawn in code like the reference. */
    private class CircleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CircleView(Context context) {
            super(context);
            setContentDescription(tr("День цикла", "Cycle day", "Zyklustag", "Jour du cycle"));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            LocalDate today = LocalDate.now();
            long cd = cycleDayFor(today);
            int cycleDots = CycleLogic.ringCycleDots(marked, today);
            int len = CycleLogic.ringLength(marked, today);
            LocalDate cycleStart = CycleLogic.displayCycleStart(marked, today);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float ringR = Math.min(getWidth(), getHeight()) / 2f - dpf(30);
            float innerR = ringR - dpf(36);
            float dotR = Math.max(dpf(5), Math.min(dpf(13),
                    (float) (2 * Math.PI * ringR / len / 2.7)));

            // Inner grey circle
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dpf(5));
            paint.setColor(RING_GREY);
            canvas.drawCircle(cx, cy, innerR, paint);

            for (int i = 0; i < len; i++) {
                double angle = Math.toRadians(-90 + i * 360.0 / len);
                float x = cx + (float) (ringR * Math.cos(angle));
                float y = cy + (float) (ringR * Math.sin(angle));
                LocalDate date = cycleStart == null ? null : cycleStart.plusDays(i);
                boolean isTodayDot = cd > 0 && i == cd - 1;
                if (i < cycleDots && date != null && marked.contains(date)) {
                    // Period day: solid red
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(FIRST_DAY);
                    canvas.drawCircle(x, y, dotR, paint);
                } else if (i >= cycleDots) {
                    // Forecast next period: white dot with red hatching
                    Path clip = new Path();
                    clip.addCircle(x, y, dotR, Path.Direction.CW);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(FORECAST_DOT);
                    canvas.drawCircle(x, y, dotR, paint);
                    canvas.save();
                    canvas.clipPath(clip);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dpf(2));
                    paint.setColor(HATCH);
                    for (float ly = y - dotR + dpf(3); ly < y + dotR; ly += dpf(5)) {
                        canvas.drawLine(x - dotR, ly, x + dotR, ly, paint);
                    }
                    canvas.restore();
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dpf(1));
                    paint.setColor(FORECAST_RING);
                    canvas.drawCircle(x, y, dotR, paint);
                } else {
                    // Ordinary cycle day (past or future): grey dot.
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(RING_GREY);
                    canvas.drawCircle(x, y, dotR, paint);
                }
                if (isTodayDot) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dpf(2.5f));
                    paint.setColor(RING_TODAY);
                    canvas.drawCircle(x, y, dotR + dpf(4), paint);
                    // Triangle marker on the inner circle pointing at today
                    float tx = cx + (float) (innerR * Math.cos(angle));
                    float ty = cy + (float) (innerR * Math.sin(angle));
                    float px = (float) -Math.sin(angle), py = (float) Math.cos(angle);
                    Path tri = new Path();
                    tri.moveTo(cx + (float) ((innerR + dpf(16)) * Math.cos(angle)),
                            cy + (float) ((innerR + dpf(16)) * Math.sin(angle)));
                    tri.lineTo(tx + px * dpf(9), ty + py * dpf(9));
                    tri.lineTo(tx - px * dpf(9), ty - py * dpf(9));
                    tri.close();
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(RING_GREY);
                    canvas.drawPath(tri, paint);
                }
            }

            // Center: cycle-day label + big number
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(CENTER_GREY);
            textPaint.setTypeface(Typeface.DEFAULT);
            textPaint.setTextSize(dpf(24));
            canvas.drawText(tr("День цикла", "Cycle day", "Zyklustag", "Jour du cycle"), cx, cy - dpf(52), textPaint);
            textPaint.setTextSize(dpf(76));
            canvas.drawText(cd > 0 ? String.valueOf(cd) : "—", cx, cy + dpf(28), textPaint);
            if (cd <= 0) {
                textPaint.setTextSize(dpf(15));
                String hint = tr("отметьте дни\nв календаре", "mark days\nin the calendar",
                        "Tage im Kalender\nmarkieren", "marquez les jours\ndans le calendrier");
                String[] lines = hint.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    canvas.drawText(lines[i], cx, cy + dpf(62 + i * 20), textPaint);
                }
            }
        }
    }

    // ---------- Years view ----------
    private void buildYears() {
        yearsBody.removeAllViews();
        int thisYear = LocalDate.now().getYear();
        for (int year = thisYear - 10; year <= thisYear + 5; year++) {
            TextView yearTitle = new TextView(this);
            yearTitle.setText(String.valueOf(year));
            yearTitle.setTextColor(INK);
            yearTitle.setTextSize(22);
            yearTitle.setTypeface(Typeface.DEFAULT_BOLD);
            yearTitle.setGravity(Gravity.END);
            yearTitle.setPadding(0, dp(14), dp(4), dp(6));
            yearsBody.addView(yearTitle);

            GridLayout grid = new GridLayout(this);
            grid.setColumnCount(3);
            for (int m = 1; m <= 12; m++) {
                YearMonth ym = YearMonth.of(year, m);
                int count = 0;
                for (LocalDate d : marked) if (YearMonth.from(d).equals(ym)) count++;
                TextView card = new TextView(this);
                card.setText(MONTHS[lang][m - 1] + (count > 0 ? "\n● " + count : "\n"));
                card.setTextColor(INK);
                card.setTextSize(16);
                card.setGravity(Gravity.CENTER);
                card.setPadding(dp(6), dp(14), dp(6), dp(14));
                boolean isCurrent = ym.equals(YearMonth.now());
                card.setBackground(roundedBg(CARD, isCurrent ? CELL_STROKE : (darkTheme ? CELL_BORDER : 0), dp(14)));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = 0;
                lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
                lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                card.setLayoutParams(lp);
                card.setOnClickListener(v -> {
                    setYearsMode(false);
                    calendarView.post(() -> calendarView.scrollToMonth(ym, true));
                });
                grid.addView(card);
            }
            yearsBody.addView(grid);
        }
        // Start near the current year
        yearsScroll.post(() -> yearsScroll.scrollTo(0, Math.max(0, yearsBody.getHeight() / 2)));
    }

    // ---------- Refresh / info ----------
    private void refresh() {
        LocalDate from = YearMonth.now().minusMonths(121).atDay(1);
        LocalDate to = YearMonth.now().plusMonths(121).atEndOfMonth();
        predicted = CycleLogic.predictedDays(marked, from, to);
        combinedStarts = new ArrayList<>(CycleLogic.periodStarts(marked));
        combinedStarts.addAll(CycleLogic.forecastStarts(marked, to));
        combinedStarts.sort(null);
        List<LocalDate> actual = CycleLogic.periodStarts(marked);
        firstActualStart = actual.isEmpty() ? null : actual.get(0);
        if (calendarView != null) calendarView.invalidate();
        updateInfo();
        refreshNav();
        refreshHome();
    }

    private long cycleDayFor(LocalDate date) {
        LocalDate best = null;
        for (LocalDate s : combinedStarts) {
            if (!s.isAfter(date)) best = s; else break;
        }
        // No number before the first actual period start.
        if (best == null || firstActualStart == null || date.isBefore(firstActualStart)) return -1;
        return ChronoUnit.DAYS.between(best, date) + 1;
    }

    private String fmt(LocalDate d) {
        String month = MONTHS_GEN[lang][d.getMonthValue() - 1];
        switch (lang) {
            case 1: return month + " " + d.getDayOfMonth() + ", " + d.getYear();
            case 2: case 9: return d.getDayOfMonth() + ". " + month + " " + d.getYear();
            case 4: return d.getDayOfMonth() + " de " + month + " de " + d.getYear();
            case 5: return d.getDayOfMonth() + " de " + month + " de " + d.getYear();
            default: return d.getDayOfMonth() + " " + month + " " + d.getYear();
        }
    }

    private String homeDateText(LocalDate d) {
        String weekday = WEEKDAYS_FULL[lang][d.getDayOfWeek().getValue() - 1];
        String month = MONTHS_ABBR[lang][d.getMonthValue() - 1];
        switch (lang) {
            case 1: return weekday + ", " + month + " " + d.getDayOfMonth() + ", " + d.getYear();
            case 2: case 9: return weekday + ", " + d.getDayOfMonth() + ". " + month + " " + d.getYear();
            case 7: return d.getDayOfMonth() + " " + month + " " + d.getYear() + " " + weekday;
            default: return weekday + " " + d.getDayOfMonth() + " " + month + " " + d.getYear();
        }
    }

    private String cycleDayPhrase(long cd) {
        return String.format(Locale.ROOT, I18n.CYCLE_DAY_PHRASE[lang], cd);
    }

    private void updateInfo() {
        if (infoText == null) return;
        StringBuilder sb = new StringBuilder();
        if (pendingStart != null) {
            sb.append(tr("Первый день: ", "First day: ", "Erster Tag: ", "Premier jour : "))
              .append(fmt(pendingStart));
            sb.append("\n").append(tr(
                    "Выберите последний день (тот же день — один день, отмена — нажатие сюда)",
                    "Choose the last day (same day = one day; tap here to cancel)",
                    "Wählen Sie den letzten Tag (gleicher Tag = ein Tag; hier tippen zum Abbrechen)",
                    "Choisissez le dernier jour (même jour = un jour ; touchez ici pour annuler)"));
        } else {
            LocalDate today = LocalDate.now();
            LocalDate next = CycleLogic.nextForecastStart(marked, today);
            if (marked.isEmpty()) {
                sb.append(tr("Нажмите на первый день месячных в календаре",
                        "Tap the first day of your period in the calendar",
                        "Tippen Sie im Kalender auf den ersten Tag Ihrer Periode",
                        "Touchez le premier jour de vos règles dans le calendrier"));
            } else if (next == null) {
                sb.append(tr("Последнее начало: ", "Last start: ", "Letzter Beginn: ", "Dernier début : "))
                  .append(fmt(CycleLogic.lastPeriodStart(marked)));
                sb.append("\n").append(tr("Отметьте ещё один период — появится прогноз",
                        "Mark one more period to see a forecast",
                        "Markieren Sie eine weitere Periode, um eine Prognose zu sehen",
                        "Marquez une période de plus pour voir une prévision"));
            } else if (next.isAfter(today)) {
                sb.append(tr("Осталось (дней): ", "Days left: ", "Verbleibende Tage: ", "Jours restants : "))
                  .append(ChronoUnit.DAYS.between(today, next));
                sb.append("\n").append(tr("Ожидаемое начало: ", "Expected start: ", "Erwarteter Beginn: ", "Début prévu : "))
                  .append(fmt(next));
            } else {
                sb.append(tr("По прогнозу начало: ", "Forecast start: ", "Prognostizierter Beginn: ", "Début prévu : "))
                  .append(fmt(next));
            }
            long cd = cycleDayFor(selected);
            sb.append("\n").append(fmt(selected));
            if (cd > 0) sb.append(" — ").append(cycleDayPhrase(cd));
            String note = notes.get(selected);
            // Preview only: a long note is truncated with "…" so it cannot
            // flood the info bar; the full text stays in the note editor.
            if (note != null && !note.isEmpty())
                sb.append(" • ").append(NotePreview.preview(note));
        }
        infoText.setText(sb.toString());
    }

    // ---------- Continuous calendar (custom-drawn, visible months only) ----------
    private class CalendarView extends View {
        private static final int MONTHS_BEFORE = 120;
        private static final int MONTHS_AFTER = 120;
        private final YearMonth anchor = YearMonth.now();
        private final int monthCount = MONTHS_BEFORE + MONTHS_AFTER + 1;
        private float[] monthOffsets = new float[0];
        private float totalHeight = 0;
        private float scrollYPos = 0;
        private boolean laidOutOnce = false;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Scroller scroller;
        private VelocityTracker velocityTracker;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private float downX, downY, lastY;
        private long downTime;
        private boolean dragging = false;
        private boolean longPressed = false;
        private final int touchSlop;

        CalendarView(Context context) {
            super(context);
            scroller = new Scroller(context);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            setContentDescription(tr("Календарь. Нажмите на первый и последний день месячных.",
                    "Calendar. Tap the first and last day of your period.",
                    "Kalender. Tippen Sie auf den ersten und letzten Tag Ihrer Periode.",
                    "Calendrier. Touchez le premier et le dernier jour de vos règles."));
        }

        private float padH() { return dpf(6); }
        private float gap() { return dpf(4); }
        private float cellW() { return (getWidth() - 2 * padH() - 6 * gap()) / 7f; }
        private float cellH() { return cellW() * 1.5f; }
        private float titleH() { return dpf(40); }

        private YearMonth monthAt(int index) { return anchor.plusMonths(index - MONTHS_BEFORE); }
        private int indexOf(YearMonth ym) {
            return (int) ChronoUnit.MONTHS.between(anchor, ym) + MONTHS_BEFORE;
        }
        private int rowsOf(YearMonth ym) {
            int lead = ym.atDay(1).getDayOfWeek().getValue() - 1;
            return (lead + ym.lengthOfMonth() + 6) / 7;
        }
        private float monthHeight(YearMonth ym) {
            return titleH() + rowsOf(ym) * cellH() + (rowsOf(ym) - 1) * gap() + dpf(12);
        }

        private void computeOffsets() {
            if (getWidth() == 0) return;
            monthOffsets = new float[monthCount];
            float y = 0;
            for (int i = 0; i < monthCount; i++) {
                monthOffsets[i] = y;
                y += monthHeight(monthAt(i));
            }
            totalHeight = y;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            // Keep the same month at the top across rotation/resize.
            YearMonth keep = null;
            float frac = 0;
            if (monthOffsets.length > 0 && oldw > 0) {
                int idx = monthIndexAt(scrollYPos);
                keep = monthAt(idx);
                float mh = monthHeight(keep);
                frac = mh > 0 ? (scrollYPos - monthOffsets[idx]) / mh : 0;
            }
            computeOffsets();
            if (keep != null) {
                int idx = indexOf(keep);
                scrollYPos = monthOffsets[idx] + frac * monthHeight(keep);
            }
            clampScroll();
            if (!laidOutOnce && h > 0) {
                laidOutOnce = true;
                scrollToToday(false);
            }
        }

        private float maxScroll() { return Math.max(0, totalHeight - getHeight()); }
        private void clampScroll() {
            scrollYPos = Math.max(0, Math.min(scrollYPos, maxScroll()));
        }

        private int monthIndexAt(float y) {
            int lo = 0, hi = monthCount - 1;
            while (lo < hi) {
                int mid = (lo + hi + 1) / 2;
                if (monthOffsets[mid] <= y) lo = mid; else hi = mid - 1;
            }
            return lo;
        }

        void scrollToMonth(YearMonth ym, boolean animate) {
            if (monthOffsets.length == 0) { post(() -> scrollToMonth(ym, animate)); return; }
            int idx = Math.max(0, Math.min(monthCount - 1, indexOf(ym)));
            scrollToPos(monthOffsets[idx], animate);
        }

        void scrollToToday(boolean animate) {
            if (monthOffsets.length == 0 || getHeight() == 0) {
                post(() -> scrollToToday(animate));
                return;
            }
            LocalDate today = LocalDate.now();
            YearMonth ym = YearMonth.from(today);
            int idx = indexOf(ym);
            float top = monthOffsets[idx];
            int lead = ym.atDay(1).getDayOfWeek().getValue() - 1;
            int row = (lead + today.getDayOfMonth() - 1) / 7;
            float cellTop = top + titleH() + row * (cellH() + gap());
            float cellBottom = cellTop + cellH();
            float target = top;
            if (cellBottom - target > getHeight() - dpf(8)) {
                target = cellBottom - getHeight() + dpf(12);
            }
            scrollToPos(target, animate);
        }

        private void scrollToPos(float target, boolean animate) {
            target = Math.max(0, Math.min(target, maxScroll()));
            if (animate) {
                scroller.startScroll(0, Math.round(scrollYPos), 0,
                        Math.round(target - scrollYPos), 350);
                invalidate();
            } else {
                scroller.abortAnimation();
                scrollYPos = target;
                invalidate();
            }
        }

        @Override
        public void computeScroll() {
            if (scroller.computeScrollOffset()) {
                scrollYPos = scroller.getCurrY();
                clampScroll();
                invalidate();
            }
        }

        private LocalDate dateAt(float x, float yContent) {
            if (monthOffsets.length == 0) return null;
            int idx = monthIndexAt(yContent);
            YearMonth ym = monthAt(idx);
            float localY = yContent - monthOffsets[idx] - titleH();
            if (localY < 0) return null;
            int row = (int) (localY / (cellH() + gap()));
            if (row < 0 || row >= rowsOf(ym)) return null;
            if (localY - row * (cellH() + gap()) > cellH()) return null;
            int col = (int) ((x - padH()) / (cellW() + gap()));
            if (col < 0 || col > 6) return null;
            if (x - padH() - col * (cellW() + gap()) > cellW()) return null;
            int lead = ym.atDay(1).getDayOfWeek().getValue() - 1;
            int day = row * 7 + col - lead + 1;
            if (day < 1 || day > ym.lengthOfMonth()) return null;
            return ym.atDay(day);
        }

        private final Runnable longPressRunnable = () -> {
            LocalDate date = dateAt(downX, downY + scrollYPos);
            if (date != null && !dragging) {
                longPressed = true;
                onDayLongPress(date);
            }
        };

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
            velocityTracker.addMovement(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    scroller.abortAnimation();
                    downX = e.getX(); downY = e.getY(); lastY = e.getY();
                    downTime = e.getEventTime();
                    dragging = false; longPressed = false;
                    handler.postDelayed(longPressRunnable, 550);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dy = e.getY() - lastY;
                    if (!dragging && Math.abs(e.getY() - downY) > touchSlop) {
                        dragging = true;
                        handler.removeCallbacks(longPressRunnable);
                    }
                    if (dragging) {
                        scrollYPos -= dy;
                        clampScroll();
                        invalidate();
                    }
                    lastY = e.getY();
                    return true;
                case MotionEvent.ACTION_UP:
                    handler.removeCallbacks(longPressRunnable);
                    if (dragging) {
                        velocityTracker.computeCurrentVelocity(1000);
                        float vy = velocityTracker.getYVelocity();
                        scroller.fling(0, Math.round(scrollYPos), 0, Math.round(-vy),
                                0, 0, 0, Math.round(maxScroll()));
                        invalidate();
                    } else if (!longPressed && e.getEventTime() - downTime < 550) {
                        LocalDate date = dateAt(e.getX(), e.getY() + scrollYPos);
                        if (date != null) onDayTap(date);
                    }
                    recycleVelocity();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(longPressRunnable);
                    recycleVelocity();
                    return true;
                default:
                    return super.onTouchEvent(e);
            }
        }

        private void recycleVelocity() {
            if (velocityTracker != null) { velocityTracker.recycle(); velocityTracker = null; }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(CAL_BG);
            drawFlowers(canvas);
            if (monthOffsets.length == 0) return;
            float viewTop = scrollYPos;
            float viewBottom = scrollYPos + getHeight();
            int first = monthIndexAt(viewTop);
            for (int i = first; i < monthCount && monthOffsets[i] < viewBottom; i++) {
                drawMonth(canvas, monthAt(i), monthOffsets[i] - scrollYPos);
            }
        }

        /** Own translucent floral background, drawn in code. */
        private void drawFlowers(Canvas canvas) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(FLOWER);
            paint.setAlpha(darkTheme ? 58 : 110);
            drawFlower(canvas, getWidth() * 0.12f, getHeight() * 0.16f, getWidth() * 0.34f);
            drawFlower(canvas, getWidth() * 0.92f, getHeight() * 0.72f, getWidth() * 0.40f);
            drawFlower(canvas, getWidth() * 0.30f, getHeight() * 1.02f, getWidth() * 0.36f);
            paint.setAlpha(255);
        }

        private void drawFlower(Canvas canvas, float cx, float cy, float r) {
            canvas.save();
            canvas.translate(cx, cy);
            for (int i = 0; i < 8; i++) {
                canvas.save();
                canvas.rotate(i * 45f);
                canvas.drawOval(new RectF(-r * 0.16f, -r, r * 0.16f, -r * 0.18f), paint);
                canvas.restore();
            }
            canvas.restore();
        }

        private void drawMonth(Canvas canvas, YearMonth ym, float top) {
            // Month title, right-aligned bold like the reference.
            textPaint.setColor(INK);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextSize(dpf(21));
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(MONTHS[lang][ym.getMonthValue() - 1] + "  " + ym.getYear(),
                    getWidth() - padH() - dpf(4), top + dpf(28), textPaint);

            int lead = ym.atDay(1).getDayOfWeek().getValue() - 1;
            LocalDate today = LocalDate.now();
            for (int day = 1; day <= ym.lengthOfMonth(); day++) {
                LocalDate date = ym.atDay(day);
                int pos = lead + day - 1;
                int row = pos / 7, col = pos % 7;
                float x = padH() + col * (cellW() + gap());
                float y = top + titleH() + row * (cellH() + gap());
                if (y + cellH() < 0 || y > getHeight()) continue;
                drawCell(canvas, date, x, y, today);
            }
        }

        private Path cellPath(float x, float y) {
            Path path = new Path();
            float rTop = dpf(16), rBottom = dpf(10);
            path.addRoundRect(new RectF(x, y, x + cellW(), y + cellH()),
                    new float[]{rTop, rTop, rTop, rTop, rBottom, rBottom, rBottom, rBottom},
                    Path.Direction.CW);
            return path;
        }

        private void drawCell(Canvas canvas, LocalDate date, float x, float y, LocalDate today) {
            boolean isMarked = marked.contains(date);
            boolean isFirst = CycleLogic.isPeriodStart(marked, date);
            boolean isPending = date.equals(pendingStart);
            boolean isForecast = !isMarked && !isPending && predicted.contains(date);
            Path path = cellPath(x, y);

            if (darkTheme) {
                // Soft offset shadow separates the raised cell from both
                // the near-black ground and any petal behind it.
                canvas.save();
                canvas.translate(0, dpf(2));
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.BLACK);
                paint.setAlpha(105);
                canvas.drawPath(path, paint);
                paint.setAlpha(255);
                canvas.restore();
            }
            paint.setStyle(Paint.Style.FILL);
            if (isPending || isFirst) paint.setColor(FIRST_DAY);
            else if (isMarked) paint.setColor(PERIOD_DAY);
            else paint.setColor(CELL_BG);
            canvas.drawPath(path, paint);
            if (darkTheme) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpf(1));
                paint.setColor(CELL_BORDER);
                canvas.drawPath(path, paint);
            }

            if (isForecast) {
                canvas.save();
                canvas.clipPath(path);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpf(2));
                paint.setColor(HATCH);
                paint.setAlpha(200);
                for (float ly = y + dpf(7); ly < y + cellH(); ly += dpf(8)) {
                    canvas.drawLine(x, ly, x + cellW(), ly, paint);
                }
                paint.setAlpha(255);
                canvas.restore();
            }

            if (date.equals(selected) || date.equals(today) || isPending) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpf(2.5f));
                paint.setColor(CELL_STROKE);
                canvas.drawPath(path, paint);
            }

            // Day number top-left bold, cycle day in pink parentheses.
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextSize(dpf(18));
            textPaint.setColor(darkTheme && (isMarked || isPending) ? Color.WHITE : INK);
            String dayText = String.valueOf(date.getDayOfMonth());
            float tx = x + dpf(7);
            float ty = y + dpf(24);
            canvas.drawText(dayText, tx, ty, textPaint);
            long cd = cycleDayFor(date);
            if (cd > 0) {
                float w = textPaint.measureText(dayText);
                textPaint.setTypeface(Typeface.DEFAULT);
                textPaint.setTextSize(dpf(11));
                textPaint.setColor(isMarked || isPending ? Color.WHITE : CYCLE_NUM);
                canvas.drawText("(" + cd + ")", tx + w + dpf(2), ty - dpf(7), textPaint);
            }
            if (notes.containsKey(date)) {
                drawNoteIcon(canvas, x + cellW() - dpf(6), y + cellH() - dpf(6));
            }
        }

        /**
         * Note marker: a small notepad page with ruled lines and a folded
         * corner, drawn in code (no emoji). White page + dark outline keeps
         * it legible on white, forecast-hatched and red period cells alike.
         * (right, bottom) is the icon's bottom-right corner.
         */
        private void drawNoteIcon(Canvas canvas, float right, float bottom) {
            float w = dpf(17), h = dpf(20);
            float left = right - w, top = bottom - h;
            float fold = dpf(5);
            Path page = new Path();
            page.moveTo(left, top);
            page.lineTo(right - fold, top);
            page.lineTo(right, top + fold);
            page.lineTo(right, bottom);
            page.lineTo(left, bottom);
            page.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(NOTE_PAGE);
            canvas.drawPath(page, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dpf(1.6f));
            paint.setColor(NOTE_OUTLINE);
            canvas.drawPath(page, paint);
            // Folded corner
            Path corner = new Path();
            corner.moveTo(right - fold, top);
            corner.lineTo(right - fold, top + fold);
            corner.lineTo(right, top + fold);
            corner.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(NOTE_FOLD);
            canvas.drawPath(corner, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dpf(1.2f));
            paint.setColor(NOTE_OUTLINE);
            canvas.drawPath(corner, paint);
            // Ruled lines = handwriting
            paint.setStrokeWidth(dpf(1.6f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(SEGMENT_ACTIVE);
            float lx1 = left + dpf(3.5f), lx2 = right - dpf(3.5f);
            canvas.drawLine(lx1, top + dpf(8), lx2, top + dpf(8), paint);
            canvas.drawLine(lx1, top + dpf(12), lx2, top + dpf(12), paint);
            canvas.drawLine(lx1, top + dpf(16), left + w * 0.62f, top + dpf(16), paint);
            paint.setStrokeCap(Paint.Cap.BUTT);
        }
    }

    // ---------- Marking model: first day -> last day range ----------
    private void onDayTap(LocalDate date) {
        selected = date;
        if (pendingStart != null) {
            if (date.equals(pendingStart)) {
                marked.add(date);
                pendingStart = null;
                saveData();
            } else if (date.isAfter(pendingStart)) {
                long len = ChronoUnit.DAYS.between(pendingStart, date) + 1;
                if (len > 14) {
                    LocalDate start = pendingStart;
                    new AlertDialog.Builder(this)
                            .setTitle(String.format(Locale.ROOT, tr("Отметить %d дней?", "Mark %d days?",
                                    "%d Tage markieren?", "Marquer %d jours ?"), len))
                            .setMessage(String.format(Locale.ROOT, tr("С %s по %s — это длинный период. Отметить все эти дни?",
                                    "From %s to %s is a long period. Mark all these days?",
                                    "Von %s bis %s ist eine lange Periode. Alle diese Tage markieren?",
                                    "Du %s au %s, c'est une longue période. Marquer tous ces jours ?"),
                                    fmt(start), fmt(date)))
                            .setPositiveButton(tr("Отметить", "Mark", "Markieren", "Marquer"), (d, w) -> {
                                TreeSet<LocalDate> merged =
                                        CycleLogic.withRange(marked, start, date);
                                marked.clear();
                                marked.addAll(merged);
                                pendingStart = null;
                                saveData();
                                refresh();
                            })
                            .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), (d, w) -> refresh())
                            .show();
                } else {
                    TreeSet<LocalDate> merged = CycleLogic.withRange(marked, pendingStart, date);
                    marked.clear();
                    marked.addAll(merged);
                    pendingStart = null;
                    saveData();
                }
            } else {
                // Earlier day: treat as a new first day.
                pendingStart = date;
            }
            refresh();
            return;
        }
        if (marked.contains(date)) {
            LocalDate[] block = CycleLogic.blockContaining(marked, date);
            new AlertDialog.Builder(this)
                    .setTitle(tr("Удалить отметку?", "Delete marking?", "Markierung löschen?", "Supprimer le marquage ?"))
                    .setMessage(String.format(Locale.ROOT, tr("Период с %s по %s будет удалён целиком.",
                            "The period from %s to %s will be deleted entirely.",
                            "Die Periode von %s bis %s wird vollständig gelöscht.",
                            "La période du %s au %s sera entièrement supprimée."),
                            fmt(block[0]), fmt(block[1])))
                    .setPositiveButton(tr("Удалить", "Delete", "Löschen", "Supprimer"), (d, w) -> {
                        for (LocalDate x = block[0]; !x.isAfter(block[1]); x = x.plusDays(1)) {
                            marked.remove(x);
                        }
                        saveData();
                        refresh();
                    })
                    .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), null)
                    .show();
            refresh();
            return;
        }
        pendingStart = date;
        refresh();
    }

    private void onDayLongPress(LocalDate date) {
        selected = date;
        if (date.equals(pendingStart)) {
            pendingStart = null;
            refresh();
            Toast.makeText(this, tr("Выбор первого дня отменён", "First-day selection cancelled",
                        "Auswahl des ersten Tages abgebrochen", "Sélection du premier jour annulée"),
                        Toast.LENGTH_SHORT).show();
            return;
        }
        editNote(date);
    }

    private void editNote(LocalDate date) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint(tr("Короткая заметка", "Short note", "Kurze Notiz", "Note courte"));
        String existing = notes.get(date);
        if (existing != null) input.setText(existing);
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(this)
                .setTitle(tr("Заметка: ", "Note: ", "Notiz: ", "Note : ") + fmt(date))
                .setView(input)
                .setPositiveButton(tr("Сохранить", "Save", "Speichern", "Enregistrer"), (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) notes.remove(date); else notes.put(date, text);
                    saveData();
                    refresh();
                })
                .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), null)
                .show();
    }

    // ---------- Settings tab (full page, same style as Home/Calendar) ----------
    private ScrollView buildSettingsScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(CAL_BG);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(18), dp(16), dp(28));
        scroll.addView(body);

        TextView heading = new TextView(this);
        heading.setText(tr("Настройки", "Settings", "Einstellungen", "Paramètres"));
        heading.setTextColor(INK);
        heading.setTextSize(28);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(dp(4), 0, dp(4), dp(14));
        body.addView(heading);

        // Appearance card
        LinearLayout themeCard = settingsCard(body);
        settingsCardTitle(themeCard, tr("Оформление", "Appearance", "Erscheinungsbild", "Apparence"));
        settingsRow(themeCard, "◐",
                tr("Тема", "Theme", "Design", "Thème"),
                tr("Светлая, тёмная или системная", "Light, dark or system",
                        "Hell, dunkel oder System", "Clair, sombre ou système"),
                themeName(themeMode) + "  ›", v -> showThemePicker());

        // Language card
        LinearLayout langCard = settingsCard(body);
        settingsCardTitle(langCard, tr("Язык", "Language", "Sprache", "Langue"));
        settingsRow(langCard, "Aa",
                tr("Язык", "Language", "Sprache", "Langue"),
                tr("Язык интерфейса", "Interface language", "Sprache der Oberfläche",
                        "Langue de l'interface"),
                LANG_NAMES[lang] + "  ›", v -> showLanguagePicker());

        // Backup card
        LinearLayout backupCard = settingsCard(body);
        settingsCardTitle(backupCard, tr("Резервная копия", "Backup", "Sicherung", "Sauvegarde"));
        settingsRow(backupCard, "⇪",
                tr("Экспорт копии (в Google Drive и др.)", "Export backup (Google Drive etc.)",
                        "Sicherung exportieren (Google Drive u. a.)",
                        "Exporter la sauvegarde (Google Drive, etc.)"),
                tr("Сохранить копию отметок и заметок в файл",
                        "Save a copy of your marks and notes to a file",
                        "Eine Kopie der Markierungen und Notizen in einer Datei speichern",
                        "Enregistrer une copie des marques et des notes dans un fichier"),
                "›", v -> startExport());
        settingsDivider(backupCard);
        settingsRow(backupCard, "⇩",
                tr("Импорт копии", "Import backup", "Sicherung importieren",
                        "Importer une sauvegarde"),
                tr("Восстановить отметки и заметки из файла копии",
                        "Restore marks and notes from a backup file",
                        "Markierungen und Notizen aus einer Sicherungsdatei wiederherstellen",
                        "Restaurer les marques et les notes depuis un fichier de sauvegarde"),
                "›", v -> startImport());

        // Support card (hidden in store builds)
        if (SUPPORT_URL != null && !SUPPORT_URL.isEmpty()) {
        LinearLayout supportCard = settingsCard(body);
        settingsCardTitle(supportCard, tr("Поддержать автора", "Support the author",
                "Autor unterstützen", "Soutenir l'auteur"));
        TextView supportText = new TextView(this);
        supportText.setText(tr(
                "Понравилось приложение? Угостите автора чашкой кофе",
                "Enjoying the app? Treat the author to a cup of coffee",
                "Gefällt Ihnen die App? Laden Sie den Autor auf einen Kaffee ein",
                "L'application vous plaît ? Offrez un café à l'auteur"));
        supportText.setTextColor(INK);
        supportText.setTextSize(16);
        supportText.setPadding(dp(16), dp(2), dp(16), dp(12));
        supportCard.addView(supportText);
        TextView coffeeBtn = new TextView(this);
        coffeeBtn.setText("♡  " + tr("Угостить кофе", "Treat to a coffee",
                "Auf einen Kaffee einladen", "Offrir un café"));
        coffeeBtn.setTextColor(Color.WHITE);
        coffeeBtn.setTextSize(17);
        coffeeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        coffeeBtn.setGravity(Gravity.CENTER);
        coffeeBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        coffeeBtn.setBackground(roundedBg(SEGMENT_ACTIVE, 0, dp(24)));
        LinearLayout.LayoutParams coffeeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        coffeeLp.setMargins(dp(16), 0, dp(16), dp(16));
        coffeeBtn.setLayoutParams(coffeeLp);
        coffeeBtn.setOnClickListener(v -> onSupport());
        supportCard.addView(coffeeBtn);
        }

        // About card
        LinearLayout aboutCard = settingsCard(body);
        settingsCardTitle(aboutCard, tr("О приложении", "About", "Über die App", "À propos"));
        TextView aboutText = new TextView(this);
        aboutText.setText(tr("Женский календарь", "Woman Calendar", "Frauenkalender",
                        "Calendrier féminin") + "  •  1.6.9\n" + tr(
                "Данные остаются на вашем телефоне. Без рекламы, аккаунтов и интернета.",
                "Data stays on your phone. No ads, no accounts, no internet.",
                "Daten bleiben auf Ihrem Telefon. Keine Werbung, keine Konten, kein Internet.",
                "Les données restent sur votre téléphone. Sans publicité, sans compte, sans internet."));
        aboutText.setTextColor(GREY);
        aboutText.setTextSize(15);
        aboutText.setPadding(dp(16), dp(2), dp(16), dp(16));
        aboutCard.addView(aboutText);

        return scroll;
    }

    private LinearLayout settingsCard(LinearLayout body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBg(CARD, darkTheme ? CELL_BORDER : 0, dp(22)));
        card.setElevation(dp(2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(16));
        card.setLayoutParams(lp);
        card.setPadding(0, dp(14), 0, dp(6));
        body.addView(card);
        return card;
    }

    private void settingsCardTitle(LinearLayout card, String text) {
        TextView t = new TextView(this);
        t.setText(text.toUpperCase(Locale.ROOT));
        t.setTextColor(CYCLE_NUM);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.08f);
        t.setPadding(dp(16), 0, dp(16), dp(8));
        card.addView(t);
    }

    private void settingsRow(LinearLayout card, String icon, String title,
                             String subtitle, String trailing,
                             View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextColor(SEGMENT_ACTIVE);
        iconView.setTextSize(20);
        iconView.setTypeface(Typeface.DEFAULT_BOLD);
        iconView.setGravity(Gravity.CENTER);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setShape(GradientDrawable.OVAL);
        iconBg.setColor(ICON_BG);
        iconView.setBackground(iconBg);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        iconLp.setMargins(0, 0, dp(14), 0);
        iconView.setLayoutParams(iconLp);
        row.addView(iconView);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(INK);
        titleView.setTextSize(17);
        texts.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(this);
            subView.setText(subtitle);
            subView.setTextColor(GREY);
            subView.setTextSize(14);
            subView.setPadding(0, dp(2), 0, 0);
            texts.addView(subView);
        }
        row.addView(texts);
        TextView trailingView = new TextView(this);
        trailingView.setText(trailing);
        trailingView.setTextColor(GREY);
        trailingView.setTextSize(16);
        row.addView(trailingView);
        row.setOnClickListener(listener);
        card.addView(row);
    }

    private void settingsDivider(LinearLayout card) {
        View divider = new View(this);
        divider.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(dp(74), 0, dp(16), 0);
        divider.setLayoutParams(lp);
        card.addView(divider);
    }

    private void onSupport() {
        if (SUPPORT_URL == null || SUPPORT_URL.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(tr("Поддержать автора", "Support the author",
                            "Autor unterstützen", "Soutenir l'auteur"))
                    .setMessage(tr(
                            "Ссылка скоро появится. Спасибо, что хотите поддержать приложение!",
                            "The link will appear soon. Thank you for wanting to support the app!",
                            "Der Link erscheint bald. Vielen Dank, dass Sie die App unterstützen möchten!",
                            "Le lien apparaîtra bientôt. Merci de vouloir soutenir l'application !"))
                    .setPositiveButton(tr("Понятно", "OK", "OK", "OK"), null)
                    .show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_URL)));
        } catch (Exception e) {
            Toast.makeText(this, tr("Не удалось открыть ссылку", "Could not open the link",
                    "Link konnte nicht geöffnet werden", "Impossible d'ouvrir le lien"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showLanguagePicker() {
        new AlertDialog.Builder(this)
                .setTitle(tr("Язык", "Language", "Sprache", "Langue"))
                .setSingleChoiceItems(LANG_NAMES, lang, (d, which) -> {
                    d.dismiss();
                    setLanguage(which);
                })
                .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), null)
                .show();
    }

    // ---------- Storage (data.json format unchanged since 1.0) ----------
    private File dataFile() { return new File(getFilesDir(), "data.json"); }

    private JSONObject toJson() throws Exception {
        JSONObject root = new JSONObject();
        root.put("app", "woman-calendar");
        root.put("schema", 1);
        root.put("exportedAt", java.time.Instant.now().toString());
        JSONArray days = new JSONArray();
        for (LocalDate d : marked) days.put(d.toString());
        root.put("markedDays", days);
        JSONObject notesObj = new JSONObject();
        for (java.util.Map.Entry<LocalDate, String> e : notes.entrySet()) {
            notesObj.put(e.getKey().toString(), e.getValue());
        }
        root.put("notes", notesObj);
        return root;
    }

    private void applyJson(JSONObject root, boolean merge) throws Exception {
        JSONArray days = root.getJSONArray("markedDays");
        TreeSet<LocalDate> newMarked = new TreeSet<>();
        for (int i = 0; i < days.length(); i++) {
            newMarked.add(LocalDate.parse(days.getString(i)));
        }
        TreeMap<LocalDate, String> newNotes = new TreeMap<>();
        JSONObject notesObj = root.optJSONObject("notes");
        if (notesObj != null) {
            JSONArray keys = notesObj.names();
            if (keys != null) {
                for (int i = 0; i < keys.length(); i++) {
                    String k = keys.getString(i);
                    newNotes.put(LocalDate.parse(k), notesObj.getString(k));
                }
            }
        }
        if (!merge) { marked.clear(); notes.clear(); }
        marked.addAll(newMarked);
        notes.putAll(newNotes);
        pendingStart = null;
    }

    private void loadData() {
        File f = dataFile();
        if (!f.exists()) return;
        try (FileInputStream in = new FileInputStream(f)) {
            applyJson(new JSONObject(readAll(in)), false);
        } catch (Exception e) {
            Toast.makeText(this, tr("Не удалось прочитать сохранённые данные",
                        "Could not read saved data", "Gespeicherte Daten konnten nicht gelesen werden",
                        "Impossible de lire les données enregistrées"), Toast.LENGTH_LONG).show();
        }
    }

    private void saveData() {
        try (FileOutputStream out = new FileOutputStream(dataFile())) {
            out.write(toJson().toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            Toast.makeText(this, tr("Ошибка сохранения", "Save error", "Speicherfehler",
                        "Erreur d'enregistrement"), Toast.LENGTH_LONG).show();
        }
    }

    private String readAll(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    // ---------- Backup export / import (Storage Access Framework) ----------
    private void startExport() {
        String name = "woman-calendar-backup-" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".json";
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, name);
        try {
            startActivityForResult(intent, REQ_EXPORT);
        } catch (Exception e) {
            Toast.makeText(this, tr("Нет приложения для сохранения файла",
                        "No app available to save the file", "Keine App zum Speichern der Datei",
                        "Aucune application pour enregistrer le fichier"), Toast.LENGTH_LONG).show();
        }
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Exception e) {
            Toast.makeText(this, tr("Нет приложения для выбора файла",
                        "No app available to choose a file", "Keine App zur Dateiauswahl",
                        "Aucune application pour choisir un fichier"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new Exception("no stream");
                out.write(toJson().toString(2).getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, tr("Копия сохранена", "Backup saved", "Sicherung gespeichert",
                        "Sauvegarde enregistrée"), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, tr("Не удалось сохранить копию", "Could not save the backup",
                        "Sicherung konnte nicht gespeichert werden",
                        "Impossible d'enregistrer la sauvegarde"), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQ_IMPORT) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new Exception("no stream");
                JSONObject parsed = new JSONObject(readAll(in));
                if (!parsed.has("markedDays")) throw new Exception("bad format");
                JSONArray days = parsed.getJSONArray("markedDays");
                for (int i = 0; i < days.length(); i++) LocalDate.parse(days.getString(i));
                int count = days.length();
                new AlertDialog.Builder(this)
                        .setTitle(tr("Импорт копии", "Import backup", "Sicherung importieren", "Importer une sauvegarde"))
                        .setMessage(String.format(Locale.ROOT, tr("В файле отмечено дней: %d. Объединить с текущими данными или заменить их полностью?",
                                "The file contains %d marked days. Merge with current data or replace it completely?",
                                "Die Datei enthält %d markierte Tage. Mit den aktuellen Daten zusammenführen oder sie vollständig ersetzen?",
                                "Le fichier contient %d jours marqués. Fusionner avec les données actuelles ou les remplacer entièrement ?"),
                                count))
                        .setPositiveButton(tr("Объединить", "Merge", "Zusammenführen", "Fusionner"), (d, w) -> importJson(parsed, true))
                        .setNeutralButton(tr("Заменить всё", "Replace all", "Alles ersetzen", "Tout remplacer"), (d, w) -> importJson(parsed, false))
                        .setNegativeButton(tr("Отмена", "Cancel", "Abbrechen", "Annuler"), null)
                        .show();
            } catch (Exception e) {
                Toast.makeText(this, tr("Это не файл копии календаря", "This is not a calendar backup file",
                        "Dies ist keine Kalender-Sicherungsdatei",
                        "Ce n'est pas un fichier de sauvegarde du calendrier"), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void importJson(JSONObject parsed, boolean merge) {
        try {
            applyJson(parsed, merge);
            saveData();
            refresh();
            Toast.makeText(this, merge
                            ? tr("Данные объединены", "Data merged", "Daten zusammengeführt", "Données fusionnées")
                            : tr("Данные заменены", "Data replaced", "Daten ersetzt", "Données remplacées"),
                    Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, tr("Ошибка импорта", "Import error", "Importfehler",
                        "Erreur d'importation"), Toast.LENGTH_LONG).show();
        }
    }
}
