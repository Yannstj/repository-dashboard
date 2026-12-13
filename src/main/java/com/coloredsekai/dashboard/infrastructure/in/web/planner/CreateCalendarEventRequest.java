package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateCalendarEventRequest(
        @Schema(description = "general (default) or workouts", example = "workouts")
        String calendar,

        @Schema(description = "Event day, format YYYY-MM-DD", example = "2026-12-12")
        @NotNull LocalDate date,

        @Schema(description = "Title (1 to 100 characters)", example = "Dentiste")
        @NotNull String title,

        @Schema(description = "planned (default), in_progress, done or not_started", example = "planned")
        String status,

        @Schema(description = "Free comment, empty by default")
        String comment) {
}
