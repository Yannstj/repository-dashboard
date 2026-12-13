package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Goal;

public interface GoalRepository {

    // Crée l'objectif si son id est inconnu, le met à jour sinon (upsert)
    void save(Goal goal);

    Optional<Goal> findById(UUID id);

    // Triés par position
    List<Goal> findAll();

    int nextPosition();

    void delete(UUID id);
}
