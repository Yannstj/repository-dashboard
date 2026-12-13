package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreatedResponse(
        @Schema(description = "ID of the created resource")
        UUID id) {
}
