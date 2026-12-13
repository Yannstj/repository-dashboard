package com.coloredsekai.dashboard.domain.planner;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record PlannerTask(
        UUID id, LocalDate weekStart, PlannerDay day, String label, boolean done, int position, Instant createdAt) {

    public static final int MAX_LABEL_LENGTH = 200;

    public PlannerTask {
        Objects.requireNonNull(id, "Task id must not be null");
        PlannerWeek.requireMonday(weekStart);
        Objects.requireNonNull(day, "Day must not be null");
        Objects.requireNonNull(createdAt, "Creation date must not be null");
        label = label == null ? "" : label;
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must not exceed " + MAX_LABEL_LENGTH + " characters");
        }
    }
}
