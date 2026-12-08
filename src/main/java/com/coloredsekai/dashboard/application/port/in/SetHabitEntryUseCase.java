package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface SetHabitEntryUseCase {

    void set(SetHabitEntryCommand command);

    record SetHabitEntryCommand(UUID habitId, LocalDate date, boolean done) {
    }
}
