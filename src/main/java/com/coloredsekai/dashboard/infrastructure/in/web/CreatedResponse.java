package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreatedResponse(
        @Schema(description = "Identifiant de la ressource créée")
        UUID id) {
}
