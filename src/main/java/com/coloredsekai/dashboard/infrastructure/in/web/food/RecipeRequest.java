package com.coloredsekai.dashboard.infrastructure.in.web.food;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RecipeRequest(
        @Schema(description = "Title (200 characters max, may be empty)", example = "Gnocchis au pesto")
        @NotNull String title,

        @Schema(description = "breakfast, lunch, dinner or snack", example = "dinner")
        @NotNull String mealType,

        @Schema(description = "http(s) image URL, empty by default", example = "https://exemple.fr/gnocchis.jpg")
        String imageUrl,

        @Schema(description = "Ingredients, one per line (5000 characters max), empty by default")
        String ingredients,

        @Schema(description = "Preparation steps (20000 characters max), empty by default")
        String instructions) {
}
