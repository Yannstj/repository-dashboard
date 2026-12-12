package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// PUT remplace le document entier : tous les champs sont attendus (chaîne vide = champ vide)
public record SaveCheckInRequest(
        @Schema(description = "Gratitude du jour (2000 caractères max)", example = "Un bon café")
        @NotNull String gratitude,

        @Schema(description = "Affirmation du jour (2000 caractères max)", example = "J'ai le temps")
        @NotNull String affirmation,

        @Schema(description = "Petit-déjeuner", example = "Porridge")
        @NotNull String breakfast,

        @Schema(description = "Déjeuner", example = "Salade")
        @NotNull String lunch,

        @Schema(description = "Dîner", example = "Pâtes")
        @NotNull String dinner,

        @Schema(description = "Collations", example = "Fruits")
        @NotNull String snacks) {
}
