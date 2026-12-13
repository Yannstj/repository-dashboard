package com.coloredsekai.dashboard.domain.planner;

import java.util.Locale;

// The Planner boxes: Monday to Friday, then the weekend grouped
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
