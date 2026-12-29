package com.coloredsekai.dashboard.domain.image;

import java.util.Locale;

public enum ImageKind {
    // The banner of the white theme, also the fallback of the other themes
    BANNER,
    BANNER_SAND,
    BANNER_DARK,
    PROFILE;

    // Form used by the API and the database: "banner", "banner_sand", "banner_dark", "profile"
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
