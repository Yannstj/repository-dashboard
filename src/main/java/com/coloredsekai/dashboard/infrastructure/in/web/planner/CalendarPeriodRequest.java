package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CalendarPeriodRequest(
        @Schema(description = "Label (1 to 50 characters)", example = "Vacances")
        @NotNull String label,

        @Schema(description = "pink, peach, yellow, green, blue or violet", example = "pink")
        @NotNull String color,

        @Schema(description = "First day of the period", example = "2027-07-10")
        @NotNull LocalDate startDate,

        @Schema(description = "Last day of the period, not before the start", example = "2027-07-24")
        @NotNull LocalDate endDate) {
}
