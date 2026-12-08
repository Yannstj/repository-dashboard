package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateHabitResponse(
        @Schema(description = "Identifiant de l'habitude créée")
        UUID id) {
}
