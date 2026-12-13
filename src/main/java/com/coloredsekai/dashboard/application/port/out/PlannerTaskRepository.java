package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.PlannerTask;

public interface PlannerTaskRepository {

    // Crée la tâche si son id est inconnu, la met à jour sinon (upsert)
    void save(PlannerTask task);

    Optional<PlannerTask> findById(UUID id);

    // Toutes les tâches de la semaine, triées par jour puis position
    List<PlannerTask> findByWeek(LocalDate weekStart);

    // Position qui place une nouvelle tâche en fin de journée
    int nextPosition(LocalDate weekStart, PlannerDay day);

    void delete(UUID id);
}
