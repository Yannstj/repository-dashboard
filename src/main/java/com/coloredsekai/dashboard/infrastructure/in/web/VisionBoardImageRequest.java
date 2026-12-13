package com.coloredsekai.dashboard.infrastructure.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record VisionBoardImageRequest(
        @Schema(description = "Adresse http(s) de l'image", example = "https://exemple.fr/collage.jpg")
        @NotNull String imageUrl) {
}
