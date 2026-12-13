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

import com.coloredsekai.dashboard.application.port.in.MealPlanUseCase;
import com.coloredsekai.dashboard.domain.MealType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/meal-ideas")
@Tag(name = "Meal plan")
public class MealPlanController {

    private final MealPlanUseCase mealPlan;

    public MealPlanController(MealPlanUseCase mealPlan) {
        this.mealPlan = mealPlan;
    }

    @GetMapping
    @Operation(summary = "Lister les idées de repas", description = "Tous types confondus, triées par position")
    @ApiResponse(responseCode = "200", description = "Idées de repas")
    public List<MealIdeaResponse> list() {
        return mealPlan.list().stream().map(MealIdeaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une idée de repas en fin de liste")
    @ApiResponse(responseCode = "201", description = "Idée créée")
    @ApiResponse(responseCode = "400", description = "Type ou nom invalide")
    public CreatedResponse create(@Valid @RequestBody CreateMealIdeaRequest request) {
        return new CreatedResponse(mealPlan.create(MealType.fromValue(request.mealType()), request.name()));
    }

    @PutMapping("/{mealIdeaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Renommer une idée de repas")
    @ApiResponse(responseCode = "204", description = "Idée modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant ou nom invalide")
    @ApiResponse(responseCode = "404", description = "Idée inconnue")
    public void update(@PathVariable UUID mealIdeaId, @Valid @RequestBody MealIdeaRequest request) {
        mealPlan.update(mealIdeaId, request.name());
    }

    @DeleteMapping("/{mealIdeaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une idée de repas")
    @ApiResponse(responseCode = "204", description = "Idée supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Idée inconnue")
    public void delete(@PathVariable UUID mealIdeaId) {
        mealPlan.delete(mealIdeaId);
    }
}
