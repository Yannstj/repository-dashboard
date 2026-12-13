package com.coloredsekai.dashboard.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

// Un temps fort du jour : un emoji et une phrase, affichés en carte au-dessus des tâches
public record PlannerHighlight(
        UUID id, LocalDate weekStart, PlannerDay day, String emoji, String text, int position) {

    public static final int MAX_EMOJI_LENGTH = 16;
    public static final int MAX_TEXT_LENGTH = 500;

    public PlannerHighlight {
        Objects.requireNonNull(id, "Highlight id must not be null");
        PlannerWeek.requireMonday(weekStart);
        Objects.requireNonNull(day, "Day must not be null");
        if (emoji == null || emoji.isBlank() || emoji.length() > MAX_EMOJI_LENGTH) {
            throw new IllegalArgumentException("Emoji must be between 1 and " + MAX_EMOJI_LENGTH + " characters");
        }
        text = text == null ? "" : text;
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Text must not exceed " + MAX_TEXT_LENGTH + " characters");
        }
    }
}
