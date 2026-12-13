package com.coloredsekai.dashboard.domain.habit;

import java.util.Locale;

public enum HabitCategory {
    // TRACKER: the habit grid; the others: routines (MORNING and EVENING also feed the daily check-in)
    TRACKER,
    MORNING,
    AFTERNOON,
    EVENING,
    SELF_CARE,
    SUPPLEMENT;

    // Form used by the API and the database: "tracker", "self_care"...
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static HabitCategory fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown habit category: " + value);
        }
    }
}
