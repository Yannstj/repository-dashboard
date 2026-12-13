package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Book;

public interface BookUseCase {

    List<Book> list();

    // Ajouté en fin de liste
    UUID create(
            String title, String author, String coverUrl, String genre, int rating, LocalDate finishedOn, String review);

    void update(
            UUID id,
            String title,
            String author,
            String coverUrl,
            String genre,
            int rating,
            LocalDate finishedOn,
            String review);

    void delete(UUID id);
}
