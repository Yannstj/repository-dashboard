package com.coloredsekai.dashboard.domain.travel;

import java.util.Locale;

public enum TripTag {
    FAMILY,
    WORK;

    // Form used by the API and the database: "family", "work"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static TripTag fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown trip tag: " + value);
        }
    }
}
