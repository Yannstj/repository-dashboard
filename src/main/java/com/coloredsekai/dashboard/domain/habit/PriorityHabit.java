package com.coloredsekai.dashboard.domain.habit;

import java.util.Objects;
import java.util.UUID;

// A priority habit: an emoji and a free sentence, without daily tracking (that is the role of tracker habits)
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
