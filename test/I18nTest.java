import com.ya.womancalendar.I18n;
import java.util.*;

public class I18nTest {
    static int passed = 0, failed = 0;
    static void check(String name, Object actual, Object expected) {
        if (Objects.equals(actual, expected)) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name + ": got " + actual + " want " + expected); }
    }
    public static void main(String[] args) {
        // Language resolution: device default, English fallback, manual override
        check("device ru", I18n.resolveLanguage(null, "ru"), 0);
        check("device es", I18n.resolveLanguage(null, "es"), 4);
        check("device uk", I18n.resolveLanguage(null, "uk"), 10);
        check("device pt-BR", I18n.resolveLanguage(null, "pt-BR"), 5);
        check("device unsupported zh -> en", I18n.resolveLanguage(null, "zh"), 1);
        check("device null -> en", I18n.resolveLanguage(null, null), 1);
        check("manual overrides device", I18n.resolveLanguage("tr", "ru"), 7);
        check("manual en overrides device ru", I18n.resolveLanguage("en", "ru"), 1);
        check("bad saved falls back to device", I18n.resolveLanguage("xx", "pl"), 8);
        check("bad saved + bad device -> en", I18n.resolveLanguage("xx", "ja"), 1);

        // All languages complete: codes, names, months, weekdays
        check("lang count", I18n.LANG_CODES.length, 11);
        check("names count", I18n.LANG_NAMES.length, 11);
        for (int i = 0; i < 11; i++) {
            check("months " + I18n.LANG_CODES[i], I18n.MONTHS[i].length, 12);
            check("monthsGen " + I18n.LANG_CODES[i], I18n.MONTHS_GEN[i].length, 12);
            check("weekdays " + I18n.LANG_CODES[i], I18n.WEEKDAYS[i].length, 7);
            check("weekdaysFull " + I18n.LANG_CODES[i], I18n.WEEKDAYS_FULL[i].length, 7);
            check("monthsAbbr " + I18n.LANG_CODES[i], I18n.MONTHS_ABBR[i].length, 12);
        }
        check("es month", I18n.MONTHS[4][0], "Enero");
        check("uk month", I18n.MONTHS[10][11], "Грудень");
        check("tr weekday", I18n.WEEKDAYS_FULL[7][0], "Pazartesi");

        // Extra translations present and not English fallback for key strings
        String[] keys = {"Settings", "Calendar", "Home", "Treat to a coffee",
                "Enjoying the app? Treat the author to a cup of coffee",
                "Appearance", "Theme", "Light", "Dark", "System",
                "The link will appear soon. Thank you for wanting to support the app!"};
        for (String key : keys) {
            for (int lang = 4; lang < 11; lang++) {
                String v = I18n.extra(lang, key);
                check("extra " + I18n.LANG_CODES[lang] + " " + key.substring(0, Math.min(12, key.length())),
                        !v.equals(key) && !v.isEmpty(), true);
            }
        }
        check("extra fallback unknown", I18n.extra(4, "No such string"), "No such string");
        check("cycle phrase uk", String.format(Locale.ROOT, I18n.CYCLE_DAY_PHRASE[10], 5),
                "5-й день циклу");

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
