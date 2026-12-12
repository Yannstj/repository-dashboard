package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.Optional;

import com.coloredsekai.dashboard.domain.DailyCheckIn;

public interface DailyCheckInRepository {

    Optional<DailyCheckIn> findByDate(LocalDate date);

    // Crée le check-in de ce jour s'il n'existe pas, le remplace sinon (upsert)
    void save(DailyCheckIn checkIn);
}
