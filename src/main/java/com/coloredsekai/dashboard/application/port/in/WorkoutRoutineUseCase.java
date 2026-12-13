package com.coloredsekai.dashboard.application.port.in;

import java.util.List;

import com.coloredsekai.dashboard.domain.WeekDay;
import com.coloredsekai.dashboard.domain.WorkoutDay;

public interface WorkoutRoutineUseCase {

    // Always the seven days, Monday to Sunday; a day never filled in is empty
    List<WorkoutDay> get();

    void save(WeekDay day, String emoji, String text);
}
