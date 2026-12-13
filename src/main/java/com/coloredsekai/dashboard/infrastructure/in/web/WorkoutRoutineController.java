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
    @Operation(summary = "Read the week's program", description = "Always seven days, Monday to Sunday")
    @ApiResponse(responseCode = "200", description = "Each day's program, empty if never filled in")
    public List<WorkoutDayResponse> get() {
        return workoutRoutine.get().stream().map(WorkoutDayResponse::from).toList();
    }

    @PutMapping("/{day}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Save a day's program", description = "Replaces the day's emoji and text")
    @ApiResponse(responseCode = "204", description = "Program saved")
    @ApiResponse(responseCode = "400", description = "Unknown day, invalid emoji or text")
    public void save(
            @Parameter(description = "monday to sunday", example = "monday") @PathVariable String day,
            @Valid @RequestBody WorkoutDayRequest request) {
        workoutRoutine.save(WeekDay.fromValue(day), request.emoji(), request.text());
    }
}
