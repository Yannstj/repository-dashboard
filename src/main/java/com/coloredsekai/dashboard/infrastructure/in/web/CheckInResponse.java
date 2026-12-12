package com.coloredsekai.dashboard.infrastructure.in.web;

import com.coloredsekai.dashboard.domain.DailyCheckIn;

import io.swagger.v3.oas.annotations.media.Schema;

public record CheckInResponse(
        @Schema(description = "Gratitude du jour (vide si rien n'a été saisi)") String gratitude,
        @Schema(description = "Affirmation du jour") String affirmation,
        @Schema(description = "Petit-déjeuner") String breakfast,
        @Schema(description = "Déjeuner") String lunch,
        @Schema(description = "Dîner") String dinner,
        @Schema(description = "Collations") String snacks) {

    static CheckInResponse from(DailyCheckIn checkIn) {
        return new CheckInResponse(
                checkIn.gratitude(),
                checkIn.affirmation(),
                checkIn.breakfast(),
                checkIn.lunch(),
                checkIn.dinner(),
                checkIn.snacks());
    }
}
