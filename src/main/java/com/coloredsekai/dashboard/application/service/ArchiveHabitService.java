package com.coloredsekai.dashboard.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.ArchiveHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;

public class ArchiveHabitService implements ArchiveHabitUseCase {

    private final HabitRepository habitRepository;
    private final Clock clock;

    // L'horloge est injectée pour que les tests puissent fixer « maintenant »
    public ArchiveHabitService(HabitRepository habitRepository, Clock clock) {
        this.habitRepository = habitRepository;
        this.clock = clock;
    }

    @Override
    public void archive(UUID id) {
        HabitId habitId = new HabitId(id);
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        habit.archive(Instant.now(clock));
        habitRepository.save(habit);
    }
}
