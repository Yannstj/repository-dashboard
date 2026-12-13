package com.coloredsekai.dashboard.application.exception;

import com.coloredsekai.dashboard.domain.habit.Habit;

import com.coloredsekai.dashboard.domain.habit.HabitId;

public class HabitArchivedException extends RuntimeException {

    public HabitArchivedException(HabitId id) {
        super("Habit is archived: " + id.value());
    }
}
