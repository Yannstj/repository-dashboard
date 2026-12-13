package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PriorityHabitRequest(
        @Schema(description = "Emoji (1 to 16 characters)", example = "📖")
        @NotNull String emoji,

        @Schema(description = "Text (200 characters max, may be empty)", example = "Lire 20 minutes")
        @NotNull String text) {
}
