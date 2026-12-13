package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;

import com.coloredsekai.dashboard.domain.habit.HabitEntry;

public interface HabitEntryRepository {

    // One entry per habit per day: creates the row or replaces the existing one (upsert)
    void save(HabitEntry entry);

    // Entries for every day of the month, sorted by date
    List<HabitEntry> findByMonth(YearMonth month);

    // Every ticked day, all habits and all history
    List<HabitEntry> findAllDone();
}
