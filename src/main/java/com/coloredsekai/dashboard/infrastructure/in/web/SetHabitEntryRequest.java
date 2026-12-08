package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record SetHabitEntryRequest(
        @Schema(description = "true = habitude faite ce jour-là, false = non faite", example = "true")
        @NotNull Boolean done) {
}
