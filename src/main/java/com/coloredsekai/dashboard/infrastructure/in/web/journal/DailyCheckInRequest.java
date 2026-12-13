package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// PUT replaces the whole document: all fields are expected (empty string = empty field)
public record DailyCheckInRequest(
        @Schema(description = "Gratitude of the day (2000 characters max)", example = "Un bon café")
        @NotNull String gratitude,

        @Schema(description = "Affirmation of the day (2000 characters max)", example = "J'ai le temps")
        @NotNull String affirmation,

        @Schema(description = "Breakfast", example = "Porridge")
        @NotNull String breakfast,

        @Schema(description = "Lunch", example = "Salade")
        @NotNull String lunch,

        @Schema(description = "Dinner", example = "Pâtes")
        @NotNull String dinner,

        @Schema(description = "Snacks", example = "Fruits")
        @NotNull String snacks) {
}
