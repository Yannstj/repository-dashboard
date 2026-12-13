package com.coloredsekai.dashboard.domain;

import java.util.Locale;

public enum HabitCategory {
    // TRACKER : la grille des habitudes ; les autres : les routines (MORNING et EVENING alimentent aussi le check-in quotidien)
    TRACKER,
    MORNING,
    AFTERNOON,
    EVENING,
    SELF_CARE,
    SUPPLEMENT;

    // Forme utilisée par l'API et la base : "tracker", "self_care"...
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
