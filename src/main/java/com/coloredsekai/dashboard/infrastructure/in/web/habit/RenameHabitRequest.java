package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RenameHabitRequest(
        @Schema(description = "New habit name (1 to 50 characters)", example = "Gym")
        @NotNull String name) {
}
