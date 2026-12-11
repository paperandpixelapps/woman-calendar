import com.ya.womancalendar.CycleLogic;
import java.time.LocalDate;
import java.util.*;

public class CycleLogicTest {
    static int passed = 0, failed = 0;
    static void check(String name, Object actual, Object expected) {
        if (Objects.equals(actual, expected)) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name + ": got " + actual + " want " + expected); }
    }
    static TreeSet<LocalDate> days(String... iso) {
        TreeSet<LocalDate> s = new TreeSet<>();
        for (String d : iso) s.add(LocalDate.parse(d));
        return s;
    }
    public static void main(String[] args) {
        // Two periods: Jan 1-5, Jan 29-Feb 2 (cycle 28, lengths 5,5)
        TreeSet<LocalDate> m = days("2026-01-01","2026-01-02","2026-01-03","2026-01-04","2026-01-05",
                "2026-01-29","2026-01-30","2026-01-31","2026-02-01","2026-02-02");
        check("starts", CycleLogic.periodStarts(m).toString(), "[2026-01-01, 2026-01-29]");
        check("avgCycle", CycleLogic.averageCycle(m), 28L);
        check("avgPeriod", CycleLogic.averagePeriod(m), 5L);
        check("lastStart", CycleLogic.lastPeriodStart(m), LocalDate.parse("2026-01-29"));
        check("next", CycleLogic.expectedNextStart(m), LocalDate.parse("2026-02-26"));
        check("cycleDay Jan29", CycleLogic.cycleDay(m, LocalDate.parse("2026-01-29")), 1L);
        check("cycleDay Feb10", CycleLogic.cycleDay(m, LocalDate.parse("2026-02-10")), 13L);
        check("predicted size", CycleLogic.predictedDays(m).size(), 5);
        check("predicted first", CycleLogic.predictedDays(m).iterator().next(), LocalDate.parse("2026-02-26"));

        // Empty / single period
        check("empty avgCycle", CycleLogic.averageCycle(days()), -1L);
        check("empty next", CycleLogic.expectedNextStart(days()), null);
        check("single next null", CycleLogic.expectedNextStart(days("2026-03-01","2026-03-02")), null);
        check("cycleDay before any", CycleLogic.cycleDay(m, LocalDate.parse("2025-12-31")), -1L);

        // Gap month (missed marking) excluded from average: starts Jan1, Jan29, Apr30
        TreeSet<LocalDate> gap = days("2026-01-01","2026-01-29","2026-04-30");
        check("gap excluded avg", CycleLogic.averageCycle(gap), 28L);

        // Leap year Feb
        TreeSet<LocalDate> leap = days("2024-02-01","2024-02-29");
        check("leap cycle", CycleLogic.averageCycle(leap), 28L);

        // Screenshot example: Mar 6-9, Apr 2-5 (cycle 27, length 4) -> forecast Apr 29-May 2
        TreeSet<LocalDate> shot = days("2021-03-06","2021-03-07","2021-03-08","2021-03-09",
                "2021-04-02","2021-04-03","2021-04-04","2021-04-05");
        check("blocks count", CycleLogic.periodBlocks(shot).size(), 2);
        check("block Apr", CycleLogic.blockContaining(shot, LocalDate.parse("2021-04-04"))[0],
                LocalDate.parse("2021-04-02"));
        check("block end", CycleLogic.blockContaining(shot, LocalDate.parse("2021-04-04"))[1],
                LocalDate.parse("2021-04-05"));
        check("block none", CycleLogic.blockContaining(shot, LocalDate.parse("2021-04-06")), null);
        check("isStart Apr2", CycleLogic.isPeriodStart(shot, LocalDate.parse("2021-04-02")), true);
        check("isStart Apr3", CycleLogic.isPeriodStart(shot, LocalDate.parse("2021-04-03")), false);
        check("cycleDay Apr2", CycleLogic.cycleDayDisplay(shot, LocalDate.parse("2021-04-02")), 1L);
        check("cycleDay Apr28", CycleLogic.cycleDayDisplay(shot, LocalDate.parse("2021-04-28")), 27L);
        check("cycleDay forecast Apr29", CycleLogic.cycleDayDisplay(shot, LocalDate.parse("2021-04-29")), 1L);
        check("cycleDay forecast May1", CycleLogic.cycleDayDisplay(shot, LocalDate.parse("2021-05-01")), 3L);
        check("cycleDay before first", CycleLogic.cycleDayDisplay(shot, LocalDate.parse("2021-03-05")), -1L);
        check("forecast range", CycleLogic.predictedDays(shot,
                LocalDate.parse("2021-04-01"), LocalDate.parse("2021-05-31")).toString(),
                "[2021-04-29, 2021-04-30, 2021-05-01, 2021-05-02, 2021-05-26, 2021-05-27, 2021-05-28, 2021-05-29]");
        check("nextForecast Apr28", CycleLogic.nextForecastStart(shot, LocalDate.parse("2021-04-28")),
                LocalDate.parse("2021-04-29"));
        check("nextForecast in block", CycleLogic.nextForecastStart(shot, LocalDate.parse("2021-04-30")),
                LocalDate.parse("2021-04-29"));
        check("withRange", CycleLogic.withRange(days(), LocalDate.parse("2026-01-03"),
                LocalDate.parse("2026-01-01")).toString(),
                "[2026-01-01, 2026-01-02, 2026-01-03]");


        // Home ring: cycle dots (avg cycle) + appended hatched forecast dots (avg period)
        // Screenshot data: cycle 27, period 4 -> 27 + 4 = 31 dots
        check("ring cycle dots Apr27", CycleLogic.ringCycleDots(shot, LocalDate.parse("2021-04-27")), 27);
        check("ring forecast dots", CycleLogic.ringForecastDots(shot), 4);
        check("ring Apr27", CycleLogic.ringLength(shot, LocalDate.parse("2021-04-27")), 31);
        // Ya's example: cycle 22, period 4, today is cycle day 11 -> 22 + 4 = 26 dots
        TreeSet<LocalDate> ya = days("2026-11-09","2026-11-10","2026-11-11","2026-11-12",
                "2026-12-01","2026-12-02","2026-12-03","2026-12-04");
        check("ring ya cycle dots", CycleLogic.ringCycleDots(ya, LocalDate.parse("2026-12-11")), 22);
        check("ring ya forecast dots", CycleLogic.ringForecastDots(ya), 4);
        check("ring ya total", CycleLogic.ringLength(ya, LocalDate.parse("2026-12-11")), 26);
        check("ring ya cycle day", CycleLogic.cycleDayDisplay(ya, LocalDate.parse("2026-12-11")), 11L);
        check("ring start Apr27", CycleLogic.displayCycleStart(shot, LocalDate.parse("2021-04-27")),
                LocalDate.parse("2021-04-02"));
        check("ring start forecast", CycleLogic.displayCycleStart(shot, LocalDate.parse("2021-04-30")),
                LocalDate.parse("2021-04-29"));
        check("ring empty fallback", CycleLogic.ringLength(days(), LocalDate.parse("2026-01-01")), 28);
        check("ring single fallback", CycleLogic.ringLength(days("2026-03-01","2026-03-02"),
                LocalDate.parse("2026-03-20")), 28);
        // No forecast yet (single period) and cycle day beyond 28 -> ring extends
        check("ring overdue extends", CycleLogic.ringLength(days("2026-03-01","2026-03-02"),
                LocalDate.parse("2026-04-15")), 46);

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
