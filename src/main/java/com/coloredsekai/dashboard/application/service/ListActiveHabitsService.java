package com.coloredsekai.dashboard.application.service;

import java.util.List;

import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitCategory;

public class ListActiveHabitsService implements ListActiveHabitsUseCase {

    private final HabitRepository habitRepository;

    public ListActiveHabitsService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    public List<Habit> listActive(HabitCategory category) {
        return habitRepository.findAllActive(category);
    }
}
