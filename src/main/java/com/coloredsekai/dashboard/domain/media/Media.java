package com.coloredsekai.dashboard.domain.media;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

// A show or a movie with its viewing sheet. The rating is in half stars: 0 = no rating, 10 = 5 stars
public record Media(
        UUID id,
        MediaKind kind,
        String title,
        String posterUrl,
        String genre,
        int rating,
        WatchStatus status,
        LocalDate watchedOn,
        String review,
        int position) {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_GENRE_LENGTH = 50;
    public static final int MAX_RATING = 10;
    public static final int MAX_REVIEW_LENGTH = 5_000;

    public Media {
        Objects.requireNonNull(id, "Media id must not be null");
        Objects.requireNonNull(kind, "Media kind must not be null");
        Objects.requireNonNull(status, "Watch status must not be null");
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be between 1 and " + MAX_TITLE_LENGTH + " characters");
        }
        posterUrl = ImageUrls.checked(posterUrl == null ? "" : posterUrl);
        genre = genre == null ? "" : genre.strip();
        if (genre.length() > MAX_GENRE_LENGTH) {
            throw new IllegalArgumentException("Genre must not exceed " + MAX_GENRE_LENGTH + " characters");
        }
        if (rating < 0 || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 0 and " + MAX_RATING);
        }
        if (status == WatchStatus.WATCHED && watchedOn == null) {
            throw new IllegalArgumentException("A watched title needs a watched date");
        }
        review = review == null ? "" : review;
        if (review.length() > MAX_REVIEW_LENGTH) {
            throw new IllegalArgumentException("Review must not exceed " + MAX_REVIEW_LENGTH + " characters");
        }
    }
}
