package com.coloredsekai.dashboard.domain.goal;

import java.util.Locale;

public enum GoalHorizon {
    SHORT_TERM,
    LONG_TERM;

    // Form used by the API and the database: "short_term", "long_term"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static GoalHorizon fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown goal horizon: " + value);
        }
    }
}
