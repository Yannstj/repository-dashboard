package com.coloredsekai.dashboard.domain.shared;

import java.util.Objects;
import java.util.regex.Pattern;

// Rule shared by images referenced by URL: an http(s) address of reasonable size
public final class ImageUrls {

    public static final int MAX_LENGTH = 2000;
    private static final Pattern HTTP_URL = Pattern.compile("https?://\\S+");

    private ImageUrls() {
    }

    // An empty string stays valid: it means "no image"
    public static String checked(String imageUrl) {
        Objects.requireNonNull(imageUrl, "Image URL must not be null");
        String url = imageUrl.strip();
        if (url.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Image URL must not exceed " + MAX_LENGTH + " characters");
        }
        if (!url.isEmpty() && !HTTP_URL.matcher(url).matches()) {
            throw new IllegalArgumentException("Image URL must start with http:// or https://");
        }
        return url;
    }
}
