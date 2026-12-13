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

    // PUT rather than POST: the day's state is set, so replaying the request gives the same result
    // (a "check/uncheck" toggle would not guarantee it)
    @PutMapping("/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Check or uncheck a habit for a day")
    @ApiResponse(responseCode = "204", description = "Day state saved")
    @ApiResponse(responseCode = "400", description = "Invalid request (date, ID or missing field)")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    @ApiResponse(responseCode = "409", description = "Habit archived")
    public void set(
            @PathVariable UUID habitId,
            @Parameter(description = "Day, format YYYY-MM-DD", example = "2026-12-08")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody SetHabitEntryRequest request) {
        setHabitEntry.set(new SetHabitEntryCommand(habitId, date, request.done()));
    }
}
