package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.PlannerDay;

public interface PlannerTaskUseCase {

    // Added at the end of the day
    UUID create(LocalDate weekStart, PlannerDay day, String label);

    void update(UUID id, String label, boolean done);

    void delete(UUID id);
}
