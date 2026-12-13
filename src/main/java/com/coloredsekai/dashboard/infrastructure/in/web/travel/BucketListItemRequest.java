package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record BucketListItemRequest(
        @Schema(description = "Label (200 characters max, may be empty)", example = "Voir les aurores boréales")
        @NotNull String label,

        @Schema(description = "Wish checked or not", example = "false")
        @NotNull Boolean done) {
}
