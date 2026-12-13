package com.coloredsekai.dashboard.application.service.habit;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.HabitArchivedException;
import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
import com.coloredsekai.dashboard.application.port.in.HabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.habit.Habit;
import com.coloredsekai.dashboard.domain.habit.HabitCategory;
import com.coloredsekai.dashboard.domain.habit.HabitId;
import com.coloredsekai.dashboard.domain.habit.HabitName;

public class HabitService implements HabitUseCase {

    private final HabitRepository habitRepository;
    private final Clock clock;

    // The clock is injected so that tests can fix "now"
    public HabitService(HabitRepository habitRepository, Clock clock) {
        this.habitRepository = habitRepository;
        this.clock = clock;
    }

    @Override
    public List<Habit> listActive(HabitCategory category) {
        return habitRepository.findAllActive(category);
    }

    @Override
    public HabitId create(String name, int position, HabitCategory category) {
        if (habitRepository.existsActiveWithPosition(position, category)) {
            throw new PositionAlreadyTakenException(position);
        }
        Habit habit = Habit.create(new HabitName(name), position, category, clock.instant());
        habitRepository.save(habit);
        return habit.id();
    }

    @Override
    public void rename(UUID id, String name) {
        HabitId habitId = new HabitId(id);
        Habit habit = find(habitId);
        if (habit.isArchived()) {
            throw new HabitArchivedException(habitId);
        }
        habit.rename(new HabitName(name));
        habitRepository.save(habit);
    }

    @Override
    public void archive(UUID id) {
        HabitId habitId = new HabitId(id);
        Habit habit = find(habitId);
        habit.archive(clock.instant());
        habitRepository.save(habit);
    }

    @Override
    public void delete(UUID id) {
        HabitId habitId = new HabitId(id);
        find(habitId);
        habitRepository.delete(habitId);
    }

    private Habit find(HabitId habitId) {
        return habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
    }
}
