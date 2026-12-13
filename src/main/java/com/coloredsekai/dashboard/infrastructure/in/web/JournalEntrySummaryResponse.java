package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.Instant;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.JournalEntry;

import io.swagger.v3.oas.annotations.media.Schema;

// La liste n'embarque pas le texte : on ne le charge qu'à l'ouverture d'une page
public record JournalEntrySummaryResponse(
        @Schema(description = "Identifiant de la page") UUID id,
        @Schema(description = "Titre (vide si pas encore renseigné)") String title,
        @Schema(description = "Date de création") Instant createdAt,
        @Schema(description = "Date de dernière modification") Instant updatedAt) {

    static JournalEntrySummaryResponse from(JournalEntry entry) {
        return new JournalEntrySummaryResponse(entry.id(), entry.title(), entry.createdAt(), entry.updatedAt());
    }
}
