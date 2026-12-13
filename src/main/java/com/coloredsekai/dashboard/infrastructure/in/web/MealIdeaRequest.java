package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MealIdeaRequest(
        @Schema(description = "Nom du repas (200 caractères max, peut être vide)", example = "Gratin de pâtes")
        @NotNull String name) {
}
