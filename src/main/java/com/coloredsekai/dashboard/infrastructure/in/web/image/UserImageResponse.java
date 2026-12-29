package com.coloredsekai.dashboard.infrastructure.in.web.image;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.image.UserImage;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserImageResponse(
        @Schema(description = "Image ID, used to read its content") UUID id,
        @Schema(description = "banner, banner_sand, banner_dark or profile") String kind) {

    static UserImageResponse from(UserImage image) {
        return new UserImageResponse(image.id(), image.kind().value());
    }
}
