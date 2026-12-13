package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @Schema(description = "Titre (1 à 200 caractères)", example = "Things We Never Got Over")
        @NotNull String title,

        @Schema(description = "Auteur (100 caractères max), vide par défaut", example = "Lucy Score")
        String author,

        @Schema(description = "Adresse http(s) de la couverture, vide par défaut", example = "https://exemple.fr/couverture.jpg")
        String coverUrl,

        @Schema(description = "Genre (50 caractères max), vide par défaut", example = "Romance")
        String genre,

        @Schema(description = "Note de 0 (pas de note) à 5, 0 par défaut", example = "4")
        Integer rating,

        @Schema(description = "Jour de fin de lecture, absent tant que le livre n'est pas lu", example = "2026-12-12")
        LocalDate finishedOn,

        @Schema(description = "Avis (5 000 caractères max), vide par défaut")
        String review) {
}
