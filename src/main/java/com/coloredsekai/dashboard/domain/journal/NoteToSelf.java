package com.coloredsekai.dashboard.domain.journal;

import java.util.Objects;

// The single personal note ("your why"): free text, never null
public record NoteToSelf(String content) {

    public static final int MAX_CONTENT_LENGTH = 10_000;

    public NoteToSelf {
        Objects.requireNonNull(content, "Content must not be null");
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Content must not exceed " + MAX_CONTENT_LENGTH + " characters");
        }
    }

    public static NoteToSelf empty() {
        return new NoteToSelf("");
    }
}
