package com.ya.womancalendar;

/**
 * Display-only preview of a day note for compact labels (the calendar info
 * bar). The stored note itself is never modified: the full text stays intact
 * in the data and in the note editor; only what the label shows is cut.
 */
public final class NotePreview {
    /** Max code points shown, including the trailing ellipsis. */
    public static final int MAX_CHARS = 80;

    private NotePreview() {}

    /**
     * One-line preview: whitespace (including newlines) is collapsed so a
     * multi-line note cannot flood the label, and anything longer than
     * {@link #MAX_CHARS} code points is truncated with "…" at the end,
     * preferring a word boundary. Cutting is by code points, so emoji and
     * other surrogate pairs are never split in half.
     */
    public static String preview(String note) {
        if (note == null) return "";
        String flat = note.replaceAll("\\s+", " ").trim();
        if (flat.codePointCount(0, flat.length()) <= MAX_CHARS) return flat;

        int end = flat.offsetByCodePoints(0, MAX_CHARS - 1); // room for "…"
        String cut = flat.substring(0, end);
        // Prefer ending at a word boundary when one is reasonably near,
        // so we do not slice a word in the middle for no reason.
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace >= MAX_CHARS / 2) cut = cut.substring(0, lastSpace);
        cut = cut.trim();
        // Do not leave a dangling joiner / variation selector at the cut.
        while (!cut.isEmpty()) {
            int cp = cut.codePointBefore(cut.length());
            if (cp == 0x200D || (cp >= 0xFE00 && cp <= 0xFE0F)) {
                cut = cut.substring(0, cut.length() - Character.charCount(cp));
            } else {
                break;
            }
        }
        return cut + "…";
    }
}
