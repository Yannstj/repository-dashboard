package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.Book;

public interface BookRepository {

    // Creates the book if its id is unknown, updates it otherwise (upsert)
    void save(Book book);

    Optional<Book> findById(UUID id);

    // Sorted by position
    List<Book> findAll();

    // Books finished between the two days (inclusive)
    List<Book> findFinishedBetween(LocalDate from, LocalDate to);

    int nextPosition();

    void delete(UUID id);
}
