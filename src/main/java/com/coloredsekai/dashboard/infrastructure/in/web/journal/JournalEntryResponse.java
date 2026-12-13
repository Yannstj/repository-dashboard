package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import java.time.Instant;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.journal.JournalEntry;

import io.swagger.v3.oas.annotations.media.Schema;

public record JournalEntryResponse(
        @Schema(description = "Page ID") UUID id,
        @Schema(description = "Title (empty if not filled in yet)") String title,
        @Schema(description = "Page text") String content,
        @Schema(description = "Creation date") Instant createdAt,
        @Schema(description = "Last modification date") Instant updatedAt) {

    static JournalEntryResponse from(JournalEntry entry) {
        return new JournalEntryResponse(
                entry.id(), entry.title(), entry.content(), entry.createdAt(), entry.updatedAt());
    }
}
