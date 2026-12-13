package com.coloredsekai.dashboard.infrastructure.in.web.media;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateReadingListItemRequest(
        @Schema(description = "current or up_next", example = "current")
        @NotNull String list,

        @Schema(description = "Emoji (1 to 16 characters)", example = "📖")
        @NotNull String emoji,

        @Schema(description = "Text (200 characters max, may be empty)", example = "Orgueil et Préjugés")
        @NotNull String text) {
}
