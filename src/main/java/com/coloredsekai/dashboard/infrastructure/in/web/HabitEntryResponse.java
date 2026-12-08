package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.HabitEntry;

import io.swagger.v3.oas.annotations.media.Schema;

public record HabitEntryResponse(
        @Schema(description = "Identifiant de l'habitude")
        UUID habitId,

        @Schema(description = "Jour concerné", example = "2026-12-08")
        LocalDate date,

        @Schema(description = "true = habitude faite ce jour-là")
        boolean done) {

    static HabitEntryResponse from(HabitEntry entry) {
        return new HabitEntryResponse(entry.habitId().value(), entry.date(), entry.done());
    }
}
