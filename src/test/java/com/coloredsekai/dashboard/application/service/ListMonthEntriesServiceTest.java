package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.domain.HabitEntry;
import com.coloredsekai.dashboard.domain.HabitId;

class ListMonthEntriesServiceTest {

    private static final HabitId SPORT = HabitId.generate();
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private final FakeHabitEntryRepository entries = new FakeHabitEntryRepository();
    private final ListMonthEntriesService service = new ListMonthEntriesService(entries);

    @Test
    void returnsNothingForAMonthWithoutEntries() {
        assertThat(service.listForMonth(DECEMBER)).isEmpty();
    }

    @Test
    void returnsOnlyEntriesOfTheRequestedMonthIncludingBoundaries() {
        HabitEntry november30 = entry(LocalDate.of(2026, 11, 30));
        HabitEntry december1 = entry(LocalDate.of(2026, 12, 1));
        HabitEntry december31 = entry(LocalDate.of(2026, 12, 31));
        HabitEntry january1 = entry(LocalDate.of(2027, 1, 1));
        entries.save(january1);
        entries.save(december31);
        entries.save(november30);
        entries.save(december1);

        assertThat(service.listForMonth(DECEMBER)).containsExactly(december1, december31);
    }

    private static HabitEntry entry(LocalDate date) {
        return new HabitEntry(SPORT, date, true);
    }
}
