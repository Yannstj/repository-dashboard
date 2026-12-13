package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.goal.Goal;

import io.swagger.v3.oas.annotations.media.Schema;

public record GoalResponse(
        @Schema(description = "Goal ID") UUID id,
        @Schema(description = "short_term or long_term") String horizon,
        @Schema(description = "Emoji (empty if none)") String emoji,
        @Schema(description = "Title") String title,
        @Schema(description = "Image URL (empty if none)") String imageUrl,
        @Schema(description = "not_started, getting_started, in_process, gaining_momentum, on_hold or accomplished")
        String status) {

    static GoalResponse from(Goal goal) {
        return new GoalResponse(
                goal.id(), goal.horizon().value(), goal.emoji(), goal.title(), goal.imageUrl(), goal.status().value());
    }
}
