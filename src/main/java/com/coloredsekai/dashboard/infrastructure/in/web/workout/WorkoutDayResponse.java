package com.coloredsekai.dashboard.infrastructure.in.web.workout;

import com.coloredsekai.dashboard.domain.workout.WorkoutDay;

import io.swagger.v3.oas.annotations.media.Schema;

public record WorkoutDayResponse(
        @Schema(description = "monday to sunday", example = "monday") String day,
        @Schema(description = "Emoji (empty if none)") String emoji,
        @Schema(description = "Day's program (empty if none)") String text) {

    static WorkoutDayResponse from(WorkoutDay workoutDay) {
        return new WorkoutDayResponse(workoutDay.day().value(), workoutDay.emoji(), workoutDay.text());
    }
}
