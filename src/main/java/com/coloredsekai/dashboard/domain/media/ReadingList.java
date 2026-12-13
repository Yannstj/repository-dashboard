package com.coloredsekai.dashboard.domain.media;

import java.util.Locale;

public enum ReadingList {
    // CURRENT: "Current Reads"; UP_NEXT: "Up Next"
    CURRENT,
    UP_NEXT;

    // Form used by the API and the database: "current", "up_next"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ReadingList fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown reading list: " + value);
        }
    }
}
