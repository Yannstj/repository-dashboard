package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.application.exception.HabitNotFoundException;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase.RenameHabitCommand;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitName;

class RenameHabitServiceTest {

    private final FakeHabitRepository habits = new FakeHabitRepository();
    private final RenameHabitService service = new RenameHabitService(habits);

    @Test
    void renamesAndPersistsTheHabit() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        service.rename(new RenameHabitCommand(sport.id().value(), "  Gym "));

        assertThat(habits.findById(sport.id())).get()
                .extracting(habit -> habit.name().value())
                .isEqualTo("Gym");
    }

    @Test
    void rejectsInvalidNameAndKeepsTheOldOne() {
        Habit sport = Habit.create(new HabitName("Sport"), 1);
        habits.save(sport);

        assertThatThrownBy(() -> service.rename(new RenameHabitCommand(sport.id().value(), "   ")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(sport.name().value()).isEqualTo("Sport");
    }

    @Test
    void rejectsUnknownHabit() {
        RenameHabitCommand command = new RenameHabitCommand(UUID.randomUUID(), "Gym");

        assertThatThrownBy(() -> service.rename(command))
                .isInstanceOf(HabitNotFoundException.class);
    }
}
