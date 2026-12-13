package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.Instant;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.JournalEntry;

import io.swagger.v3.oas.annotations.media.Schema;

public record JournalEntryResponse(
        @Schema(description = "Identifiant de la page") UUID id,
        @Schema(description = "Titre (vide si pas encore renseigné)") String title,
        @Schema(description = "Texte de la page") String content,
        @Schema(description = "Date de création") Instant createdAt,
        @Schema(description = "Date de dernière modification") Instant updatedAt) {

    static JournalEntryResponse from(JournalEntry entry) {
        return new JournalEntryResponse(
                entry.id(), entry.title(), entry.content(), entry.createdAt(), entry.updatedAt());
    }
}
