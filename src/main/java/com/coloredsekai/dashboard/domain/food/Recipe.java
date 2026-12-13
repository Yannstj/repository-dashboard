package com.coloredsekai.dashboard.domain.food;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.util.Objects;
import java.util.UUID;

// A recipe: the title may stay empty while writing; ingredients are a text with one per line
public record Recipe(
        UUID id,
        String title,
        MealType mealType,
        String imageUrl,
        String ingredients,
        String instructions,
        int position) {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_INGREDIENTS_LENGTH = 5_000;
    public static final int MAX_INSTRUCTIONS_LENGTH = 20_000;

    public Recipe {
        Objects.requireNonNull(id, "Recipe id must not be null");
        Objects.requireNonNull(mealType, "Meal type must not be null");
        title = title == null ? "" : title.strip();
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
        imageUrl = ImageUrls.checked(imageUrl == null ? "" : imageUrl);
        ingredients = ingredients == null ? "" : ingredients;
        if (ingredients.length() > MAX_INGREDIENTS_LENGTH) {
            throw new IllegalArgumentException("Ingredients must not exceed " + MAX_INGREDIENTS_LENGTH + " characters");
        }
        instructions = instructions == null ? "" : instructions;
        if (instructions.length() > MAX_INSTRUCTIONS_LENGTH) {
            throw new IllegalArgumentException(
                    "Instructions must not exceed " + MAX_INSTRUCTIONS_LENGTH + " characters");
        }
    }
}
