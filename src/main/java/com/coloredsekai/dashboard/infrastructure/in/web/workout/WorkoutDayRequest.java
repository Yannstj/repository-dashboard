package com.coloredsekai.dashboard.infrastructure.in.web.workout;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record WorkoutDayRequest(
        @Schema(description = "Emoji (16 characters max), may be empty", example = "💪")
        @NotNull String emoji,

        @Schema(description = "Day's program (200 characters max, may be empty)", example = "Haut du corps")
        @NotNull String text) {
}
