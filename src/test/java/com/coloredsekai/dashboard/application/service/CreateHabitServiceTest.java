package com.coloredsekai.dashboard.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase.CreateHabitCommand;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

class CreateHabitServiceTest {

    private final FakeHabitRepository habits = new FakeHabitRepository();
    private final CreateHabitService service = new CreateHabitService(habits);

    @Test
    void createsAndPersistsTheHabit() {
        HabitId id = service.create(new CreateHabitCommand("  Sport ", 1));

        Habit saved = habits.findById(id).orElseThrow();
        assertThat(saved.name().value()).isEqualTo("Sport");
        assertThat(saved.position()).isEqualTo(1);
    }

    @Test
    void rejectsPositionTakenByAnActiveHabit() {
        habits.save(Habit.create(new HabitName("Sport"), 1));

        assertThatThrownBy(() -> service.create(new CreateHabitCommand("Lire", 1)))
                .isInstanceOf(PositionAlreadyTakenException.class);
        assertThat(habits.findAllActive()).hasSize(1);
    }

    @Test
    void acceptsPositionHeldByAnArchivedHabit() {
        habits.save(Habit.restore(HabitId.generate(), new HabitName("Yoga"), 1, Instant.now()));

        HabitId id = service.create(new CreateHabitCommand("Sport", 1));

        assertThat(habits.findById(id)).isPresent();
    }

    @Test
    void rejectsInvalidNameWithoutSavingAnything() {
        assertThatThrownBy(() -> service.create(new CreateHabitCommand("   ", 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(habits.findAllActive()).isEmpty();
    }
}
