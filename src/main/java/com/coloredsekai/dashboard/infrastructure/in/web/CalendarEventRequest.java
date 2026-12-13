package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CalendarEventRequest(
        @Schema(description = "Titre (1 à 100 caractères)", example = "Dentiste")
        @NotNull String title,

        @Schema(description = "planned (défaut), in_progress, done ou not_started", example = "planned")
        String status,

        @Schema(description = "Commentaire libre, vide par défaut")
        String comment) {
}
