package com.coloredsekai.dashboard.application.service;

import java.time.Clock;

import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

public class CreateHabitService implements CreateHabitUseCase {

    private final HabitRepository habitRepository;

    private final Clock clock;

    public CreateHabitService(HabitRepository habitRepository, Clock clock) {
        this.habitRepository = habitRepository;
        this.clock = clock;
    }

    @Override
    public HabitId create(CreateHabitCommand command) {
        if (habitRepository.existsActiveWithPosition(command.position(), command.category())) {
            throw new PositionAlreadyTakenException(command.position());
        }
        Habit habit = Habit.create(new HabitName(command.name()), command.position(), command.category(), clock.instant());
        habitRepository.save(habit);
        return habit.id();
    }
}
