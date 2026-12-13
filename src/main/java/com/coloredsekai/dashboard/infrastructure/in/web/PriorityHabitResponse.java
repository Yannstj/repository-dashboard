package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.PriorityHabit;

import io.swagger.v3.oas.annotations.media.Schema;

public record PriorityHabitResponse(
        @Schema(description = "Identifiant de l'habitude prioritaire") UUID id,
        @Schema(description = "Emoji") String emoji,
        @Schema(description = "Texte") String text) {

    static PriorityHabitResponse from(PriorityHabit habit) {
        return new PriorityHabitResponse(habit.id(), habit.emoji(), habit.text());
    }
}
