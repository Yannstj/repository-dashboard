package com.coloredsekai.dashboard.domain.media;

import java.util.Locale;

public enum MediaKind {
    TV,
    MOVIE;

    // Form used by the API and the database: "tv", "movie"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static MediaKind fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown media kind: " + value);
        }
    }
}
