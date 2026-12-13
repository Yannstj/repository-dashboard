package com.coloredsekai.dashboard.domain.planner;

import java.util.List;

public record WeekPlan(List<PlannerTask> tasks, List<PlannerHighlight> highlights) {
}
