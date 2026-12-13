package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import com.coloredsekai.dashboard.domain.habit.Habit;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.HabitEntry;

import io.swagger.v3.oas.annotations.media.Schema;

public record HabitEntryResponse(
        @Schema(description = "Habit ID")
        UUID habitId,

        @Schema(description = "Day", example = "2026-12-08")
        LocalDate date,

        @Schema(description = "true = habit done that day")
        boolean done) {

    static HabitEntryResponse from(HabitEntry entry) {
        return new HabitEntryResponse(entry.habitId().value(), entry.date(), entry.done());
    }
}
