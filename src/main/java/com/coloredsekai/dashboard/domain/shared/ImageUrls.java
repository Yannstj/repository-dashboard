package com.coloredsekai.dashboard.domain.shared;

import java.util.Objects;

// Rule shared by images referenced by URL: an http(s) address of reasonable size
public final class ImageUrls {

    public static final int MAX_LENGTH = 2000;

    private ImageUrls() {
    }

    // An empty string stays valid: it means "no image"
    public static String checked(String imageUrl) {
        Objects.requireNonNull(imageUrl, "Image URL must not be null");
        String url = imageUrl.strip();
        if (url.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Image URL must not exceed " + MAX_LENGTH + " characters");
        }
        if (!url.isEmpty() && !url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("Image URL must start with http:// or https://");
        }
        return url;
    }
}
