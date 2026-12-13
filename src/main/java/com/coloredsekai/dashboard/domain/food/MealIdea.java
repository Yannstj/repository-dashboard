package com.coloredsekai.dashboard.domain.food;

import java.util.Objects;
import java.util.UUID;

// A meal idea of the plan: the name may be empty, the row is created first, then written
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
