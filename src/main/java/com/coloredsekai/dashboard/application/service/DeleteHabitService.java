package com.coloredsekai.dashboard.application.service;

import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.DeleteHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.HabitId;

public class DeleteHabitService implements DeleteHabitUseCase {

    private final HabitRepository habitRepository;

    public DeleteHabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    public void delete(UUID id) {
        HabitId habitId = new HabitId(id);
        habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        habitRepository.delete(habitId);
    }
}
