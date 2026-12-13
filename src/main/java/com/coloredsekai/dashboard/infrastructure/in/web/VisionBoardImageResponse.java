package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.VisionBoardImage;

import io.swagger.v3.oas.annotations.media.Schema;

public record VisionBoardImageResponse(
        @Schema(description = "Identifiant de l'image") UUID id,
        @Schema(description = "Adresse de l'image") String imageUrl) {

    static VisionBoardImageResponse from(VisionBoardImage image) {
        return new VisionBoardImageResponse(image.id(), image.imageUrl());
    }
}
