package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.RecipeUseCase;
import com.coloredsekai.dashboard.domain.MealType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/recipes")
@Tag(name = "Recipes")
public class RecipeController {

    private final RecipeUseCase recipes;

    public RecipeController(RecipeUseCase recipes) {
        this.recipes = recipes;
    }

    @GetMapping
    @Operation(summary = "Lister les recettes", description = "Sans les ingrédients ni les étapes, triées par position")
    @ApiResponse(responseCode = "200", description = "Recettes")
    public List<RecipeSummaryResponse> list() {
        return recipes.list().stream().map(RecipeSummaryResponse::from).toList();
    }

    @GetMapping("/{recipeId}")
    @Operation(summary = "Lire une recette")
    @ApiResponse(responseCode = "200", description = "Recette complète")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Recette inconnue")
    public RecipeResponse get(@PathVariable UUID recipeId) {
        return RecipeResponse.from(recipes.get(recipeId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une recette en fin de liste")
    @ApiResponse(responseCode = "201", description = "Recette créée")
    @ApiResponse(responseCode = "400", description = "Titre, type, image, ingrédients ou étapes invalides")
    public CreatedResponse create(@Valid @RequestBody RecipeRequest request) {
        return new CreatedResponse(recipes.create(
                request.title(),
                MealType.fromValue(request.mealType()),
                request.imageUrl(),
                request.ingredients(),
                request.instructions()));
    }

    @PutMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une recette", description = "Remplace tous ses champs")
    @ApiResponse(responseCode = "204", description = "Recette modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant, titre, type, image, ingrédients ou étapes invalides")
    @ApiResponse(responseCode = "404", description = "Recette inconnue")
    public void update(@PathVariable UUID recipeId, @Valid @RequestBody RecipeRequest request) {
        recipes.update(
                recipeId,
                request.title(),
                MealType.fromValue(request.mealType()),
                request.imageUrl(),
                request.ingredients(),
                request.instructions());
    }

    @DeleteMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une recette")
    @ApiResponse(responseCode = "204", description = "Recette supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Recette inconnue")
    public void delete(@PathVariable UUID recipeId) {
        recipes.delete(recipeId);
    }
}
