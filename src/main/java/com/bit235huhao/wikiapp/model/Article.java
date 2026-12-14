package com.bit235huhao.wikiapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record Article(long id, String title, String content, Category category, LocalDateTime updatedAt) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH);

    // Collapse paragraph breaks on cards, leaving the full article untouched.
    public String preview() {
        String text = content.replaceAll("(?U)\\s+", " ").strip();
        if (text.codePointCount(0, text.length()) <= 145) {
            return text;
        }
        // Prefer a nearby word boundary. Counting code points avoids splitting an emoji in half.
        int end = text.offsetByCodePoints(0, 145);
        int space = text.lastIndexOf(' ', end);
        String preview = text.substring(0, space >= 120 ? space : end);
        // Finish at a complete sentence if it already falls inside the preview range.
        int stop = Math.max(preview.lastIndexOf('.'), preview.lastIndexOf('?'));
        return stop >= 119 ? preview.substring(0, stop + 1) : preview + "…";
    }

    public String dateLabel() {
        return updatedAt.format(DATE);
    }

    public int readingMinutes() {
        int words = content.strip().split("(?U)\\s+").length;
        return (int) Math.ceil(words / 200.0);
    }
}
