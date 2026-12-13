package com.coloredsekai.dashboard.domain.food;

import java.util.Locale;

public enum MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK;

    // Form used by the API and the database: "breakfast", "lunch", "dinner", "snack"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static MealType fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown meal type: " + value);
        }
    }
}
