package com.coloredsekai.dashboard.infrastructure.in.web.food;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record GroceryItemRequest(
        @Schema(description = "Item label (200 characters max, may be empty)", example = "Tomates")
        @NotNull String label,

        @Schema(description = "Item checked (already bought)", example = "false")
        @NotNull Boolean done) {
}
