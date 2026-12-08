package com.coloredsekai.dashboard.application.port.in;

import java.util.UUID;

public interface RenameHabitUseCase {

    void rename(RenameHabitCommand command);

    record RenameHabitCommand(UUID habitId, String name) {
    }
}
