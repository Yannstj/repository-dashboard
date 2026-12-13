package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Une habitude prioritaire : un emoji et une phrase libre, sans suivi quotidien (c'est le rôle des habitudes du tracker)
public record PriorityHabit(UUID id, String emoji, String text, int position) {

    public static final int MAX_EMOJI_LENGTH = 16;
    public static final int MAX_TEXT_LENGTH = 200;

    public PriorityHabit {
        Objects.requireNonNull(id, "Priority habit id must not be null");
        if (emoji == null || emoji.isBlank() || emoji.length() > MAX_EMOJI_LENGTH) {
            throw new IllegalArgumentException("Emoji must be between 1 and " + MAX_EMOJI_LENGTH + " characters");
        }
        text = text == null ? "" : text;
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Text must not exceed " + MAX_TEXT_LENGTH + " characters");
        }
    }
}
