package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PlannerHighlight;
import com.coloredsekai.dashboard.domain.PlannerTask;
import com.coloredsekai.dashboard.domain.WeekPlan;

import io.swagger.v3.oas.annotations.media.Schema;

public record WeekPlanResponse(List<Task> tasks, List<Highlight> highlights) {

    public record Task(
            @Schema(description = "Task ID") UUID id,
            @Schema(description = "monday, tuesday, wednesday, thursday, friday or weekend") String day,
            @Schema(description = "Label") String label,
            @Schema(description = "Task checked or not") boolean done) {
    }

    public record Highlight(
            @Schema(description = "Highlight ID") UUID id,
            @Schema(description = "monday, tuesday, wednesday, thursday, friday or weekend") String day,
            @Schema(description = "Emoji") String emoji,
            @Schema(description = "Text") String text) {
    }

    static WeekPlanResponse from(WeekPlan plan) {
        return new WeekPlanResponse(
                plan.tasks().stream().map(WeekPlanResponse::task).toList(),
                plan.highlights().stream().map(WeekPlanResponse::highlight).toList());
    }

    private static Task task(PlannerTask task) {
        return new Task(task.id(), task.day().value(), task.label(), task.done());
    }

    private static Highlight highlight(PlannerHighlight highlight) {
        return new Highlight(highlight.id(), highlight.day().value(), highlight.emoji(), highlight.text());
    }
}
