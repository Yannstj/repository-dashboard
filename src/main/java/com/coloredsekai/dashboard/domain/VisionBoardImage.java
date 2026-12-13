package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Une image du vision board : elle n'a pas de sens sans adresse
public record VisionBoardImage(UUID id, String imageUrl, int position) {

    public VisionBoardImage {
        Objects.requireNonNull(id, "Vision board image id must not be null");
        imageUrl = ImageUrls.checked(imageUrl == null ? "" : imageUrl);
        if (imageUrl.isEmpty()) {
            throw new IllegalArgumentException("Image URL must not be blank");
        }
    }
}
