package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateMealIdeaRequest(
        @Schema(description = "breakfast, lunch, dinner ou snack", example = "dinner")
        @NotNull String mealType,

        @Schema(description = "Nom du repas (200 caractères max, peut être vide)", example = "Gratin de pâtes")
        @NotNull String name) {
}
