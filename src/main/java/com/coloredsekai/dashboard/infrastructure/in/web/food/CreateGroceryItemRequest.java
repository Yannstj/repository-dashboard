package com.coloredsekai.dashboard.infrastructure.in.web.food;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateGroceryItemRequest(
        @Schema(description = "produce, meat_seafood, bread_bakery, snacks, frozen_foods, grains_rice_pasta, drinks, "
                + "sauces_dressing_condiments ou misc", example = "produce")
        @NotNull String category,

        @Schema(description = "Item label (200 characters max, may be empty)", example = "Tomates")
        @NotNull String label) {
}
