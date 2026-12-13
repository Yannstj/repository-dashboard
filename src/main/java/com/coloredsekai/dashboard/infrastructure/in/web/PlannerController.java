package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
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

import com.coloredsekai.dashboard.application.port.in.PlannerUseCase;
import com.coloredsekai.dashboard.domain.PlannerDay;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/planner")
@Tag(name = "Planner")
public class PlannerController {

    private final PlannerUseCase planner;

    public PlannerController(PlannerUseCase planner) {
        this.planner = planner;
    }

    @GetMapping("/weeks/{weekStart}")
    @Operation(
            summary = "Lire la semaine du Planner",
            description = "Une semaine sans contenu renvoie deux listes vides")
    @ApiResponse(responseCode = "200", description = "Tâches et temps forts de la semaine, triés par jour puis position")
    @ApiResponse(responseCode = "400", description = "Date invalide ou qui n'est pas un lundi")
    public WeekPlanResponse week(
            @Parameter(description = "Lundi de la semaine, format AAAA-MM-JJ", example = "2026-12-07")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        return WeekPlanResponse.from(planner.week(weekStart));
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une tâche en fin de journée")
    @ApiResponse(responseCode = "201", description = "Tâche créée")
    @ApiResponse(responseCode = "400", description = "Semaine, jour ou libellé invalide")
    public CreatedResponse createTask(@Valid @RequestBody PlannerTaskRequests.Create request) {
        return new CreatedResponse(
                planner.addTask(request.weekStart(), PlannerDay.fromValue(request.day()), request.label()));
    }

    @PutMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une tâche", description = "Remplace le libellé et l'état coché")
    @ApiResponse(responseCode = "204", description = "Tâche modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant, libellé ou état invalide")
    @ApiResponse(responseCode = "404", description = "Tâche inconnue")
    public void updateTask(@PathVariable UUID taskId, @Valid @RequestBody PlannerTaskRequests.Update request) {
        planner.updateTask(taskId, request.label(), request.done());
    }

    @DeleteMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une tâche")
    @ApiResponse(responseCode = "204", description = "Tâche supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Tâche inconnue")
    public void deleteTask(@PathVariable UUID taskId) {
        planner.deleteTask(taskId);
    }

    @PostMapping("/highlights")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un temps fort en fin de journée")
    @ApiResponse(responseCode = "201", description = "Temps fort créé")
    @ApiResponse(responseCode = "400", description = "Semaine, jour, emoji ou texte invalide")
    public CreatedResponse createHighlight(@Valid @RequestBody PlannerHighlightRequests.Create request) {
        return new CreatedResponse(planner.addHighlight(
                request.weekStart(), PlannerDay.fromValue(request.day()), request.emoji(), request.text()));
    }

    @PutMapping("/highlights/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier un temps fort", description = "Remplace l'emoji et le texte")
    @ApiResponse(responseCode = "204", description = "Temps fort modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, emoji ou texte invalide")
    @ApiResponse(responseCode = "404", description = "Temps fort inconnu")
    public void updateHighlight(
            @PathVariable UUID highlightId, @Valid @RequestBody PlannerHighlightRequests.Update request) {
        planner.updateHighlight(highlightId, request.emoji(), request.text());
    }

    @DeleteMapping("/highlights/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un temps fort")
    @ApiResponse(responseCode = "204", description = "Temps fort supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Temps fort inconnu")
    public void deleteHighlight(@PathVariable UUID highlightId) {
        planner.deleteHighlight(highlightId);
    }
}
