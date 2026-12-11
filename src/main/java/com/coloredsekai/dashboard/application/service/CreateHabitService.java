package com.coloredsekai.dashboard.application.service;

import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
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
        if (habitRepository.existsActiveWithPosition(command.position(), command.category())) {
            throw new PositionAlreadyTakenException(command.position());
        }
        Habit habit = Habit.create(new HabitName(command.name()), command.position(), command.category());
        habitRepository.save(habit);
        return habit.id();
    }
}
