package com.coloredsekai.dashboard.domain.travel;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

// A planned trip, displayed as a card (image, title, dates, tag)
public record Trip(UUID id, String title, String imageUrl, LocalDate startDate, LocalDate endDate, TripTag tag) {

    public static final int MAX_TITLE_LENGTH = 100;

    public Trip {
        Objects.requireNonNull(id, "Trip id must not be null");
        Objects.requireNonNull(startDate, "Start date must not be null");
        Objects.requireNonNull(endDate, "End date must not be null");
        Objects.requireNonNull(tag, "Trip tag must not be null");
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be between 1 and " + MAX_TITLE_LENGTH + " characters");
        }
        imageUrl = ImageUrls.checked(imageUrl == null ? "" : imageUrl);
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
    }
}
