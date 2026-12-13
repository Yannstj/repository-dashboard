package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PlannerHighlightRequest(
        @Schema(description = "Emoji (1 to 16 characters)", example = "✨")
        @NotNull String emoji,

        @Schema(description = "Text (500 characters max, may be empty)", example = "Aller à la salle")
        @NotNull String text) {
}
