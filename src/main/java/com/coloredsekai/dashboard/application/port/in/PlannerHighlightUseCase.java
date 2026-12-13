package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.PlannerDay;

public interface PlannerHighlightUseCase {

    // Added at the end of the day
    UUID create(LocalDate weekStart, PlannerDay day, String emoji, String text);

    void update(UUID id, String emoji, String text);

    void delete(UUID id);
}
