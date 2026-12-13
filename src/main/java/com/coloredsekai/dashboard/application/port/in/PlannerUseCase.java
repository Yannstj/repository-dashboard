package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.WeekPlan;

public interface PlannerUseCase {

    WeekPlan week(LocalDate weekStart);

    UUID addTask(LocalDate weekStart, PlannerDay day, String label);

    void updateTask(UUID id, String label, boolean done);

    void deleteTask(UUID id);

    UUID addHighlight(LocalDate weekStart, PlannerDay day, String emoji, String text);

    void updateHighlight(UUID id, String emoji, String text);

    void deleteHighlight(UUID id);
}
