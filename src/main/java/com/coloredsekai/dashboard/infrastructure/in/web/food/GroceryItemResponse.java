package com.coloredsekai.dashboard.infrastructure.in.web.food;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.GroceryItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record GroceryItemResponse(
        @Schema(description = "Item ID") UUID id,
        @Schema(description = "Aisle category") String category,
        @Schema(description = "Item label (empty if not written yet)") String label,
        @Schema(description = "Item checked") boolean done) {

    static GroceryItemResponse from(GroceryItem item) {
        return new GroceryItemResponse(item.id(), item.category().value(), item.label(), item.done());
    }
}
