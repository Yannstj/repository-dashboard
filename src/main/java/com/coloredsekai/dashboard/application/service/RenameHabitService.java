package com.coloredsekai.dashboard.application.service;

import com.coloredsekai.dashboard.application.exception.HabitArchivedException;
import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

public class RenameHabitService implements RenameHabitUseCase {

    private final HabitRepository habitRepository;

    public RenameHabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    public void rename(RenameHabitCommand command) {
        HabitId habitId = new HabitId(command.habitId());
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        if (habit.isArchived()) {
            throw new HabitArchivedException(habitId);
        }
        habit.rename(new HabitName(command.name()));
        habitRepository.save(habit);
    }
}
