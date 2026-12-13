package com.coloredsekai.dashboard.infrastructure.in.web;

import com.coloredsekai.dashboard.domain.DailyCheckIn;

import io.swagger.v3.oas.annotations.media.Schema;

public record CheckInResponse(
        @Schema(description = "Gratitude of the day (empty if nothing entered)") String gratitude,
        @Schema(description = "Affirmation of the day") String affirmation,
        @Schema(description = "Breakfast") String breakfast,
        @Schema(description = "Lunch") String lunch,
        @Schema(description = "Dinner") String dinner,
        @Schema(description = "Snacks") String snacks) {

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
