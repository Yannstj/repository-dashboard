package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.Goal;

import io.swagger.v3.oas.annotations.media.Schema;

public record GoalResponse(
        @Schema(description = "Identifiant de l'objectif") UUID id,
        @Schema(description = "short_term ou long_term") String horizon,
        @Schema(description = "Emoji (vide si aucun)") String emoji,
        @Schema(description = "Titre") String title,
        @Schema(description = "Adresse de l'image (vide si aucune)") String imageUrl,
        @Schema(description = "not_started, getting_started, in_process, gaining_momentum, on_hold ou accomplished")
        String status) {

    static GoalResponse from(Goal goal) {
        return new GoalResponse(
                goal.id(), goal.horizon().value(), goal.emoji(), goal.title(), goal.imageUrl(), goal.status().value());
    }
}
