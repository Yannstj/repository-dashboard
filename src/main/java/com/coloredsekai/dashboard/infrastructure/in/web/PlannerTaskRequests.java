package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public final class PlannerTaskRequests {

    private PlannerTaskRequests() {
    }

    public record Create(
            @Schema(description = "Monday of the week, format YYYY-MM-DD", example = "2026-12-07")
            @NotNull LocalDate weekStart,

            @Schema(description = "monday, tuesday, wednesday, thursday, friday or weekend", example = "monday")
            @NotNull String day,

            @Schema(description = "Label (200 characters max, may be empty)", example = "Lire 20 min")
            @NotNull String label) {
    }

    public record Update(
            @Schema(description = "Label (200 characters max, may be empty)", example = "Lire 20 min")
            @NotNull String label,

            @Schema(description = "Task checked or not", example = "false")
            @NotNull Boolean done) {
    }
}
