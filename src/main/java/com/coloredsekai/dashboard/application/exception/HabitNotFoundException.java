package com.coloredsekai.dashboard.application.exception;

import com.coloredsekai.dashboard.domain.HabitId;

public class HabitNotFoundException extends RuntimeException {

    public HabitNotFoundException(HabitId id) {
        super("Habit not found: " + id.value());
    }
}
