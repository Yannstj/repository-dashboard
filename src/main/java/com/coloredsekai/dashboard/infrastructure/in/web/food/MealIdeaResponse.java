package com.coloredsekai.dashboard.infrastructure.in.web.food;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.MealIdea;

import io.swagger.v3.oas.annotations.media.Schema;

public record MealIdeaResponse(
        @Schema(description = "Meal ID") UUID id,
        @Schema(description = "breakfast, lunch, dinner or snack") String mealType,
        @Schema(description = "Meal name (empty if not written yet)") String name) {

    static MealIdeaResponse from(MealIdea mealIdea) {
        return new MealIdeaResponse(mealIdea.id(), mealIdea.type().value(), mealIdea.name());
    }
}
