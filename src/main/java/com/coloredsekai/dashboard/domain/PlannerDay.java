package com.coloredsekai.dashboard.domain;

import java.util.Locale;

// Les cases du Planner : du lundi au vendredi, puis le week-end regroupé
public enum PlannerDay {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    WEEKEND;

    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static PlannerDay fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown planner day: " + value);
        }
    }
}
