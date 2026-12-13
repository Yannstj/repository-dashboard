package com.coloredsekai.dashboard.infrastructure.in.web;

import com.coloredsekai.dashboard.domain.WorkoutDay;

import io.swagger.v3.oas.annotations.media.Schema;

public record WorkoutDayResponse(
        @Schema(description = "monday à sunday", example = "monday") String day,
        @Schema(description = "Emoji (vide si aucun)") String emoji,
        @Schema(description = "Programme du jour (vide si aucun)") String text) {

    static WorkoutDayResponse from(WorkoutDay workoutDay) {
        return new WorkoutDayResponse(workoutDay.day().value(), workoutDay.emoji(), workoutDay.text());
    }
}
