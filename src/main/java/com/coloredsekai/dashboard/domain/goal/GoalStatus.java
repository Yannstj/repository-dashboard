package com.coloredsekai.dashboard.domain.goal;

import java.util.Locale;

public enum GoalStatus {
    NOT_STARTED,
    GETTING_STARTED,
    IN_PROCESS,
    GAINING_MOMENTUM,
    ON_HOLD,
    ACCOMPLISHED;

    // Form used by the API and the database: "not_started", "getting_started"...
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static GoalStatus fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown goal status: " + value);
        }
    }
}
