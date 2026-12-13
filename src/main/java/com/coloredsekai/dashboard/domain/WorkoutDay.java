package com.coloredsekai.dashboard.domain;

import java.util.Objects;

// Le programme d'entraînement d'un jour de la semaine : un emoji et une phrase libre, jamais null
public record WorkoutDay(WeekDay day, String emoji, String text) {

    public static final int MAX_EMOJI_LENGTH = 16;
    public static final int MAX_TEXT_LENGTH = 200;

    public WorkoutDay {
        Objects.requireNonNull(day, "Workout day must not be null");
        emoji = emoji == null ? "" : emoji.strip();
        if (emoji.length() > MAX_EMOJI_LENGTH) {
            throw new IllegalArgumentException("Emoji must not exceed " + MAX_EMOJI_LENGTH + " characters");
        }
        text = text == null ? "" : text;
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Text must not exceed " + MAX_TEXT_LENGTH + " characters");
        }
    }

    public static WorkoutDay empty(WeekDay day) {
        return new WorkoutDay(day, "", "");
    }
}
