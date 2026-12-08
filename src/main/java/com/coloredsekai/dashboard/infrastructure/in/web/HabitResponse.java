package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.Habit;

import io.swagger.v3.oas.annotations.media.Schema;

public record HabitResponse(
        @Schema(description = "Identifiant de l'habitude")
        UUID id,

        @Schema(description = "Nom de l'habitude", example = "Sport")
        String name,

        @Schema(description = "Place de l'habitude dans la grille", example = "1")
        int position) {

    static HabitResponse from(Habit habit) {
        return new HabitResponse(habit.id().value(), habit.name().value(), habit.position());
    }
}
