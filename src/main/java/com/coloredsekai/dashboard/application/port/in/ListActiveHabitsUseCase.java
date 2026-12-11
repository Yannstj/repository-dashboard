package com.coloredsekai.dashboard.application.port.in;

import java.util.List;

import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitCategory;

public interface ListActiveHabitsUseCase {

    List<Habit> listActive(HabitCategory category);
}
