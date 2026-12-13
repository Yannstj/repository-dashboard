package com.coloredsekai.dashboard.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

// Une semaine du Planner est identifiée par son lundi
public final class PlannerWeek {

    private PlannerWeek() {
    }

    public static LocalDate requireMonday(LocalDate weekStart) {
        Objects.requireNonNull(weekStart, "Week start must not be null");
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("Week start must be a Monday: " + weekStart);
        }
        return weekStart;
    }
}
