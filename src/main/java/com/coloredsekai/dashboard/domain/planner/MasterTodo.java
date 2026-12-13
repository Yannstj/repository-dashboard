package com.coloredsekai.dashboard.domain.planner;

import java.util.Objects;
import java.util.UUID;

// The label may be empty: the box is created first, then written
public record MasterTodo(UUID id, String label, boolean done, int position) {

    public static final int MAX_LABEL_LENGTH = 200;

    public MasterTodo {
        Objects.requireNonNull(id, "Todo id must not be null");
        label = label == null ? "" : label;
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must not exceed " + MAX_LABEL_LENGTH + " characters");
        }
    }
}
