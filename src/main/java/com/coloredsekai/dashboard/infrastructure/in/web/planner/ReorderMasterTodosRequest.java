package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record ReorderMasterTodosRequest(
        @Schema(description = "Task ids in the wanted order, without duplicates")
        @NotNull List<@NotNull UUID> ids) {
}
