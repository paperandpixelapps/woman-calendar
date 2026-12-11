package com.ya.womancalendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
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

    // Palette sampled in spirit from the reference screenshot (own drawing, no assets).
    private static final int HEADER_BG = Color.parseColor("#F9E3EA");
    private static final int BAND = Color.parseColor("#EE8CA6");
    private static final int SEGMENT_ACTIVE = Color.parseColor("#E75480");
    private static final int CAL_BG = Color.parseColor("#F5C6D3");
    private static final int FLOWER = Color.parseColor("#EFA9BE");
    private static final int FIRST_DAY = Color.parseColor("#E85D4D");
    private static final int PERIOD_DAY = Color.parseColor("#F2A18E");
    private static final int HATCH = Color.parseColor("#D96A5F");
    private static final int CYCLE_NUM = Color.parseColor("#C2436B");
    private static final int INFO_BG = Color.parseColor("#F0A6BB");
    private static final int NAV_BG = Color.parseColor("#FDEEF2");
    private static final int INK = Color.parseColor("#2B2B2B");
    private static final int GREY = Color.parseColor("#8A7A80");

    // Languages: 0 = Russian, 1 = English, 2 = German, 3 = French.
    private static final String[] LANG_CODES = {"ru", "en", "de", "fr"};
    private static final String[] LANG_NAMES = {"Русский", "English", "Deutsch", "Français"};
    private int lang = 1;

    private String tr(String ru, String en, String de, String fr) {
        switch (lang) {
            case 0: return ru;
            case 2: return de;
            case 3: return fr;
            default: return en;
        }
    }

    private static final String[][] MONTHS = {
            {"Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"},
            {"January","February","March","April","May","June","July","August","September","October","November","December"},
            {"Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"},
            {"Janvier","Février","Mars","Avril","Mai","Juin","Juillet","Août","Septembre","Octobre","Novembre","Décembre"}};
    private static final String[][] MONTHS_GEN = {
            {"января","февраля","марта","апреля","мая","июня","июля","августа","сентября","октября","ноября","декабря"},
            {"January","February","March","April","May","June","July","August","September","October","November","December"},
            {"Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"},
            {"janvier","février","mars","avril","mai","juin","juillet","août","septembre","octobre","novembre","décembre"}};
    private static final String[][] WEEKDAYS = {
            {"Пн","Вт","Ср","Чт","Пт","Сб","Вс"},
            {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"},
            {"Mo","Di","Mi","Do","Fr","Sa","So"},
            {"lun.","mar.","mer.","jeu.","ven.","sam.","dim."}};
    private static final String[][] WEEKDAYS_FULL = {
            {"понедельник","вторник","среда","четверг","пятница","суббота","воскресенье"},
            {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"},
            {"Montag","Dienstag","Mittwoch","Donnerstag","Freitag","Samstag","Sonntag"},
            {"lundi","mardi","mercredi","jeudi","vendredi","samedi","dimanche"}};
    private static final String[][] MONTHS_ABBR = {
            {"янв.","фев.","мар.","апр.","мая","июн.","июл.","авг.","сен.","окт.","ноя.","дек."},
            {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"},
            {"Jan.","Feb.","März","Apr.","Mai","Juni","Juli","Aug.","Sep.","Okt.","Nov.","Dez."},
            {"janv.","févr.","mars","avr.","mai","juin","juil.","août","sept.","oct.","nov.","déc."}};

    private final TreeSet<LocalDate> marked = new TreeSet<>();
    private final TreeMap<LocalDate, String> notes = new TreeMap<>();
    private LocalDate selected = LocalDate.now();
    private LocalDate pendingStart = null;
    private boolean yearsMode = false;

    // Precomputed for drawing
    private Set<LocalDate> predicted = new TreeSet<>();
    private List<LocalDate> combinedStarts = new ArrayList<>();
    private LocalDate firstActualStart = null;

    private int currentTab = 1; // 0 = Home, 1 = Calendar; opens on calendar
    private LinearLayout calendarScreen;
    private ScrollView homeScreen;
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
        loadData();
        getWindow().setStatusBarColor(HEADER_BG);
        buildUi();
        refresh();
        calendarView.post(() -> calendarView.scrollToToday(false));
    }

    private void loadLanguage() {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        String saved = prefs.getString("language", null);
        if (saved != null) {
            for (int i = 0; i < LANG_CODES.length; i++) {
                if (LANG_CODES[i].equals(saved)) { lang = i; return; }
            }
        }
        String sys = Locale.getDefault().getLanguage();
        lang = 1; // English fallback
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(sys)) { lang = i; break; }
        }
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
        todayBtn.setBackground(roundedBg(Color.WHITE, BAND, dp(20)));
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

        // Pink band: segmented Years | Months, then weekday row
        LinearLayout band = new LinearLayout(this);
        band.setOrientation(LinearLayout.VERTICAL);
        band.setBackgroundColor(BAND);
        band.setPadding(dp(10), dp(10), dp(10), dp(6));

        LinearLayout segment = new LinearLayout(this);
        segment.setOrientation(LinearLayout.HORIZONTAL);
        segment.setBackground(roundedBg(Color.WHITE, 0, dp(8)));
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
        nav.addView(navItem("⚙", tr("Настройки", "Settings", "Einstellungen", "Paramètres"), v -> showSettings()));
        root.addView(nav);

        setContentView(root);
        setYearsMode(yearsMode);
        showTab(currentTab);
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
        scroll.setBackgroundColor(Color.WHITE);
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
        noteBar.setBackground(roundedBg(Color.parseColor("#FDE7EE"), 0, dp(26)));
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteLp.setMargins(dp(14), dp(6), dp(14), dp(6));
        noteBar.setLayoutParams(noteLp);
        noteBar.setPadding(dp(18), dp(10), dp(10), dp(10));
        homeNoteText = new TextView(this);
        homeNoteText.setTextSize(17);
        homeNoteText.setMaxLines(2);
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
                sb.append(tr(". Ожидаемое начало: ", ". Expected start: ", ". Erwarteter Beginn: ", ". Début prévu : "))
                  .append(fmt(next))
                  .append(tr(" (приблизительно)", " (approximate)", " (ungefähr)", " (environ)"));
            } else if (next != null) {
                sb.append(tr("По прогнозу начало: ", "Forecast start: ", "Prognostizierter Beginn: ", "Début prévu : "))
                  .append(fmt(next))
                  .append(tr(" (приблизительно)", " (approximate)", " (ungefähr)", " (environ)"));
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
            paint.setColor(Color.parseColor("#BDBDBD"));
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
                    paint.setColor(Color.WHITE);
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
                    paint.setColor(Color.parseColor("#E8A0A8"));
                    canvas.drawCircle(x, y, dotR, paint);
                } else {
                    // Ordinary cycle day (past or future): grey dot.
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(Color.parseColor("#BDBDBD"));
                    canvas.drawCircle(x, y, dotR, paint);
                }
                if (isTodayDot) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dpf(2.5f));
                    paint.setColor(Color.parseColor("#757575"));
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
                    paint.setColor(Color.parseColor("#BDBDBD"));
                    canvas.drawPath(tri, paint);
                }
            }

            // Center: cycle-day label + big number
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(Color.parseColor("#9E9E9E"));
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
                card.setBackground(roundedBg(Color.WHITE, isCurrent ? Color.BLACK : 0, dp(14)));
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
            case 2: return d.getDayOfMonth() + ". " + month + " " + d.getYear();
            default: return d.getDayOfMonth() + " " + month + " " + d.getYear();
        }
    }

    private String homeDateText(LocalDate d) {
        String weekday = WEEKDAYS_FULL[lang][d.getDayOfWeek().getValue() - 1];
        String month = MONTHS_ABBR[lang][d.getMonthValue() - 1];
        switch (lang) {
            case 1: return weekday + ", " + month + " " + d.getDayOfMonth() + ", " + d.getYear();
            case 2: return weekday + ", " + d.getDayOfMonth() + ". " + month + " " + d.getYear();
            case 3: return weekday + " " + d.getDayOfMonth() + " " + month + " " + d.getYear();
            default: return weekday + " " + d.getDayOfMonth() + " " + month + " " + d.getYear();
        }
    }

    private String cycleDayPhrase(long cd) {
        switch (lang) {
            case 0: return cd + "-й день цикла";
            case 2: return "Zyklustag " + cd;
            case 3: return "jour " + cd + " du cycle";
            default: return "cycle day " + cd;
        }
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
                sb.append(tr(". Ожидаемое начало: ", ". Expected start: ", ". Erwarteter Beginn: ", ". Début prévu : "))
                  .append(fmt(next));
            } else {
                sb.append(tr("По прогнозу начало: ", "Forecast start: ", "Prognostizierter Beginn: ", "Début prévu : "))
                  .append(fmt(next));
            }
            long cd = cycleDayFor(selected);
            sb.append("\n").append(fmt(selected));
            if (cd > 0) sb.append(" — ").append(cycleDayPhrase(cd));
            String note = notes.get(selected);
            if (note != null && !note.isEmpty()) sb.append(" • ").append(note);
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
            paint.setAlpha(110);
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

            paint.setStyle(Paint.Style.FILL);
            if (isPending || isFirst) paint.setColor(FIRST_DAY);
            else if (isMarked) paint.setColor(PERIOD_DAY);
            else paint.setColor(Color.WHITE);
            canvas.drawPath(path, paint);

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
                paint.setColor(Color.BLACK);
                canvas.drawPath(path, paint);
            }

            // Day number top-left bold, cycle day in pink parentheses.
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextSize(dpf(18));
            textPaint.setColor(INK);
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
                textPaint.setTextSize(dpf(15));
                textPaint.setColor(Color.parseColor("#8E44AD"));
                textPaint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText("❀", x + cellW() - dpf(5), y + cellH() - dpf(6), textPaint);
            }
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
                            .setTitle(tr("Отметить " + len + " дней?", "Mark " + len + " days?",
                                    len + " Tage markieren?", "Marquer " + len + " jours ?"))
                            .setMessage(tr("С " + fmt(start) + " по " + fmt(date) + " — это длинный период. Отметить все эти дни?",
                                    "From " + fmt(start) + " to " + fmt(date) + " is a long period. Mark all these days?",
                                    "Von " + fmt(start) + " bis " + fmt(date) + " ist eine lange Periode. Alle diese Tage markieren?",
                                    "Du " + fmt(start) + " au " + fmt(date) + ", c'est une longue période. Marquer tous ces jours ?"))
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
                    .setMessage(tr("Период с " + fmt(block[0]) + " по " + fmt(block[1]) + " будет удалён целиком.",
                            "The period from " + fmt(block[0]) + " to " + fmt(block[1]) + " will be deleted entirely.",
                            "Die Periode von " + fmt(block[0]) + " bis " + fmt(block[1]) + " wird vollständig gelöscht.",
                            "La période du " + fmt(block[0]) + " au " + fmt(block[1]) + " sera entièrement supprimée."))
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

    private void showSettings() {
        String[] items = {
                tr("Экспорт копии (в Google Drive и др.)", "Export backup (Google Drive etc.)",
                        "Sicherung exportieren (Google Drive u. a.)", "Exporter la sauvegarde (Google Drive, etc.)"),
                tr("Импорт копии", "Import backup", "Sicherung importieren", "Importer une sauvegarde"),
                tr("Заметка к выбранному дню", "Note for selected day",
                        "Notiz zum ausgewählten Tag", "Note du jour sélectionné"),
                tr("Язык", "Language", "Sprache", "Langue") + ": " + LANG_NAMES[lang],
                tr("О приложении", "About", "Über die App", "À propos")};
        new AlertDialog.Builder(this)
                .setTitle(tr("Настройки", "Settings", "Einstellungen", "Paramètres"))
                .setItems(items, (d, which) -> {
                    if (which == 0) startExport();
                    else if (which == 1) startImport();
                    else if (which == 2) editNote(selected);
                    else if (which == 3) showLanguagePicker();
                    else new AlertDialog.Builder(this)
                            .setTitle(tr("Женский календарь", "Woman Calendar",
                                    "Frauenkalender", "Calendrier féminin"))
                            .setMessage(tr(
                                    "Версия 1.5. Данные хранятся только на телефоне и в резервной копии Google, если она включена. Без рекламы, аккаунтов и интернета.",
                                    "Version 1.5. Data is stored only on the phone and in the Google backup if it is enabled. No ads, no accounts, no internet.",
                                    "Version 1.5. Daten werden nur auf dem Telefon und in der Google-Sicherung gespeichert, falls diese aktiviert ist. Keine Werbung, keine Konten, kein Internet.",
                                    "Version 1.5. Les données sont conservées uniquement sur le téléphone et dans la sauvegarde Google si elle est activée. Sans publicité, sans compte, sans internet."))
                            .setPositiveButton(tr("Понятно", "OK", "OK", "OK"), null)
                            .show();
                })
                .show();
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
                        .setMessage(tr("В файле отмечено дней: " + count + ". Объединить с текущими данными или заменить их полностью?",
                                "The file contains " + count + " marked days. Merge with current data or replace it completely?",
                                "Die Datei enthält " + count + " markierte Tage. Mit den aktuellen Daten zusammenführen oder sie vollständig ersetzen?",
                                "Le fichier contient " + count + " jours marqués. Fusionner avec les données actuelles ou les remplacer entièrement ?"))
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
