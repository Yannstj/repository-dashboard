package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record VisionBoardImageRequest(
        @Schema(description = "http(s) image URL", example = "https://exemple.fr/collage.jpg")
        @NotNull String imageUrl) {
}
