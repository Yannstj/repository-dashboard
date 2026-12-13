package com.coloredsekai.dashboard.domain;

import java.util.Locale;

public enum CalendarKind {
    // GENERAL : le calendrier mensuel de l'accueil et du planner ; WORKOUTS : celui de la page Workouts
    GENERAL,
    WORKOUTS;

    // Forme utilisée par l'API et la base : "general", "workouts"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static CalendarKind fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown calendar: " + value);
        }
    }
}
