package com.coloredsekai.dashboard.domain.media;

import com.coloredsekai.dashboard.domain.shared.ImageUrls;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

// A book with its reading sheet. Without an end date it is not read yet; rating 0 means "no rating"
public record Book(
        UUID id,
        String title,
        String author,
        String coverUrl,
        String genre,
        int rating,
        LocalDate finishedOn,
        String review,
        int position) {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_AUTHOR_LENGTH = 100;
    public static final int MAX_GENRE_LENGTH = 50;
    public static final int MAX_RATING = 5;
    public static final int MAX_REVIEW_LENGTH = 5_000;

    public Book {
        Objects.requireNonNull(id, "Book id must not be null");
        title = title == null ? "" : title.strip();
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be between 1 and " + MAX_TITLE_LENGTH + " characters");
        }
        author = author == null ? "" : author.strip();
        if (author.length() > MAX_AUTHOR_LENGTH) {
            throw new IllegalArgumentException("Author must not exceed " + MAX_AUTHOR_LENGTH + " characters");
        }
        coverUrl = ImageUrls.checked(coverUrl == null ? "" : coverUrl);
        genre = genre == null ? "" : genre.strip();
        if (genre.length() > MAX_GENRE_LENGTH) {
            throw new IllegalArgumentException("Genre must not exceed " + MAX_GENRE_LENGTH + " characters");
        }
        if (rating < 0 || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 0 and " + MAX_RATING);
        }
        review = review == null ? "" : review;
        if (review.length() > MAX_REVIEW_LENGTH) {
            throw new IllegalArgumentException("Review must not exceed " + MAX_REVIEW_LENGTH + " characters");
        }
    }
}
