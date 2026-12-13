package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateCalendarEventRequest(
        @Schema(description = "general (défaut) ou workouts", example = "workouts")
        String calendar,

        @Schema(description = "Jour de l'événement, format AAAA-MM-JJ", example = "2026-12-12")
        @NotNull LocalDate date,

        @Schema(description = "Titre (1 à 100 caractères)", example = "Dentiste")
        @NotNull String title,

        @Schema(description = "planned (défaut), in_progress, done ou not_started", example = "planned")
        String status,

        @Schema(description = "Commentaire libre, vide par défaut")
        String comment) {
}
