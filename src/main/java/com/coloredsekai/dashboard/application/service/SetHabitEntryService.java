package com.coloredsekai.dashboard.application.service;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.HabitEntry;
import com.coloredsekai.dashboard.domain.HabitId;

public class SetHabitEntryService implements SetHabitEntryUseCase {

    private final HabitRepository habitRepository;
    private final HabitEntryRepository habitEntryRepository;

    public SetHabitEntryService(HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        this.habitRepository = habitRepository;
        this.habitEntryRepository = habitEntryRepository;
    }

    @Override
    public void set(SetHabitEntryCommand command) {
        HabitId habitId = new HabitId(command.habitId());
        habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        habitEntryRepository.save(new HabitEntry(habitId, command.date(), command.done()));
    }
}
