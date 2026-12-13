package com.coloredsekai.dashboard.domain.habit;

import java.util.Objects;

public record HabitName(String value) {

    // Must stay aligned with title VARCHAR(50) in V1__init.sql
    public static final int MAX_LENGTH = 50;

    public HabitName {
        Objects.requireNonNull(value, "Habit name must not be null");
        value = value.strip();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Habit name must not be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Habit name must not exceed " + MAX_LENGTH + " characters");
        }
    }
}
