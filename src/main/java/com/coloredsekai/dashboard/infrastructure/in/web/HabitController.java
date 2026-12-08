package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase.CreateHabitCommand;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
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
    private final ListActiveHabitsUseCase listActiveHabits;

    public HabitController(CreateHabitUseCase createHabit, ListActiveHabitsUseCase listActiveHabits) {
        this.createHabit = createHabit;
        this.listActiveHabits = listActiveHabits;
    }

    @GetMapping
    @Operation(summary = "Lister les habitudes actives, triées par position")
    @ApiResponse(responseCode = "200", description = "Liste des habitudes non archivées")
    public List<HabitResponse> listActive() {
        return listActiveHabits.listActive().stream().map(HabitResponse::from).toList();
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
