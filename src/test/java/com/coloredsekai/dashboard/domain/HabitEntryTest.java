package com.coloredsekai.dashboard.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class HabitEntryTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);

    @Test
    void keepsItsValues() {
        HabitId habitId = HabitId.generate();

        HabitEntry entry = new HabitEntry(habitId, DAY, true);

        assertThat(entry.habitId()).isEqualTo(habitId);
        assertThat(entry.date()).isEqualTo(DAY);
        assertThat(entry.done()).isTrue();
    }

    @Test
    void rejectsNullHabitId() {
        assertThatThrownBy(() -> new HabitEntry(null, DAY, true))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullDate() {
        assertThatThrownBy(() -> new HabitEntry(HabitId.generate(), null, true))
                .isInstanceOf(NullPointerException.class);
    }
}
