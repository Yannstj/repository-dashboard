package com.coloredsekai.dashboard.application.service.journal;

import java.time.LocalDate;

import com.coloredsekai.dashboard.application.port.in.DailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.domain.journal.DailyCheckIn;

public class DailyCheckInService implements DailyCheckInUseCase {

    private final DailyCheckInRepository dailyCheckInRepository;

    public DailyCheckInService(DailyCheckInRepository dailyCheckInRepository) {
        this.dailyCheckInRepository = dailyCheckInRepository;
    }

    @Override
    public DailyCheckIn get(LocalDate date) {
        return dailyCheckInRepository.findByDate(date).orElseGet(() -> DailyCheckIn.empty(date));
    }

    @Override
    public void save(DailyCheckIn checkIn) {
        dailyCheckInRepository.save(checkIn);
    }
}
