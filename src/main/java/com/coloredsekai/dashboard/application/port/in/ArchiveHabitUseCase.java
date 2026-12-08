package com.coloredsekai.dashboard.application.port.in;

import java.util.UUID;

public interface ArchiveHabitUseCase {

    void archive(UUID habitId);
}
