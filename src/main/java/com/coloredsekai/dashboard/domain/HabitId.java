package com.coloredsekai.dashboard.domain;

import java.util.UUID;

public record HabitId(UUID value) {
    public static HabitId generate() {
        return new HabitId(UUID.randomUUID());
    }
}