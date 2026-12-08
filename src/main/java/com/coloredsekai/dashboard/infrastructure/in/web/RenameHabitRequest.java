package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RenameHabitRequest(
        @Schema(description = "Nouveau nom de l'habitude (1 à 50 caractères)", example = "Gym")
        @NotNull String name) {
}
