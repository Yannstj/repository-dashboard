package com.coloredsekai.dashboard.infrastructure.in.web.food;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.Recipe;

import io.swagger.v3.oas.annotations.media.Schema;

public record RecipeSummaryResponse(
        @Schema(description = "Recipe ID") UUID id,
        @Schema(description = "Title (empty if not written yet)") String title,
        @Schema(description = "breakfast, lunch, dinner or snack") String mealType,
        @Schema(description = "Image URL (empty if none)") String imageUrl) {

    static RecipeSummaryResponse from(Recipe recipe) {
        return new RecipeSummaryResponse(
                recipe.id(), recipe.title(), recipe.mealType().value(), recipe.imageUrl());
    }
}
