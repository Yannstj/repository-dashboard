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

import com.coloredsekai.dashboard.application.port.in.PriorityHabitUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/priority-habits")
@Tag(name = "Priority habits")
public class PriorityHabitController {

    private final PriorityHabitUseCase priorityHabits;

    public PriorityHabitController(PriorityHabitUseCase priorityHabits) {
        this.priorityHabits = priorityHabits;
    }

    @GetMapping
    @Operation(summary = "Lister les habitudes prioritaires")
    @ApiResponse(responseCode = "200", description = "Habitudes triées par position")
    public List<PriorityHabitResponse> list() {
        return priorityHabits.list().stream().map(PriorityHabitResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une habitude prioritaire en fin de liste")
    @ApiResponse(responseCode = "201", description = "Habitude créée")
    @ApiResponse(responseCode = "400", description = "Emoji ou texte invalide")
    public CreatedResponse create(@Valid @RequestBody PriorityHabitRequest request) {
        return new CreatedResponse(priorityHabits.create(request.emoji(), request.text()));
    }

    @PutMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une habitude prioritaire", description = "Remplace l'emoji et le texte")
    @ApiResponse(responseCode = "204", description = "Habitude modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant, emoji ou texte invalide")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    public void update(@PathVariable UUID habitId, @Valid @RequestBody PriorityHabitRequest request) {
        priorityHabits.update(habitId, request.emoji(), request.text());
    }

    @DeleteMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une habitude prioritaire")
    @ApiResponse(responseCode = "204", description = "Habitude supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    public void delete(@PathVariable UUID habitId) {
        priorityHabits.delete(habitId);
    }
}
