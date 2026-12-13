package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.Recipe;

import io.swagger.v3.oas.annotations.media.Schema;

public record RecipeResponse(
        @Schema(description = "Identifiant de la recette") UUID id,
        @Schema(description = "Titre (vide si pas encore écrit)") String title,
        @Schema(description = "breakfast, lunch, dinner ou snack") String mealType,
        @Schema(description = "Adresse de l'image (vide si aucune)") String imageUrl,
        @Schema(description = "Ingrédients, un par ligne") String ingredients,
        @Schema(description = "Étapes de préparation") String instructions) {

    static RecipeResponse from(Recipe recipe) {
        return new RecipeResponse(
                recipe.id(),
                recipe.title(),
                recipe.mealType().value(),
                recipe.imageUrl(),
                recipe.ingredients(),
                recipe.instructions());
    }
}
