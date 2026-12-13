package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.Habit;

import io.swagger.v3.oas.annotations.media.Schema;

public record HabitResponse(
        @Schema(description = "Habit ID")
        UUID id,

        @Schema(description = "Habit name", example = "Sport")
        String name,

        @Schema(description = "Habit position in the grid", example = "1")
        int position,

        @Schema(description = "Habit category", example = "tracker")
        String category) {

    static HabitResponse from(Habit habit) {
        return new HabitResponse(
                habit.id().value(), habit.name().value(), habit.position(), habit.category().value());
    }
}
