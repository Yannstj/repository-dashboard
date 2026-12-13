package com.coloredsekai.dashboard.domain.travel;

import java.util.Objects;
import java.util.UUID;

// The label may be empty: the box is created first, then written
public record BucketListItem(UUID id, String label, boolean done, int position) {

    public static final int MAX_LABEL_LENGTH = 200;

    public BucketListItem {
        Objects.requireNonNull(id, "Bucket list item id must not be null");
        label = label == null ? "" : label;
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must not exceed " + MAX_LABEL_LENGTH + " characters");
        }
    }
}
