package com.coloredsekai.dashboard.application.service;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

public class CreateHabitService implements CreateHabitUseCase {

    private final HabitRepository habitRepository;

    public CreateHabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    public HabitId create(CreateHabitCommand command) {
        Habit habit = Habit.create(new HabitName(command.name()), command.position());
        habitRepository.save(habit);
        return habit.id();
    }
}
