package com.coloredsekai.dashboard.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class HabitTest {

    private static final HabitName SPORT = new HabitName("Sport");

    @Test
    void createdHabitIsActive() {
        Habit habit = Habit.create(SPORT, 1);

        assertThat(habit.archivedAt()).isEmpty();
    }

    @Test
    void createdHabitKeepsNameAndPosition() {
        Habit habit = Habit.create(SPORT, 3);

        assertThat(habit.name()).isEqualTo(SPORT);
        assertThat(habit.position()).isEqualTo(3);
    }

    @Test
    void createdHabitsGetDistinctIds() {
        Habit first = Habit.create(SPORT, 1);
        Habit second = Habit.create(SPORT, 2);

        assertThat(first.id()).isNotEqualTo(second.id());
    }

    @Test
    void renameKeepsIdentity() {
        Habit habit = Habit.create(SPORT, 1);
        HabitId idBefore = habit.id();

        habit.rename(new HabitName("Lire"));

        assertThat(habit.name().value()).isEqualTo("Lire");
        assertThat(habit.id()).isEqualTo(idBefore);
    }

    @Test
    void rejectsNullNameOnCreate() {
        assertThatThrownBy(() -> Habit.create(null, 1))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullNameOnRename() {
        Habit habit = Habit.create(SPORT, 1);

        assertThatThrownBy(() -> habit.rename(null))
                .isInstanceOf(NullPointerException.class);
    }
}
