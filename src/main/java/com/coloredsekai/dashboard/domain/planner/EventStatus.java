package com.coloredsekai.dashboard.domain.planner;

import java.util.Locale;

public enum EventStatus {
    PLANNED,
    IN_PROGRESS,
    DONE,
    NOT_STARTED;

    // Form used by the API and the database: "planned", "in_progress", "done", "not_started"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static EventStatus fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown event status: " + value);
        }
    }
}
