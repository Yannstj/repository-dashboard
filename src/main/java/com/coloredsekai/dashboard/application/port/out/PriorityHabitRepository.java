package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.PriorityHabit;

public interface PriorityHabitRepository {

    // Creates the priority habit if its id is unknown, updates it otherwise (upsert)
    void save(PriorityHabit habit);

    Optional<PriorityHabit> findById(UUID id);

    // Sorted by ascending position
    List<PriorityHabit> findAll();

    // Position that places a new habit at the end of the list
    int nextPosition();

    void delete(UUID id);
}
