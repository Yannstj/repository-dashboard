package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.goal.VisionBoardImage;

import io.swagger.v3.oas.annotations.media.Schema;

public record VisionBoardImageResponse(
        @Schema(description = "Image ID") UUID id,
        @Schema(description = "Image URL") String imageUrl) {

    static VisionBoardImageResponse from(VisionBoardImage image) {
        return new VisionBoardImageResponse(image.id(), image.imageUrl());
    }
}
