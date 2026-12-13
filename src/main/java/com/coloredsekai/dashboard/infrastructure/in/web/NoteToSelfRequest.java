package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record NoteToSelfRequest(
        @Schema(description = "Texte de la note (10 000 caractères max, peut être vide)", example = "Parce que je le vaux bien")
        @NotNull String content) {
}
