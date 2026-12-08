package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase.SetHabitEntryCommand;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitEntry;
import com.coloredsekai.dashboard.domain.HabitName;

class SetHabitEntryServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);

    private final FakeHabitRepository habits = new FakeHabitRepository();
    private final FakeHabitEntryRepository entries = new FakeHabitEntryRepository();
    private final SetHabitEntryService service = new SetHabitEntryService(habits, entries);

    @Test
    void savesEntryForExistingHabit() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        service.set(new SetHabitEntryCommand(sport.id().value(), DAY, true));

        assertThat(entries.saved).containsExactly(new HabitEntry(sport.id(), DAY, true));
    }

    @Test
    void canUntickADay() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        service.set(new SetHabitEntryCommand(sport.id().value(), DAY, false));

        assertThat(entries.saved).containsExactly(new HabitEntry(sport.id(), DAY, false));
    }

    @Test
    void rejectsUnknownHabitAndSavesNothing() {
        SetHabitEntryCommand command = new SetHabitEntryCommand(UUID.randomUUID(), DAY, true);

        assertThatThrownBy(() -> service.set(command))
                .isInstanceOf(HabitNotFoundException.class);
        assertThat(entries.saved).isEmpty();
    }

    private static class FakeHabitEntryRepository implements HabitEntryRepository {
        private final List<HabitEntry> saved = new ArrayList<>();

        @Override
        public void save(HabitEntry entry) {
            saved.add(entry);
        }
    }
}
