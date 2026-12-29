package com.coloredsekai.dashboard.domain.image;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// What is known about an uploaded image; the bytes themselves are handled by the image storage
public record UserImage(UUID id, ImageKind kind, String contentType, int sizeBytes, Instant createdAt) {

    public static final int MAX_SIZE_BYTES = 5 * 1024 * 1024;

    public UserImage {
        Objects.requireNonNull(id, "Image id must not be null");
        Objects.requireNonNull(kind, "Image kind must not be null");
        Objects.requireNonNull(contentType, "Content type must not be null");
        Objects.requireNonNull(createdAt, "Creation date must not be null");
    }

    // Rejects what is not a supported image, whatever its name says
    public static UserImage create(ImageKind kind, byte[] content, Instant now) {
        Objects.requireNonNull(content, "Image content must not be null");
        if (content.length == 0) {
            throw new IllegalArgumentException("Image must not be empty");
        }
        if (content.length > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Image must not exceed 5 MB");
        }
        ImageFormat format = ImageFormat.detect(content)
                .orElseThrow(() -> new IllegalArgumentException("Image must be a JPEG, PNG, WebP or AVIF file"));
        return new UserImage(UUID.randomUUID(), kind, format.contentType(), content.length, now);
    }
}
