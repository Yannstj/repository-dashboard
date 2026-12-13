package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PriorityHabit;

public interface PriorityHabitRepository {

    // Crée l'habitude prioritaire si son id est inconnu, la met à jour sinon (upsert)
    void save(PriorityHabit habit);

    Optional<PriorityHabit> findById(UUID id);

    // Triées par position croissante
    List<PriorityHabit> findAll();

    // Position qui place une nouvelle habitude en fin de liste
    int nextPosition();

    void delete(UUID id);
}
