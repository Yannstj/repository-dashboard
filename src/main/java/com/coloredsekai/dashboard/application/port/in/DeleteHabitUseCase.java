package com.coloredsekai.dashboard.application.port.in;

import java.util.UUID;

public interface DeleteHabitUseCase {

    // Permanent deletion, history included (unlike archiving, which keeps the data)
    void delete(UUID habitId);
}
