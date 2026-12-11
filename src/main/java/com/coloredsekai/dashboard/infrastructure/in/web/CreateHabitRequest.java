package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateHabitRequest(
        @Schema(description = "Nom de l'habitude (1 à 50 caractères)", example = "Sport")
        @NotNull String name,

        @Schema(description = "Place de l'habitude dans la grille", example = "1")
        int position,

        @Schema(description = "Catégorie : tracker (grille), morning ou evening (checklists du check-in)", example = "tracker")
        @NotNull String category) {
}
