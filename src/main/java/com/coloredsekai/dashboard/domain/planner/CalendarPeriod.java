package com.coloredsekai.dashboard.domain.planner;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

// A range of days colored in the general calendar (holidays, work, courses…)
public record CalendarPeriod(UUID id, String label, PeriodColor color, LocalDate startDate, LocalDate endDate) {

    public static final int MAX_LABEL_LENGTH = 50;

    public CalendarPeriod {
        Objects.requireNonNull(id, "Period id must not be null");
        Objects.requireNonNull(color, "Period color must not be null");
        Objects.requireNonNull(startDate, "Start date must not be null");
        Objects.requireNonNull(endDate, "End date must not be null");
        label = label == null ? "" : label.strip();
        if (label.isEmpty() || label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must be between 1 and " + MAX_LABEL_LENGTH + " characters");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
    }
}
