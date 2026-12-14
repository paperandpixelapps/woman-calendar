import com.ya.womancalendar.NotePreview;
import java.util.*;

public class NotePreviewTest {
    static int passed = 0, failed = 0;
    static void check(String name, Object actual, Object expected) {
        if (Objects.equals(actual, expected)) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name + ": got <" + actual + "> want <" + expected + ">"); }
    }
    static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }
    public static void main(String[] args) {
        // Short notes are shown unchanged (no ellipsis).
        check("null", NotePreview.preview(null), "");
        check("empty", NotePreview.preview(""), "");
        check("short", NotePreview.preview("Купить витамины"), "Купить витамины");
        String exactly = repeat("а", NotePreview.MAX_CHARS);
        check("exactly max unchanged", NotePreview.preview(exactly), exactly);

        // Newlines / runs of whitespace collapse to a single line.
        check("newlines collapsed", NotePreview.preview("первая\n\nвторая   строка"),
                "первая вторая строка");

        // Long note: truncated, ends with ellipsis, within the cap.
        String longNote = repeat("очень длинная заметка ", 30).trim();
        String p = NotePreview.preview(longNote);
        check("long ends with ellipsis", p.endsWith("…"), true);
        check("long within cap",
                p.codePointCount(0, p.length()) <= NotePreview.MAX_CHARS, true);
        check("long is a prefix of the note",
                longNote.startsWith(p.substring(0, p.length() - 1)), true);
        // Word boundary: the cut must not slice a word when spaces are near.
        check("word boundary", p.endsWith("заметка…") || p.endsWith("длинная…")
                || p.endsWith("очень…"), true);

        // One giant word (no spaces, like the screenshot gibberish): hard cut.
        String gibberish = repeat("jdhgd", 100);
        String g = NotePreview.preview(gibberish);
        check("gibberish ends with ellipsis", g.endsWith("…"), true);
        check("gibberish length", g.codePointCount(0, g.length()), NotePreview.MAX_CHARS);

        // Emoji at the cut point must not be split into a broken surrogate.
        String emojiNote = repeat("а", NotePreview.MAX_CHARS - 2) + "😂" + repeat("б", 50);
        String e = NotePreview.preview(emojiNote);
        check("emoji kept whole", e.contains("😂"), true);
        check("emoji ends with ellipsis", e.endsWith("…"), true);
        boolean loneSurrogate = false;
        for (int i = 0; i < e.length(); i++) {
            char c = e.charAt(i);
            if (Character.isHighSurrogate(c)
                    && (i + 1 >= e.length() || !Character.isLowSurrogate(e.charAt(i + 1)))) {
                loneSurrogate = true;
            }
            if (Character.isLowSurrogate(c)
                    && (i == 0 || !Character.isHighSurrogate(e.charAt(i - 1)))) {
                loneSurrogate = true;
            }
        }
        check("no lone surrogate", loneSurrogate, false);

        // The original note string is untouched (display-only truncation).
        check("original intact", longNote.length(), repeat("очень длинная заметка ", 30).trim().length());

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
