package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.PriorityHabit;

public interface PriorityHabitUseCase {

    List<PriorityHabit> list();

    // Added at the end of the list
    UUID create(String emoji, String text);

    void update(UUID id, String emoji, String text);

    void delete(UUID id);
}
