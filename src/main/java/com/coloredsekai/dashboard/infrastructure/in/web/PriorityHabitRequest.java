package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PriorityHabitRequest(
        @Schema(description = "Emoji (1 à 16 caractères)", example = "📖")
        @NotNull String emoji,

        @Schema(description = "Texte (200 caractères max, peut être vide)", example = "Lire 20 minutes")
        @NotNull String text) {
}
