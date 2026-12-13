package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RecipeRequest(
        @Schema(description = "Titre (200 caractères max, peut être vide)", example = "Gnocchis au pesto")
        @NotNull String title,

        @Schema(description = "breakfast, lunch, dinner ou snack", example = "dinner")
        @NotNull String mealType,

        @Schema(description = "Adresse http(s) de l'image, vide par défaut", example = "https://exemple.fr/gnocchis.jpg")
        String imageUrl,

        @Schema(description = "Ingrédients, un par ligne (5 000 caractères max), vide par défaut")
        String ingredients,

        @Schema(description = "Étapes de préparation (20 000 caractères max), vide par défaut")
        String instructions) {
}
