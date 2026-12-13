package com.coloredsekai.dashboard.application.service.planner;

import java.time.LocalDate;

import com.coloredsekai.dashboard.application.port.in.PlannerWeekUseCase;
import com.coloredsekai.dashboard.application.port.out.PlannerHighlightRepository;
import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.domain.planner.PlannerWeek;
import com.coloredsekai.dashboard.domain.planner.WeekPlan;

public class PlannerWeekService implements PlannerWeekUseCase {

    private final PlannerTaskRepository taskRepository;
    private final PlannerHighlightRepository highlightRepository;

    public PlannerWeekService(PlannerTaskRepository taskRepository, PlannerHighlightRepository highlightRepository) {
        this.taskRepository = taskRepository;
        this.highlightRepository = highlightRepository;
    }

    @Override
    public WeekPlan get(LocalDate weekStart) {
        LocalDate monday = PlannerWeek.requireMonday(weekStart);
        return new WeekPlan(taskRepository.findByWeek(monday), highlightRepository.findByWeek(monday));
    }
}
