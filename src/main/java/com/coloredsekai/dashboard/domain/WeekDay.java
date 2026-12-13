package com.coloredsekai.dashboard.domain;

import java.util.Locale;

public enum WeekDay {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY;

    // Forme utilisée par l'API et la base : "monday"... "sunday"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static WeekDay fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown week day: " + value);
        }
    }
}
