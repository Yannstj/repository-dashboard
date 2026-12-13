package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Recipe;

public interface RecipeRepository {

    // Crée la recette si son id est inconnu, la met à jour sinon (upsert)
    void save(Recipe recipe);

    Optional<Recipe> findById(UUID id);

    // Triées par position
    List<Recipe> findAll();

    int nextPosition();

    void delete(UUID id);
}
