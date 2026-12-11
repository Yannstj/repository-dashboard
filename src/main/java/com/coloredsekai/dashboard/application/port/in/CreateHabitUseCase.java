package com.coloredsekai.dashboard.application.port.in;

import com.coloredsekai.dashboard.domain.HabitCategory;
import com.coloredsekai.dashboard.domain.HabitId;

public interface CreateHabitUseCase {

    HabitId create(CreateHabitCommand command);

    record CreateHabitCommand(String name, int position, HabitCategory category) {
    }
}
