package com.coloredsekai.dashboard.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class HabitNameTest {

    @Test
    void stripsSurroundingWhitespace() {
        HabitName name = new HabitName("  Sport ");

        assertThat(name.value()).isEqualTo("Sport");
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new HabitName("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullName() {
        assertThatThrownBy(() -> new HabitName(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNameLongerThanMaxLength() {
        String tooLong = "a".repeat(HabitName.MAX_LENGTH + 1);

        assertThatThrownBy(() -> new HabitName(tooLong))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptsNameOfExactlyMaxLength() {
        String atLimit = "a".repeat(HabitName.MAX_LENGTH);

        assertThat(new HabitName(atLimit).value()).isEqualTo(atLimit);
    }
}
