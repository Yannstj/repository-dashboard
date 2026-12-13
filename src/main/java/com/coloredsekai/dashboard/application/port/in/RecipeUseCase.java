package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.MealType;
import com.coloredsekai.dashboard.domain.food.Recipe;

public interface RecipeUseCase {

    List<Recipe> list();

    Recipe get(UUID id);

    // Added at the end of the list
    UUID create(String title, MealType mealType, String imageUrl, String ingredients, String instructions);

    void update(UUID id, String title, MealType mealType, String imageUrl, String ingredients, String instructions);

    void delete(UUID id);
}
