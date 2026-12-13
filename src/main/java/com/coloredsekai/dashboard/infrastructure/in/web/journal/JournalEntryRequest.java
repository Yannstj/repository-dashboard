package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record JournalEntryRequest(
        @Schema(description = "Title (200 characters max, may be empty)", example = "Une bonne journée")
        @NotNull String title,

        @Schema(description = "Page text (100000 characters max, may be empty)")
        @NotNull String content) {
}
