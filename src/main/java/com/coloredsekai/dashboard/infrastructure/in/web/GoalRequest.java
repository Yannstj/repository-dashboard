package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record GoalRequest(
        @Schema(description = "short_term ou long_term", example = "short_term")
        @NotNull String horizon,

        @Schema(description = "Emoji (16 caractères max), vide par défaut", example = "🏠")
        String emoji,

        @Schema(description = "Titre (1 à 100 caractères)", example = "Acheter un appartement")
        @NotNull String title,

        @Schema(description = "Adresse http(s) de l'image, vide par défaut", example = "https://exemple.fr/maison.jpg")
        String imageUrl,

        @Schema(description = "not_started (défaut), getting_started, in_process, gaining_momentum, on_hold ou accomplished",
                example = "in_process")
        String status) {
}
