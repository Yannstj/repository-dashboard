package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.PlannerHighlight;

public interface PlannerHighlightRepository {

    // Crée le temps fort si son id est inconnu, le met à jour sinon (upsert)
    void save(PlannerHighlight highlight);

    Optional<PlannerHighlight> findById(UUID id);

    // Tous les temps forts de la semaine, triés par jour puis position
    List<PlannerHighlight> findByWeek(LocalDate weekStart);

    // Position qui place un nouveau temps fort en fin de journée
    int nextPosition(LocalDate weekStart, PlannerDay day);

    void delete(UUID id);
}
