package com.coloredsekai.dashboard.domain.goal;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.util.Objects;
import java.util.UUID;

// A vision board image: it makes no sense without a URL
public record VisionBoardImage(UUID id, String imageUrl, int position) {

    public VisionBoardImage {
        Objects.requireNonNull(id, "Vision board image id must not be null");
        imageUrl = ImageUrls.checked(imageUrl == null ? "" : imageUrl);
        if (imageUrl.isEmpty()) {
            throw new IllegalArgumentException("Image URL must not be blank");
        }
    }
}
