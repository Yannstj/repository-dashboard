package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record GroceryItemRequest(
        @Schema(description = "Libellé de l'article (200 caractères max, peut être vide)", example = "Tomates")
        @NotNull String label,

        @Schema(description = "Article coché (déjà acheté)", example = "false")
        @NotNull Boolean done) {
}
