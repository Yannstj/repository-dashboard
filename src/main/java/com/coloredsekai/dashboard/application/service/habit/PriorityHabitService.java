package com.coloredsekai.dashboard.application.service.habit;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.PriorityHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.PriorityHabitRepository;
import com.coloredsekai.dashboard.domain.habit.PriorityHabit;

public class PriorityHabitService implements PriorityHabitUseCase {

    private final PriorityHabitRepository priorityHabitRepository;

    public PriorityHabitService(PriorityHabitRepository priorityHabitRepository) {
        this.priorityHabitRepository = priorityHabitRepository;
    }

    @Override
    public List<PriorityHabit> list() {
        return priorityHabitRepository.findAll();
    }

    @Override
    public UUID create(String emoji, String text) {
        PriorityHabit habit = new PriorityHabit(UUID.randomUUID(), emoji, text, priorityHabitRepository.nextPosition());
        priorityHabitRepository.save(habit);
        return habit.id();
    }

    @Override
    public void update(UUID id, String emoji, String text) {
        PriorityHabit existing = find(id);
        priorityHabitRepository.save(new PriorityHabit(id, emoji, text, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        priorityHabitRepository.delete(id);
    }

    private PriorityHabit find(UUID id) {
        return priorityHabitRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Priority habit", id));
    }
}
