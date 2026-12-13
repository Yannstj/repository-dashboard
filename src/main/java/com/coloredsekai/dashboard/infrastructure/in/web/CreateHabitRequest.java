package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateHabitRequest(
        @Schema(description = "Nom de l'habitude (1 à 50 caractères)", example = "Sport")
        @NotNull String name,

        @Schema(description = "Place de l'habitude dans la grille", example = "1")
        @NotNull @Positive Integer position,

        @Schema(description = "Catégorie : tracker, morning, afternoon, evening, self_care ou supplement", example = "tracker")
        @NotNull String category) {
}
