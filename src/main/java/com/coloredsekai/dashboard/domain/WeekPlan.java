package com.coloredsekai.dashboard.domain;

import java.util.List;

public record WeekPlan(List<PlannerTask> tasks, List<PlannerHighlight> highlights) {
}
