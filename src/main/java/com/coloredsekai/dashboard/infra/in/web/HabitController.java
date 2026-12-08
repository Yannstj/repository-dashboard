package com.coloredsekai.dashboard.infra.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase.CreateHabitCommand;
import com.coloredsekai.dashboard.domain.HabitId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/habits")
@Tag(name = "Habits")
public class HabitController {

    private final CreateHabitUseCase createHabit;

    public HabitController(CreateHabitUseCase createHabit) {
        this.createHabit = createHabit;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une habitude")
    @ApiResponse(responseCode = "201", description = "Habitude créée")
    @ApiResponse(responseCode = "400", description = "Nom ou requête invalide")
    public CreateHabitResponse create(@Valid @RequestBody CreateHabitRequest request) {
        HabitId id = createHabit.create(new CreateHabitCommand(request.name(), request.position()));
        return new CreateHabitResponse(id.value());
    }
}
