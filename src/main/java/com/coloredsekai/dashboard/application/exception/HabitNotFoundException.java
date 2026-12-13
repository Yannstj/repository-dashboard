package com.coloredsekai.dashboard.application.exception;

import com.coloredsekai.dashboard.domain.HabitId;

public class HabitNotFoundException extends ResourceNotFoundException {

    public HabitNotFoundException(HabitId id) {
        super("Habit", id.value());
    }
}
