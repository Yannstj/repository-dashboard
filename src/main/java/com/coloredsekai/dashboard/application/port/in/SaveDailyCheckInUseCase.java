package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

public interface SaveDailyCheckInUseCase {

    // Replaces the day's check-in (creates it if missing)
    void save(SaveDailyCheckInCommand command);

    record SaveDailyCheckInCommand(
            LocalDate date,
            String gratitude,
            String affirmation,
            String breakfast,
            String lunch,
            String dinner,
            String snacks) {
    }
}
