package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

public interface SaveDailyCheckInUseCase {

    // Remplace le check-in du jour (le crée s'il n'existe pas)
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
