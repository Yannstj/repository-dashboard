package com.coloredsekai.dashboard.domain;

import java.util.Objects;
import java.util.UUID;

// Le libellé peut être vide : on crée la case d'abord, on écrit ensuite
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
