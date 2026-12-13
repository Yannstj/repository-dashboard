package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import com.coloredsekai.dashboard.domain.journal.DailyCheckIn;

import io.swagger.v3.oas.annotations.media.Schema;

public record DailyCheckInResponse(
        @Schema(description = "Gratitude of the day (empty if nothing entered)") String gratitude,
        @Schema(description = "Affirmation of the day") String affirmation,
        @Schema(description = "Breakfast") String breakfast,
        @Schema(description = "Lunch") String lunch,
        @Schema(description = "Dinner") String dinner,
        @Schema(description = "Snacks") String snacks) {

    static DailyCheckInResponse from(DailyCheckIn checkIn) {
        return new DailyCheckInResponse(
                checkIn.gratitude(),
                checkIn.affirmation(),
                checkIn.breakfast(),
                checkIn.lunch(),
                checkIn.dinner(),
                checkIn.snacks());
    }
}
