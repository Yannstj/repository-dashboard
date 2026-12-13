package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateBucketListItemRequest(
        @Schema(description = "Label (200 characters max, may be empty)", example = "Voir les aurores boréales")
        @NotNull String label) {
}
