package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitName;

class ArchiveHabitServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-08T10:00:00Z");

    private final FakeHabitRepository habits = new FakeHabitRepository();
    private final ArchiveHabitService service =
            new ArchiveHabitService(habits, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void archivesTheHabitAtTheCurrentInstant() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        service.archive(sport.id().value());

        assertThat(habits.findById(sport.id()).orElseThrow().archivedAt()).contains(NOW);
    }

    @Test
    void archivedHabitDisappearsFromActiveList() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        service.archive(sport.id().value());

        assertThat(habits.findAllActive()).isEmpty();
    }

    @Test
    void rejectsUnknownHabit() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.archive(unknown))
                .isInstanceOf(HabitNotFoundException.class);
    }
}
