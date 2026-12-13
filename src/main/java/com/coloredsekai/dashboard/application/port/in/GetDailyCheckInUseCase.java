package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

import com.coloredsekai.dashboard.domain.DailyCheckIn;

public interface GetDailyCheckInUseCase {

    // A day without a check-in returns an empty check-in, not an error
    DailyCheckIn get(LocalDate date);
}
