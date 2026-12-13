package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.Habit;
import com.coloredsekai.dashboard.domain.habit.HabitCategory;
import com.coloredsekai.dashboard.domain.habit.HabitId;

public interface HabitUseCase {

    List<Habit> listActive(HabitCategory category);

    HabitId create(String name, int position, HabitCategory category);

    void rename(UUID habitId, String name);

    void archive(UUID habitId);

    // Permanent deletion, history included (unlike archiving, which keeps the data)
    void delete(UUID habitId);
}
