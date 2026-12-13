package com.coloredsekai.dashboard.infrastructure.in.web.food;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateMealIdeaRequest(
        @Schema(description = "breakfast, lunch, dinner or snack", example = "dinner")
        @NotNull String mealType,

        @Schema(description = "Meal name (200 characters max, may be empty)", example = "Gratin de pâtes")
        @NotNull String name) {
}
