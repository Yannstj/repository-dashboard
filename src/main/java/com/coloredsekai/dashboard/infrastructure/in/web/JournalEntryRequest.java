package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record JournalEntryRequest(
        @Schema(description = "Titre (200 caractères max, peut être vide)", example = "Une bonne journée")
        @NotNull String title,

        @Schema(description = "Texte de la page (100 000 caractères max, peut être vide)")
        @NotNull String content) {
}
