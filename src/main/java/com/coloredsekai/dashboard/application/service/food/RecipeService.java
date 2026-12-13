package com.coloredsekai.dashboard.application.service.food;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.RecipeUseCase;
import com.coloredsekai.dashboard.application.port.out.RecipeRepository;
import com.coloredsekai.dashboard.domain.food.MealType;
import com.coloredsekai.dashboard.domain.food.Recipe;

public class RecipeService implements RecipeUseCase {

    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Override
    public List<Recipe> list() {
        return recipeRepository.findAll();
    }

    @Override
    public Recipe get(UUID id) {
        return recipeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recipe", id));
    }

    @Override
    public UUID create(String title, MealType mealType, String imageUrl, String ingredients, String instructions) {
        Recipe recipe = new Recipe(
                UUID.randomUUID(), title, mealType, imageUrl, ingredients, instructions, recipeRepository.nextPosition());
        recipeRepository.save(recipe);
        return recipe.id();
    }

    @Override
    public void update(
            UUID id, String title, MealType mealType, String imageUrl, String ingredients, String instructions) {
        Recipe existing = get(id);
        recipeRepository.save(
                new Recipe(id, title, mealType, imageUrl, ingredients, instructions, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        get(id);
        recipeRepository.delete(id);
    }
}
