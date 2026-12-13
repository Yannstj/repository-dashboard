package com.coloredsekai.dashboard.domain.goal;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.util.Objects;
import java.util.UUID;

// A short or long term goal, displayed as a card (image, emoji, title, status)
public record Goal(
        UUID id, GoalHorizon horizon, String emoji, String title, String imageUrl, GoalStatus status, int position) {

    public static final int MAX_EMOJI_LENGTH = 16;
    public static final int MAX_TITLE_LENGTH = 100;

    public Goal {
        Objects.requireNonNull(id, "Goal id must not be null");
        Objects.requireNonNull(horizon, "Goal horizon must not be null");
        Objects.requireNonNull(status, "Goal status must not be null");
        emoji = emoji == null ? "" : emoji.strip();
        if (emoji.length() > MAX_EMOJI_LENGTH) {
            throw new IllegalArgumentException("Emoji must not exceed " + MAX_EMOJI_LENGTH + " characters");
        }
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be between 1 and " + MAX_TITLE_LENGTH + " characters");
        }
        imageUrl = ImageUrls.checked(imageUrl == null ? "" : imageUrl);
    }
}
