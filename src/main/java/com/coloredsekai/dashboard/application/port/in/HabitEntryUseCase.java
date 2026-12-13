package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.habit.HabitEntry;

public interface HabitEntryUseCase {

    List<HabitEntry> listMonth(YearMonth month);

    void set(UUID habitId, LocalDate date, boolean done);
}
