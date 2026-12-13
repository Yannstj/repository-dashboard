package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.PriorityHabit;

import io.swagger.v3.oas.annotations.media.Schema;

public record PriorityHabitResponse(
        @Schema(description = "Priority habit ID") UUID id,
        @Schema(description = "Emoji") String emoji,
        @Schema(description = "Text") String text) {

    static PriorityHabitResponse from(PriorityHabit habit) {
        return new PriorityHabitResponse(habit.id(), habit.emoji(), habit.text());
    }
}
