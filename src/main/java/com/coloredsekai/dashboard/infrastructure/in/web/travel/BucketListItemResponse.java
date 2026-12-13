package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.BucketListItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record BucketListItemResponse(
        @Schema(description = "Wish ID") UUID id,
        @Schema(description = "Label") String label,
        @Schema(description = "Wish checked or not") boolean done) {

    static BucketListItemResponse from(BucketListItem todo) {
        return new BucketListItemResponse(todo.id(), todo.label(), todo.done());
    }
}
