package com.coloredsekai.dashboard.application.service;

import com.coloredsekai.dashboard.application.port.in.SaveDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.domain.DailyCheckIn;

public class SaveDailyCheckInService implements SaveDailyCheckInUseCase {

    private final DailyCheckInRepository dailyCheckInRepository;

    public SaveDailyCheckInService(DailyCheckInRepository dailyCheckInRepository) {
        this.dailyCheckInRepository = dailyCheckInRepository;
    }

    @Override
    public void save(SaveDailyCheckInCommand command) {
        dailyCheckInRepository.save(new DailyCheckIn(
                command.date(),
                command.gratitude(),
                command.affirmation(),
                command.breakfast(),
                command.lunch(),
                command.dinner(),
                command.snacks()));
    }
}
