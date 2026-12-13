package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Book;

public interface BookRepository {

    // Crée le livre si son id est inconnu, le met à jour sinon (upsert)
    void save(Book book);

    Optional<Book> findById(UUID id);

    // Triés par position
    List<Book> findAll();

    int nextPosition();

    void delete(UUID id);
}
