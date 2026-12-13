package com.coloredsekai.dashboard.domain.travel;

import java.util.Objects;
import java.util.UUID;

// An item to take along, with a free note (size, quantity...). Label and note may be empty
public record PackingItem(UUID id, String label, String notes, boolean done, int position) {

    public static final int MAX_LABEL_LENGTH = 200;
    public static final int MAX_NOTES_LENGTH = 500;

    public PackingItem {
        Objects.requireNonNull(id, "Packing item id must not be null");
        label = label == null ? "" : label;
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must not exceed " + MAX_LABEL_LENGTH + " characters");
        }
        notes = notes == null ? "" : notes;
        if (notes.length() > MAX_NOTES_LENGTH) {
            throw new IllegalArgumentException("Notes must not exceed " + MAX_NOTES_LENGTH + " characters");
        }
    }
}
