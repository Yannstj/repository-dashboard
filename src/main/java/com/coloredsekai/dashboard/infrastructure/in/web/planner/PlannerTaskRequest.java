package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PlannerTaskRequest(
        @Schema(description = "Label (200 characters max, may be empty)", example = "Lire 20 min")
        @NotNull String label,

        @Schema(description = "Task checked or not", example = "false")
        @NotNull Boolean done) {
}
