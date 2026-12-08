package com.coloredsekai.dashboard.application.service;

import java.time.YearMonth;
import java.util.List;

import com.coloredsekai.dashboard.application.port.in.ListMonthEntriesUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.domain.HabitEntry;

public class ListMonthEntriesService implements ListMonthEntriesUseCase {

    private final HabitEntryRepository habitEntryRepository;

    public ListMonthEntriesService(HabitEntryRepository habitEntryRepository) {
        this.habitEntryRepository = habitEntryRepository;
    }

    @Override
    public List<HabitEntry> listForMonth(YearMonth month) {
        return habitEntryRepository.findByMonth(month);
    }
}
