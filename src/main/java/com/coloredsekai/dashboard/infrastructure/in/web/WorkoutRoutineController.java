package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.WorkoutRoutineUseCase;
import com.coloredsekai.dashboard.domain.WeekDay;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/workout-routine")
@Tag(name = "Workout routine")
public class WorkoutRoutineController {

    private final WorkoutRoutineUseCase workoutRoutine;

    public WorkoutRoutineController(WorkoutRoutineUseCase workoutRoutine) {
        this.workoutRoutine = workoutRoutine;
    }

    @GetMapping
    @Operation(summary = "Lire le programme de la semaine", description = "Toujours sept jours, du lundi au dimanche")
    @ApiResponse(responseCode = "200", description = "Programme de chaque jour, vide si jamais rempli")
    public List<WorkoutDayResponse> get() {
        return workoutRoutine.get().stream().map(WorkoutDayResponse::from).toList();
    }

    @PutMapping("/{day}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Enregistrer le programme d'un jour", description = "Remplace l'emoji et le texte du jour")
    @ApiResponse(responseCode = "204", description = "Programme enregistré")
    @ApiResponse(responseCode = "400", description = "Jour inconnu, emoji ou texte invalide")
    public void save(
            @Parameter(description = "monday à sunday", example = "monday") @PathVariable String day,
            @Valid @RequestBody WorkoutDayRequest request) {
        workoutRoutine.save(WeekDay.fromValue(day), request.emoji(), request.text());
    }
}
