package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Un article de la liste de courses : le nom peut être vide, on crée la ligne d'abord, on écrit ensuite
public record GroceryItem(UUID id, GroceryCategory category, String label, boolean done, int position) {

    public static final int MAX_LABEL_LENGTH = 200;

    public GroceryItem {
        Objects.requireNonNull(id, "Grocery item id must not be null");
        Objects.requireNonNull(category, "Grocery category must not be null");
        label = label == null ? "" : label;
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must not exceed " + MAX_LABEL_LENGTH + " characters");
        }
    }
}
