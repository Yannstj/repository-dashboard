package com.coloredsekai.dashboard.infrastructure.in.web.food;

import com.coloredsekai.dashboard.domain.food.Recipe;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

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
import com.coloredsekai.dashboard.domain.food.MealType;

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
    @Operation(summary = "List recipes", description = "Without ingredients or steps, sorted by position")
    @ApiResponse(responseCode = "200", description = "Recipes")
    public List<RecipeSummaryResponse> list() {
        return recipes.list().stream().map(RecipeSummaryResponse::from).toList();
    }

    @GetMapping("/{recipeId}")
    @Operation(summary = "Read a recipe")
    @ApiResponse(responseCode = "200", description = "Full recipe")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Recipe not found")
    public RecipeResponse get(@PathVariable UUID recipeId) {
        return RecipeResponse.from(recipes.get(recipeId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a recipe to the end of the list")
    @ApiResponse(responseCode = "201", description = "Recipe created")
    @ApiResponse(responseCode = "400", description = "Invalid title, type, image, ingredients or steps")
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
    @Operation(summary = "Update a recipe", description = "Replaces all its fields")
    @ApiResponse(responseCode = "204", description = "Recipe updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, title, type, image, ingredients or steps")
    @ApiResponse(responseCode = "404", description = "Recipe not found")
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
    @Operation(summary = "Delete a recipe")
    @ApiResponse(responseCode = "204", description = "Recipe deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Recipe not found")
    public void delete(@PathVariable UUID recipeId) {
        recipes.delete(recipeId);
    }
}
