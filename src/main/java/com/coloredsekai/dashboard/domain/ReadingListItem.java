package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Une ligne d'une liste de lecture : un emoji et une phrase libre
public record ReadingListItem(UUID id, ReadingList list, String emoji, String text, int position) {

    public static final int MAX_EMOJI_LENGTH = 16;
    public static final int MAX_TEXT_LENGTH = 200;

    public ReadingListItem {
        Objects.requireNonNull(id, "Reading list item id must not be null");
        Objects.requireNonNull(list, "Reading list must not be null");
        if (emoji == null || emoji.isBlank() || emoji.length() > MAX_EMOJI_LENGTH) {
            throw new IllegalArgumentException("Emoji must be between 1 and " + MAX_EMOJI_LENGTH + " characters");
        }
        text = text == null ? "" : text;
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Text must not exceed " + MAX_TEXT_LENGTH + " characters");
        }
    }
}
