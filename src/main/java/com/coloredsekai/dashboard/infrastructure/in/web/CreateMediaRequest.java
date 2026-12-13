package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateMediaRequest(
        @Schema(description = "tv ou movie", example = "tv")
        @NotNull String kind,

        @Schema(description = "Titre (1 à 200 caractères)", example = "Ted Lasso")
        @NotNull String title,

        @Schema(description = "Adresse http(s) de l'affiche, vide par défaut", example = "https://exemple.fr/affiche.jpg")
        String posterUrl,

        @Schema(description = "Genre (50 caractères max), vide par défaut", example = "Comedy")
        String genre,

        @Schema(description = "Note en demi-étoiles de 0 (pas de note) à 10, 0 par défaut", example = "8")
        Integer rating,

        @Schema(description = "watchlist (défaut), up_next, watching ou watched", example = "watched")
        String status,

        @Schema(description = "Jour où le titre a été vu, absent sinon", example = "2026-12-12")
        LocalDate watchedOn,

        @Schema(description = "Critique (5 000 caractères max), vide par défaut")
        String review) {
}
