package com.coloredsekai.dashboard.infrastructure.in.web.food;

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

import com.coloredsekai.dashboard.application.port.in.MealIdeaUseCase;
import com.coloredsekai.dashboard.domain.food.MealType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/meal-ideas")
@Tag(name = "Meal ideas")
public class MealIdeaController {

    private final MealIdeaUseCase mealIdeas;

    public MealIdeaController(MealIdeaUseCase mealIdeas) {
        this.mealIdeas = mealIdeas;
    }

    @GetMapping
    @Operation(summary = "List meal ideas", description = "All types, sorted by position")
    @ApiResponse(responseCode = "200", description = "Meal ideas")
    public List<MealIdeaResponse> list() {
        return mealIdeas.list().stream().map(MealIdeaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a meal idea to the end of the list")
    @ApiResponse(responseCode = "201", description = "Idea created")
    @ApiResponse(responseCode = "400", description = "Invalid type or name")
    public CreatedResponse create(@Valid @RequestBody CreateMealIdeaRequest request) {
        return new CreatedResponse(mealIdeas.create(MealType.fromValue(request.mealType()), request.name()));
    }

    @PutMapping("/{mealIdeaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Rename a meal idea")
    @ApiResponse(responseCode = "204", description = "Idea updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID or name")
    @ApiResponse(responseCode = "404", description = "Idea not found")
    public void update(@PathVariable UUID mealIdeaId, @Valid @RequestBody MealIdeaRequest request) {
        mealIdeas.update(mealIdeaId, request.name());
    }

    @DeleteMapping("/{mealIdeaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a meal idea")
    @ApiResponse(responseCode = "204", description = "Idea deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Idea not found")
    public void delete(@PathVariable UUID mealIdeaId) {
        mealIdeas.delete(mealIdeaId);
    }
}
