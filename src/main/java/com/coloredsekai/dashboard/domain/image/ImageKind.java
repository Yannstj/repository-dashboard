package com.coloredsekai.dashboard.domain.image;

import java.util.Locale;

public enum ImageKind {
    BANNER,
    // The banner shown in dark mode
    BANNER_DARK,
    PROFILE;

    // Form used by the API and the database: "banner", "banner_dark", "profile"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ImageKind fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown image kind: " + value);
        }
    }
}
