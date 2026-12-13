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

import com.coloredsekai.dashboard.application.port.in.GoalUseCase;
import com.coloredsekai.dashboard.domain.GoalHorizon;
import com.coloredsekai.dashboard.domain.GoalStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/goals")
@Tag(name = "Goals")
public class GoalController {

    private final GoalUseCase goals;

    public GoalController(GoalUseCase goals) {
        this.goals = goals;
    }

    @GetMapping
    @Operation(summary = "Lister les objectifs", description = "Court et long terme, triés par position")
    @ApiResponse(responseCode = "200", description = "Objectifs")
    public List<GoalResponse> list() {
        return goals.list().stream().map(GoalResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un objectif en fin de liste")
    @ApiResponse(responseCode = "201", description = "Objectif créé")
    @ApiResponse(responseCode = "400", description = "Horizon, emoji, titre, image ou statut invalide")
    public CreatedResponse create(@Valid @RequestBody GoalRequest request) {
        return new CreatedResponse(goals.create(
                GoalHorizon.fromValue(request.horizon()),
                request.emoji(),
                request.title(),
                request.imageUrl(),
                status(request.status())));
    }

    @PutMapping("/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier un objectif", description = "Remplace tous ses champs")
    @ApiResponse(responseCode = "204", description = "Objectif modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, horizon, emoji, titre, image ou statut invalide")
    @ApiResponse(responseCode = "404", description = "Objectif inconnu")
    public void update(@PathVariable UUID goalId, @Valid @RequestBody GoalRequest request) {
        goals.update(
                goalId,
                GoalHorizon.fromValue(request.horizon()),
                request.emoji(),
                request.title(),
                request.imageUrl(),
                status(request.status()));
    }

    @DeleteMapping("/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un objectif")
    @ApiResponse(responseCode = "204", description = "Objectif supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Objectif inconnu")
    public void delete(@PathVariable UUID goalId) {
        goals.delete(goalId);
    }

    private static GoalStatus status(String value) {
        return value == null ? GoalStatus.NOT_STARTED : GoalStatus.fromValue(value);
    }
}
