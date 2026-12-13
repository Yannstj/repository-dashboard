package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateMasterTodoRequest(
        @Schema(description = "Label (200 characters max, may be empty)", example = "Appeler la banque")
        @NotNull String label) {
}
