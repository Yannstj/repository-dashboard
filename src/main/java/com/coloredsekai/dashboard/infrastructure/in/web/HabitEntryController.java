package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase.SetHabitEntryCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/habits/{habitId}/entries")
@Tag(name = "Habit entries")
public class HabitEntryController {

    private final SetHabitEntryUseCase setHabitEntry;

    public HabitEntryController(SetHabitEntryUseCase setHabitEntry) {
        this.setHabitEntry = setHabitEntry;
    }

    // PUT et non POST : on fixe l'état du jour, donc rejouer la requête donne le même résultat
    // (une bascule « cocher/décocher » ne le garantirait pas)
    @PutMapping("/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cocher ou décocher une habitude pour un jour")
    @ApiResponse(responseCode = "204", description = "État du jour enregistré")
    @ApiResponse(responseCode = "400", description = "Requête invalide (date, identifiant ou champ manquant)")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    @ApiResponse(responseCode = "409", description = "Habitude archivée")
    public void set(
            @PathVariable UUID habitId,
            @Parameter(description = "Jour concerné, format AAAA-MM-JJ", example = "2026-12-08")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody SetHabitEntryRequest request) {
        setHabitEntry.set(new SetHabitEntryCommand(habitId, date, request.done()));
    }
}
