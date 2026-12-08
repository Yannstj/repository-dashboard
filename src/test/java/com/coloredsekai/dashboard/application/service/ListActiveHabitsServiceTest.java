package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

class ListActiveHabitsServiceTest {

    private final FakeHabitRepository habits = new FakeHabitRepository();
    private final ListActiveHabitsService service = new ListActiveHabitsService(habits);

    @Test
    void returnsNothingWhenThereAreNoHabits() {
        assertThat(service.listActive()).isEmpty();
    }

    @Test
    void returnsActiveHabitsOrderedByPosition() {
        Habit read = Habit.create(new HabitName("Lire"), 2);
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(read);
        habits.save(sport);

        assertThat(service.listActive()).containsExactly(sport, read);
    }

    @Test
    void excludesArchivedHabits() {
        Habit active = Habit.create(new HabitName("Sport"), 1);
        Habit archived = Habit.restore(HabitId.generate(), new HabitName("Yoga"), 2, Instant.now());
        habits.save(active);
        habits.save(archived);

        assertThat(service.listActive()).containsExactly(active);
    }
}
