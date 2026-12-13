package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import com.coloredsekai.dashboard.domain.habit.Habit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateHabitRequest(
        @Schema(description = "Habit name (1 to 50 characters)", example = "Sport")
        @NotNull String name,

        @Schema(description = "Habit position in the grid", example = "1")
        @NotNull @Positive Integer position,

        @Schema(description = "Category: tracker, morning, afternoon, evening, self_care or supplement", example = "tracker")
        @NotNull String category) {
}
