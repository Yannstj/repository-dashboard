package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public final class PlannerHighlightRequests {

    private PlannerHighlightRequests() {
    }

    public record Create(
            @Schema(description = "Lundi de la semaine, format AAAA-MM-JJ", example = "2026-12-07")
            @NotNull LocalDate weekStart,

            @Schema(description = "monday, tuesday, wednesday, thursday, friday ou weekend", example = "monday")
            @NotNull String day,

            @Schema(description = "Emoji (1 à 16 caractères)", example = "✨")
            @NotNull String emoji,

            @Schema(description = "Texte (500 caractères max, peut être vide)", example = "Aller à la salle")
            @NotNull String text) {
    }

    public record Update(
            @Schema(description = "Emoji (1 à 16 caractères)", example = "✨")
            @NotNull String emoji,

            @Schema(description = "Texte (500 caractères max, peut être vide)", example = "Aller à la salle")
            @NotNull String text) {
    }
}
