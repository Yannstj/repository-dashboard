package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerHighlight;

public interface PlannerHighlightRepository {

    // Creates the highlight if its id is unknown, updates it otherwise (upsert)
    void save(PlannerHighlight highlight);

    Optional<PlannerHighlight> findById(UUID id);

    // All the week's highlights, sorted by day then position
    List<PlannerHighlight> findByWeek(LocalDate weekStart);

    // Position that places a new highlight at the end of the day
    int nextPosition(LocalDate weekStart, PlannerDay day);

    void delete(UUID id);
}
