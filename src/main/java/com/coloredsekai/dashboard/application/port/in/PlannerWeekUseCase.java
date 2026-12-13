package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

import com.coloredsekai.dashboard.domain.planner.WeekPlan;

public interface PlannerWeekUseCase {

    WeekPlan get(LocalDate weekStart);
}
