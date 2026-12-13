package com.coloredsekai.dashboard.domain;

import java.util.Objects;

// Règle commune aux images référencées par URL : une adresse http(s) de taille raisonnable
final class ImageUrls {

    static final int MAX_LENGTH = 2000;

    private ImageUrls() {
    }

    // Une chaîne vide reste valide : elle signifie « pas d'image »
    static String checked(String imageUrl) {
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
