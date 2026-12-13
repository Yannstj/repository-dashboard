package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public final class PlannerHighlightRequests {

    private PlannerHighlightRequests() {
    }

    public record Create(
            @Schema(description = "Monday of the week, format YYYY-MM-DD", example = "2026-12-07")
            @NotNull LocalDate weekStart,

            @Schema(description = "monday, tuesday, wednesday, thursday, friday or weekend", example = "monday")
            @NotNull String day,

            @Schema(description = "Emoji (1 to 16 characters)", example = "✨")
            @NotNull String emoji,

            @Schema(description = "Text (500 characters max, may be empty)", example = "Aller à la salle")
            @NotNull String text) {
    }

    public record Update(
            @Schema(description = "Emoji (1 to 16 characters)", example = "✨")
            @NotNull String emoji,

            @Schema(description = "Text (500 characters max, may be empty)", example = "Aller à la salle")
            @NotNull String text) {
    }
}
