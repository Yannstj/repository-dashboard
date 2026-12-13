package com.coloredsekai.dashboard.domain.planner;

import java.util.Locale;

public enum CalendarKind {
    // GENERAL: the monthly calendar of the home page and the planner; WORKOUTS: the one of the Workouts page
    GENERAL,
    WORKOUTS;

    // Form used by the API and the database: "general", "workouts"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static CalendarKind fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown calendar: " + value);
        }
    }
}
