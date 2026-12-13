package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record WorkoutDayRequest(
        @Schema(description = "Emoji (16 caractères max), peut être vide", example = "💪")
        @NotNull String emoji,

        @Schema(description = "Programme du jour (200 caractères max, peut être vide)", example = "Haut du corps")
        @NotNull String text) {
}
