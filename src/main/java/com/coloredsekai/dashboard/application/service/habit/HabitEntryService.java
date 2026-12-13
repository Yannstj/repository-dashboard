package com.coloredsekai.dashboard.application.service.habit;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.HabitArchivedException;
import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.HabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.habit.Habit;
import com.coloredsekai.dashboard.domain.habit.HabitEntry;
import com.coloredsekai.dashboard.domain.habit.HabitId;

public class HabitEntryService implements HabitEntryUseCase {

    private final HabitRepository habitRepository;
    private final HabitEntryRepository habitEntryRepository;

    public HabitEntryService(HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        this.habitRepository = habitRepository;
        this.habitEntryRepository = habitEntryRepository;
    }

    @Override
    public List<HabitEntry> listMonth(YearMonth month) {
        return habitEntryRepository.findByMonth(month);
    }

    @Override
    public void set(UUID id, LocalDate date, boolean done) {
        HabitId habitId = new HabitId(id);
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        if (habit.isArchived()) {
            throw new HabitArchivedException(habitId);
        }
        habitEntryRepository.save(new HabitEntry(habitId, date, done));
    }
}
