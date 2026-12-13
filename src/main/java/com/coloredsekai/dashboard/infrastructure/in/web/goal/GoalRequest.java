package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record GoalRequest(
        @Schema(description = "short_term or long_term", example = "short_term")
        @NotNull String horizon,

        @Schema(description = "Emoji (16 characters max), empty by default", example = "🏠")
        String emoji,

        @Schema(description = "Title (1 to 100 characters)", example = "Acheter un appartement")
        @NotNull String title,

        @Schema(description = "http(s) image URL, empty by default", example = "https://exemple.fr/maison.jpg")
        String imageUrl,

        @Schema(description = "not_started (default), getting_started, in_process, gaining_momentum, on_hold or accomplished",
                example = "in_process")
        String status) {
}
