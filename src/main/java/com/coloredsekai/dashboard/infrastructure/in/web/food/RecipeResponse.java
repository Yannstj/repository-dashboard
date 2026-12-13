package com.coloredsekai.dashboard.infrastructure.in.web.food;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.Recipe;

import io.swagger.v3.oas.annotations.media.Schema;

public record RecipeResponse(
        @Schema(description = "Recipe ID") UUID id,
        @Schema(description = "Title (empty if not written yet)") String title,
        @Schema(description = "breakfast, lunch, dinner or snack") String mealType,
        @Schema(description = "Image URL (empty if none)") String imageUrl,
        @Schema(description = "Ingredients, one per line") String ingredients,
        @Schema(description = "Preparation steps") String instructions) {

    static RecipeResponse from(Recipe recipe) {
        return new RecipeResponse(
                recipe.id(),
                recipe.title(),
                recipe.mealType().value(),
                recipe.imageUrl(),
                recipe.ingredients(),
                recipe.instructions());
    }
}
