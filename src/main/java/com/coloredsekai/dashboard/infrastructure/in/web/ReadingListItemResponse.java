package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.ReadingListItem;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReadingListItemResponse(
        @Schema(description = "Identifiant de la ligne") UUID id,
        @Schema(description = "current ou up_next") String list,
        @Schema(description = "Emoji") String emoji,
        @Schema(description = "Texte (vide si pas encore écrit)") String text) {

    static ReadingListItemResponse from(ReadingListItem item) {
        return new ReadingListItemResponse(item.id(), item.list().value(), item.emoji(), item.text());
    }
}
