package com.coloredsekai.dashboard.application.service.media;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.BookUseCase;
import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.domain.media.Book;

public class BookService implements BookUseCase {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> list() {
        return bookRepository.findAll();
    }

    @Override
    public UUID create(
            String title, String author, String coverUrl, String genre, int rating, LocalDate finishedOn, String review) {
        Book book = new Book(
                UUID.randomUUID(), title, author, coverUrl, genre, rating, finishedOn, review, bookRepository.nextPosition());
        bookRepository.save(book);
        return book.id();
    }

    @Override
    public void update(
            UUID id,
            String title,
            String author,
            String coverUrl,
            String genre,
            int rating,
            LocalDate finishedOn,
            String review) {
        Book existing = find(id);
        bookRepository.save(new Book(id, title, author, coverUrl, genre, rating, finishedOn, review, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        bookRepository.delete(id);
    }

    private Book find(UUID id) {
        return bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }
}
