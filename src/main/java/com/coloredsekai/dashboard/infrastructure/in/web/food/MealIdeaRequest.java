package com.coloredsekai.dashboard.infrastructure.in.web.food;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MealIdeaRequest(
        @Schema(description = "Meal name (200 characters max, may be empty)", example = "Gratin de pâtes")
        @NotNull String name) {
}
