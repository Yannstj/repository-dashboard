package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.Recipe;

public interface RecipeRepository {

    // Creates the recipe if its id is unknown, updates it otherwise (upsert)
    void save(Recipe recipe);

    Optional<Recipe> findById(UUID id);

    // Sorted by position
    List<Recipe> findAll();

    int nextPosition();

    void delete(UUID id);
}
