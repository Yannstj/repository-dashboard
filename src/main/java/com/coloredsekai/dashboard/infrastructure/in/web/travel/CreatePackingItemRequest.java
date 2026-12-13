package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreatePackingItemRequest(
        @Schema(description = "Label (200 characters max, may be empty)", example = "Chargeur")
        @NotNull String label,

        @Schema(description = "Notes (500 characters max), empty by default", example = "Prise type G")
        String notes) {
}
