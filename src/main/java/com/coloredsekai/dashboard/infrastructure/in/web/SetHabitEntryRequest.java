package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record SetHabitEntryRequest(
        @Schema(description = "true = habit done that day, false = not done", example = "true")
        @NotNull Boolean done) {
}
