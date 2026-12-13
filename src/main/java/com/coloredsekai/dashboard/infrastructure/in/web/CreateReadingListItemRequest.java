package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateReadingListItemRequest(
        @Schema(description = "current ou up_next", example = "current")
        @NotNull String list,

        @Schema(description = "Emoji (1 à 16 caractères)", example = "📖")
        @NotNull String emoji,

        @Schema(description = "Texte (200 caractères max, peut être vide)", example = "Orgueil et Préjugés")
        @NotNull String text) {
}
