package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;

import com.coloredsekai.dashboard.domain.DailyCheckIn;

public interface GetDailyCheckInUseCase {

    // Un jour sans check-in renvoie un check-in vide, pas une erreur
    DailyCheckIn get(LocalDate date);
}
