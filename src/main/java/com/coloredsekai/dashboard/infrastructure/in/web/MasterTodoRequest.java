package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MasterTodoRequest(
        @Schema(description = "Libellé (200 caractères max, peut être vide)", example = "Appeler la banque")
        @NotNull String label,

        @Schema(description = "Tâche cochée ou non", example = "false")
        @NotNull Boolean done) {
}
