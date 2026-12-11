package com.ya.womancalendar;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Pure date/cycle calculations. No Android dependencies, unit-testable on JVM. */
public final class CycleLogic {
    private CycleLogic() {}

    /** Starts of periods: marked days whose previous day is not marked. Sorted ascending. */
    public static List<LocalDate> periodStarts(Set<LocalDate> marked) {
        List<LocalDate> starts = new ArrayList<>();
        for (LocalDate d : new TreeSet<>(marked)) {
            if (!marked.contains(d.minusDays(1))) starts.add(d);
        }
        return starts;
    }

    /** Lengths (in days) of each contiguous marked run. */
    public static List<Integer> periodLengths(Set<LocalDate> marked) {
        List<Integer> lengths = new ArrayList<>();
        for (LocalDate start : periodStarts(marked)) {
            int len = 0;
            LocalDate d = start;
            while (marked.contains(d)) { len++; d = d.plusDays(1); }
            lengths.add(len);
        }
        return lengths;
    }

    /** Gaps between consecutive period starts (cycle lengths), sane range 15..60 only. */
    public static List<Long> cycleLengths(Set<LocalDate> marked) {
        List<LocalDate> starts = periodStarts(marked);
        List<Long> cycles = new ArrayList<>();
        for (int i = 1; i < starts.size(); i++) {
            long gap = ChronoUnit.DAYS.between(starts.get(i - 1), starts.get(i));
            if (gap >= 15 && gap <= 60) cycles.add(gap);
        }
        return cycles;
    }

    /** Average of last up-to-6 values, rounded; -1 if empty. */
    static long averageRecent(List<? extends Number> values) {
        if (values.isEmpty()) return -1;
        int from = Math.max(0, values.size() - 6);
        double sum = 0; int n = 0;
        for (int i = from; i < values.size(); i++) { sum += values.get(i).doubleValue(); n++; }
        return Math.round(sum / n);
    }

    public static long averageCycle(Set<LocalDate> marked) {
        return averageRecent(cycleLengths(marked));
    }

    public static long averagePeriod(Set<LocalDate> marked) {
        return averageRecent(periodLengths(marked));
    }

    public static LocalDate lastPeriodStart(Set<LocalDate> marked) {
        List<LocalDate> starts = periodStarts(marked);
        return starts.isEmpty() ? null : starts.get(starts.size() - 1);
    }

    /** Expected next period start = last start + average cycle; null if not enough data. */
    public static LocalDate expectedNextStart(Set<LocalDate> marked) {
        LocalDate last = lastPeriodStart(marked);
        long avg = averageCycle(marked);
        if (last == null || avg <= 0) return null;
        return last.plusDays(avg);
    }

    /** Cycle day for a date: days since the most recent period start on/before it, +1. -1 if none. */
    public static long cycleDay(Set<LocalDate> marked, LocalDate date) {
        LocalDate best = null;
        for (LocalDate s : periodStarts(marked)) {
            if (!s.isAfter(date)) best = s; else break;
        }
        if (best == null) return -1;
        return ChronoUnit.DAYS.between(best, date) + 1;
    }

    /** Predicted period days: expected start .. +average period length (default 5). */
    public static Set<LocalDate> predictedDays(Set<LocalDate> marked) {
        Set<LocalDate> out = new TreeSet<>();
        LocalDate next = expectedNextStart(marked);
        if (next == null) return out;
        long len = averagePeriod(marked);
        if (len <= 0) len = 5;
        for (long i = 0; i < len; i++) out.add(next.plusDays(i));
        return out;
    }

    /** Contiguous marked blocks as [start, end] pairs, sorted ascending. */
    public static List<LocalDate[]> periodBlocks(Set<LocalDate> marked) {
        List<LocalDate[]> blocks = new ArrayList<>();
        for (LocalDate start : periodStarts(marked)) {
            LocalDate end = start;
            while (marked.contains(end.plusDays(1))) end = end.plusDays(1);
            blocks.add(new LocalDate[]{start, end});
        }
        return blocks;
    }

    /** The marked block containing date as [start, end], or null. */
    public static LocalDate[] blockContaining(Set<LocalDate> marked, LocalDate date) {
        if (!marked.contains(date)) return null;
        LocalDate start = date;
        while (marked.contains(start.minusDays(1))) start = start.minusDays(1);
        LocalDate end = date;
        while (marked.contains(end.plusDays(1))) end = end.plusDays(1);
        return new LocalDate[]{start, end};
    }

    public static boolean isPeriodStart(Set<LocalDate> marked, LocalDate date) {
        return marked.contains(date) && !marked.contains(date.minusDays(1));
    }

    /** New set with every day from start to end (inclusive) added; order of args does not matter. */
    public static TreeSet<LocalDate> withRange(Set<LocalDate> marked, LocalDate a, LocalDate b) {
        TreeSet<LocalDate> out = new TreeSet<>(marked);
        LocalDate from = a.isBefore(b) ? a : b;
        LocalDate to = a.isBefore(b) ? b : a;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) out.add(d);
        return out;
    }

    /** Forecast period starts: expected next start, then every average cycle, up to {@code upTo}. */
    public static List<LocalDate> forecastStarts(Set<LocalDate> marked, LocalDate upTo) {
        List<LocalDate> starts = new ArrayList<>();
        LocalDate next = expectedNextStart(marked);
        long avg = averageCycle(marked);
        if (next == null || avg <= 0) return starts;
        for (int i = 0; i < 480 && !next.isAfter(upTo); i++) {
            starts.add(next);
            next = next.plusDays(avg);
        }
        return starts;
    }

    /** Forecast (hatched) days intersecting [from, to]; may include already-marked days. */
    public static Set<LocalDate> predictedDays(Set<LocalDate> marked, LocalDate from, LocalDate to) {
        Set<LocalDate> out = new TreeSet<>();
        long len = averagePeriod(marked);
        if (len <= 0) len = 5;
        for (LocalDate start : forecastStarts(marked, to)) {
            for (long i = 0; i < len; i++) {
                LocalDate d = start.plusDays(i);
                if (!d.isBefore(from) && !d.isAfter(to)) out.add(d);
            }
        }
        return out;
    }

    /**
     * Cycle day shown in parentheses: 1 on a period start (actual or forecast),
     * then counting up until the next actual/forecast start. -1 before the first
     * known actual start.
     */
    public static long cycleDayDisplay(Set<LocalDate> marked, LocalDate date) {
        LocalDate best = null;
        for (LocalDate s : periodStarts(marked)) {
            if (!s.isAfter(date)) best = s; else break;
        }
        if (best == null) return -1;
        for (LocalDate s : forecastStarts(marked, date)) {
            if (!s.isAfter(date) && s.isAfter(best)) best = s;
        }
        return ChronoUnit.DAYS.between(best, date) + 1;
    }

    /**
     * Next forecast start relevant for the info bar: the forecast block containing
     * today if any, otherwise the first forecast start after today. Null if no forecast.
     */
    public static LocalDate nextForecastStart(Set<LocalDate> marked, LocalDate today) {
        long len = averagePeriod(marked);
        if (len <= 0) len = 5;
        // Look far enough ahead to always find one when a forecast exists.
        LocalDate expected = expectedNextStart(marked);
        if (expected == null) return null;
        LocalDate upTo = today.plusYears(2);
        if (expected.isAfter(upTo)) upTo = expected.plusYears(1);
        for (LocalDate s : forecastStarts(marked, upTo)) {
            if (!today.isBefore(s) && today.isBefore(s.plusDays(len))) return s;
            if (s.isAfter(today)) return s;
        }
        return null;
    }

    /** Start of the cycle (actual or forecast) containing date, or null before first actual start. */
    public static LocalDate displayCycleStart(Set<LocalDate> marked, LocalDate date) {
        LocalDate best = null;
        for (LocalDate st : periodStarts(marked)) {
            if (!st.isAfter(date)) best = st; else break;
        }
        if (best == null) return null;
        for (LocalDate st : forecastStarts(marked, date)) {
            if (!st.isAfter(date) && st.isAfter(best)) best = st;
        }
        return best;
    }

    /**
     * Ordinary dots in the home ring: exactly the average cycle length
     * (fallback 28), extended if today is beyond it (overdue, no forecast).
     * Period days among them are red, the rest grey.
     */
    public static int ringCycleDots(Set<LocalDate> marked, LocalDate today) {
        long avg = averageCycle(marked);
        int len = avg > 0 ? (int) avg : 28;
        long cd = cycleDayDisplay(marked, today);
        if (cd > len) len = (int) cd;
        return len;
    }

    /**
     * Hatched dots appended after the cycle dots: the presumed first days of
     * the next period, i.e. the average period length. Zero when there is no
     * forecast yet (not enough data for an average cycle).
     */
    public static int ringForecastDots(Set<LocalDate> marked) {
        if (expectedNextStart(marked) == null) return 0;
        long len = averagePeriod(marked);
        return len > 0 ? (int) len : 5;
    }

    /** Total dots in the home ring: cycle dots + appended forecast dots. */
    public static int ringLength(Set<LocalDate> marked, LocalDate today) {
        return ringCycleDots(marked, today) + ringForecastDots(marked);
    }
}
