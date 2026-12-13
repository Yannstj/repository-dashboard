package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.MealIdea;

import io.swagger.v3.oas.annotations.media.Schema;

public record MealIdeaResponse(
        @Schema(description = "Identifiant du repas") UUID id,
        @Schema(description = "breakfast, lunch, dinner ou snack") String mealType,
        @Schema(description = "Nom du repas (vide si pas encore écrit)") String name) {

    static MealIdeaResponse from(MealIdea mealIdea) {
        return new MealIdeaResponse(mealIdea.id(), mealIdea.type().value(), mealIdea.name());
    }
}
