package com.coloredsekai.dashboard.application.port.in;

import java.util.List;

import com.coloredsekai.dashboard.domain.workout.WeekDay;
import com.coloredsekai.dashboard.domain.workout.WorkoutDay;

public interface WorkoutDayUseCase {

    // Always the seven days, Monday to Sunday; a day never filled in is empty
    List<WorkoutDay> get();

    void save(WeekDay day, String emoji, String text);
}
