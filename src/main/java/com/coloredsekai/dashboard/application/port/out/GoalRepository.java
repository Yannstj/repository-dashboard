package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.goal.Goal;

public interface GoalRepository {

    // Creates the goal if its id is unknown, updates it otherwise (upsert)
    void save(Goal goal);

    Optional<Goal> findById(UUID id);

    // Sorted by position
    List<Goal> findAll();

    int nextPosition();

    void delete(UUID id);
}
