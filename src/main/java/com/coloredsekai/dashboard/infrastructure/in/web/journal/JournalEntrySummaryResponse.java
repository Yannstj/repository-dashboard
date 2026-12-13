package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import java.time.Instant;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.journal.JournalEntry;

import io.swagger.v3.oas.annotations.media.Schema;

// The list does not carry the text: it is only loaded when a page is opened
public record JournalEntrySummaryResponse(
        @Schema(description = "Page ID") UUID id,
        @Schema(description = "Title (empty if not filled in yet)") String title,
        @Schema(description = "Creation date") Instant createdAt,
        @Schema(description = "Last modification date") Instant updatedAt) {

    static JournalEntrySummaryResponse from(JournalEntry entry) {
        return new JournalEntrySummaryResponse(entry.id(), entry.title(), entry.createdAt(), entry.updatedAt());
    }
}
