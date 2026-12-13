package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

import com.coloredsekai.dashboard.domain.journal.DailyCheckIn;

public interface DailyCheckInUseCase {

    // A day without a check-in returns an empty check-in, not an error
    DailyCheckIn get(LocalDate date);

    // Replaces the day's check-in (creates it if missing)
    void save(DailyCheckIn checkIn);
}
