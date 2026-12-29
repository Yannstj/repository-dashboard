package com.coloredsekai.dashboard.domain.planner;

import java.util.Locale;

public enum PeriodColor {
    PINK,
    PEACH,
    YELLOW,
    GREEN,
    BLUE,
    VIOLET;

    // Form used by the API and the database: "pink", "peach", "yellow", "green", "blue", "violet"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static PeriodColor fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown period color: " + value);
        }
    }
}
