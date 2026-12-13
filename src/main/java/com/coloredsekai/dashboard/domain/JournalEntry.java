package com.coloredsekai.dashboard.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// Une page du journal : le titre peut rester vide le temps d'écrire, le texte est libre
public record JournalEntry(UUID id, String title, String content, Instant createdAt, Instant updatedAt) {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_CONTENT_LENGTH = 100_000;

    public JournalEntry {
        Objects.requireNonNull(id, "Entry id must not be null");
        Objects.requireNonNull(createdAt, "Creation date must not be null");
        Objects.requireNonNull(updatedAt, "Update date must not be null");
        title = title == null ? "" : title.strip();
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
        content = content == null ? "" : content;
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Content must not exceed " + MAX_CONTENT_LENGTH + " characters");
        }
    }
}
