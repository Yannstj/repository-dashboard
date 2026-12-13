package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.Optional;

import com.coloredsekai.dashboard.domain.journal.DailyCheckIn;

public interface DailyCheckInRepository {

    Optional<DailyCheckIn> findByDate(LocalDate date);

    // Creates this day's check-in if it does not exist, replaces it otherwise (upsert)
    void save(DailyCheckIn checkIn);
}
