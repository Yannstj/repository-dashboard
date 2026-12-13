package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Une idée de repas du plan : le nom peut être vide, on crée la ligne d'abord, on écrit ensuite
public record MealIdea(UUID id, MealType type, String name, int position) {

    public static final int MAX_NAME_LENGTH = 200;

    public MealIdea {
        Objects.requireNonNull(id, "Meal idea id must not be null");
        Objects.requireNonNull(type, "Meal type must not be null");
        name = name == null ? "" : name;
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
    }
}
