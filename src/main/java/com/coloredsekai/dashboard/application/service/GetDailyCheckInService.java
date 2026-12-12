package com.coloredsekai.dashboard.application.service;

import java.time.LocalDate;

import com.coloredsekai.dashboard.application.port.in.GetDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.domain.DailyCheckIn;

public class GetDailyCheckInService implements GetDailyCheckInUseCase {

    private final DailyCheckInRepository dailyCheckInRepository;

    public GetDailyCheckInService(DailyCheckInRepository dailyCheckInRepository) {
        this.dailyCheckInRepository = dailyCheckInRepository;
    }

    @Override
    public DailyCheckIn get(LocalDate date) {
        return dailyCheckInRepository.findByDate(date).orElseGet(() -> DailyCheckIn.empty(date));
    }
}
