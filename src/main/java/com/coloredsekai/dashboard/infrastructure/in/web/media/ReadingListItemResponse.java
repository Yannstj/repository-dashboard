package com.coloredsekai.dashboard.infrastructure.in.web.media;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.ReadingListItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReadingListItemResponse(
        @Schema(description = "Row ID") UUID id,
        @Schema(description = "current or up_next") String list,
        @Schema(description = "Emoji") String emoji,
        @Schema(description = "Text (empty if not written yet)") String text) {

    static ReadingListItemResponse from(ReadingListItem item) {
        return new ReadingListItemResponse(item.id(), item.list().value(), item.emoji(), item.text());
    }
}
