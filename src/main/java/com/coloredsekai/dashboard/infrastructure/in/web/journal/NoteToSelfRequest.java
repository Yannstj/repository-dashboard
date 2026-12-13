package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record NoteToSelfRequest(
        @Schema(description = "Note text (10000 characters max, may be empty)", example = "Parce que je le vaux bien")
        @NotNull String content) {
}
