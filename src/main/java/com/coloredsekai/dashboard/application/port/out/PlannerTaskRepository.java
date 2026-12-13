package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerTask;

public interface PlannerTaskRepository {

    // Creates the task if its id is unknown, updates it otherwise (upsert)
    void save(PlannerTask task);

    Optional<PlannerTask> findById(UUID id);

    // All the week's tasks, sorted by day then position
    List<PlannerTask> findByWeek(LocalDate weekStart);

    // Tasks of the weeks starting between the two Mondays (inclusive)
    List<PlannerTask> findByWeeks(LocalDate firstWeekStart, LocalDate lastWeekStart);

    // Position that places a new task at the end of the day
    int nextPosition(LocalDate weekStart, PlannerDay day);

    void delete(UUID id);
}
