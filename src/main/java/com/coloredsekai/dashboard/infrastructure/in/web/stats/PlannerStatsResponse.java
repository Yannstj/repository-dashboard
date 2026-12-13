package com.coloredsekai.dashboard.infrastructure.in.web.stats;

import java.time.LocalDate;
import java.util.List;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase.WeekStats;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlannerStatsResponse(
        @Schema(description = "The last 8 weeks, oldest first, the current week last") List<Week> weeks) {

    public record Week(
            @Schema(description = "Monday of the week") LocalDate weekStart,
            @Schema(description = "Tasks of the week") int total,
            @Schema(description = "Tasks checked") int done) {
    }

    static PlannerStatsResponse from(List<WeekStats> weeks) {
        return new PlannerStatsResponse(
                weeks.stream().map(week -> new Week(week.weekStart(), week.total(), week.done())).toList());
    }
}
