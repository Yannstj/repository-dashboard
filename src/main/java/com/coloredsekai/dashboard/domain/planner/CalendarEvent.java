package com.coloredsekai.dashboard.domain.planner;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record CalendarEvent(
        UUID id, CalendarKind kind, LocalDate date, String title, EventStatus status, String comment) {

    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_COMMENT_LENGTH = 2000;

    public CalendarEvent {
        Objects.requireNonNull(id, "Event id must not be null");
        Objects.requireNonNull(kind, "Event calendar must not be null");
        Objects.requireNonNull(date, "Event date must not be null");
        Objects.requireNonNull(status, "Event status must not be null");
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be between 1 and " + MAX_TITLE_LENGTH + " characters");
        }
        comment = comment == null ? "" : comment;
        if (comment.length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException("Comment must not exceed " + MAX_COMMENT_LENGTH + " characters");
        }
    }
}
