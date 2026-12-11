package com.coloredsekai.dashboard.domain;

import java.util.Locale;

public enum HabitCategory {
    // TRACKER : la grille des habitudes ; MORNING / EVENING : les checklists du check-in quotidien
    TRACKER,
    MORNING,
    EVENING;

    // Forme utilisée par l'API et la base : "tracker", "morning", "evening"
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
