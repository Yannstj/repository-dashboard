package com.coloredsekai.dashboard.application.exception;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.domain.habit.Habit;

import com.coloredsekai.dashboard.domain.habit.HabitId;

public class HabitNotFoundException extends ResourceNotFoundException {

    public HabitNotFoundException(HabitId id) {
        super("Habit", id.value());
    }
}
