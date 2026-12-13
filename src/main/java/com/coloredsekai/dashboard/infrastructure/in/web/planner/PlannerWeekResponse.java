package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.PlannerHighlight;
import com.coloredsekai.dashboard.domain.planner.PlannerTask;
import com.coloredsekai.dashboard.domain.planner.WeekPlan;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlannerWeekResponse(List<Task> tasks, List<Highlight> highlights) {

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

    static PlannerWeekResponse from(WeekPlan plan) {
        return new PlannerWeekResponse(
                plan.tasks().stream().map(PlannerWeekResponse::task).toList(),
                plan.highlights().stream().map(PlannerWeekResponse::highlight).toList());
    }

    private static Task task(PlannerTask task) {
        return new Task(task.id(), task.day().value(), task.label(), task.done());
    }

    private static Highlight highlight(PlannerHighlight highlight) {
        return new Highlight(highlight.id(), highlight.day().value(), highlight.emoji(), highlight.text());
    }
}
