package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record HabitEntryRequest(
        @Schema(description = "true = habit done that day, false = not done", example = "true")
        @NotNull Boolean done) {
}
