package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public final class PlannerTaskRequests {

    private PlannerTaskRequests() {
    }

    public record Create(
            @Schema(description = "Lundi de la semaine, format AAAA-MM-JJ", example = "2026-12-07")
            @NotNull LocalDate weekStart,

            @Schema(description = "monday, tuesday, wednesday, thursday, friday ou weekend", example = "monday")
            @NotNull String day,

            @Schema(description = "Libellé (200 caractères max, peut être vide)", example = "Lire 20 min")
            @NotNull String label) {
    }

    public record Update(
            @Schema(description = "Libellé (200 caractères max, peut être vide)", example = "Lire 20 min")
            @NotNull String label,

            @Schema(description = "Tâche cochée ou non", example = "false")
            @NotNull Boolean done) {
    }
}
