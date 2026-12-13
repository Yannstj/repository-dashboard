package com.coloredsekai.dashboard.domain.habit;

import java.time.LocalDate;
import java.util.Objects;

public record HabitEntry(HabitId habitId, LocalDate date, boolean done) {

    public HabitEntry {
        Objects.requireNonNull(habitId, "Habit id must not be null");
        Objects.requireNonNull(date, "Entry date must not be null");
    }
}
