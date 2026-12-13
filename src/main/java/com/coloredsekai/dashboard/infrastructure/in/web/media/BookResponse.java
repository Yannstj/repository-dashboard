package com.coloredsekai.dashboard.infrastructure.in.web.media;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.Book;

import io.swagger.v3.oas.annotations.media.Schema;

public record BookResponse(
        @Schema(description = "Book ID") UUID id,
        @Schema(description = "Title") String title,
        @Schema(description = "Author (empty if unknown)") String author,
        @Schema(description = "Cover URL (empty if none)") String coverUrl,
        @Schema(description = "Genre (empty if none)") String genre,
        @Schema(description = "Rating from 0 (no rating) to 5") int rating,
        @Schema(description = "Reading end day, null until the book is read") LocalDate finishedOn,
        @Schema(description = "Review (empty if none)") String review) {

    static BookResponse from(Book book) {
        return new BookResponse(
                book.id(),
                book.title(),
                book.author(),
                book.coverUrl(),
                book.genre(),
                book.rating(),
                book.finishedOn(),
                book.review());
    }
}
