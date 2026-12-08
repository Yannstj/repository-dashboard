package com.coloredsekai.dashboard.application.service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.domain.HabitEntry;

class FakeHabitEntryRepository implements HabitEntryRepository {

    final List<HabitEntry> saved = new ArrayList<>();

    @Override
    public void save(HabitEntry entry) {
        saved.removeIf(existing -> existing.habitId().equals(entry.habitId()) && existing.date().equals(entry.date()));
        saved.add(entry);
    }

    @Override
    public List<HabitEntry> findByMonth(YearMonth month) {
        return saved.stream()
                .filter(entry -> YearMonth.from(entry.date()).equals(month))
                .sorted(Comparator.comparing(HabitEntry::date))
                .toList();
    }
}
