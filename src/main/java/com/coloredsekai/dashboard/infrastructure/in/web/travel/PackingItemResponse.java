package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.PackingItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record PackingItemResponse(
        @Schema(description = "Item ID") UUID id,
        @Schema(description = "Label") String label,
        @Schema(description = "Notes (empty if none)") String notes,
        @Schema(description = "Item checked or not") boolean done) {

    static PackingItemResponse from(PackingItem item) {
        return new PackingItemResponse(item.id(), item.label(), item.notes(), item.done());
    }
}
