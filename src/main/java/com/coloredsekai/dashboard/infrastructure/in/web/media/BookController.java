package com.coloredsekai.dashboard.infrastructure.in.web.media;

import com.coloredsekai.dashboard.domain.media.Book;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.BookUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
@Tag(name = "Books")
public class BookController {

    private final BookUseCase books;

    public BookController(BookUseCase books) {
        this.books = books;
    }

    @GetMapping
    @Operation(summary = "List books", description = "Read or not, sorted by position")
    @ApiResponse(responseCode = "200", description = "Books with their reading sheet")
    public List<BookResponse> list() {
        return books.list().stream().map(BookResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a book to the end of the list")
    @ApiResponse(responseCode = "201", description = "Book created")
    @ApiResponse(responseCode = "400", description = "Invalid title, author, cover, genre, rating or review")
    public CreatedResponse create(@Valid @RequestBody BookRequest request) {
        return new CreatedResponse(books.create(
                request.title(),
                request.author(),
                request.coverUrl(),
                request.genre(),
                rating(request),
                request.finishedOn(),
                request.review()));
    }

    @PutMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a book", description = "Replaces all its fields")
    @ApiResponse(responseCode = "204", description = "Book updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, title, author, cover, genre, rating or review")
    @ApiResponse(responseCode = "404", description = "Book not found")
    public void update(@PathVariable UUID bookId, @Valid @RequestBody BookRequest request) {
        books.update(
                bookId,
                request.title(),
                request.author(),
                request.coverUrl(),
                request.genre(),
                rating(request),
                request.finishedOn(),
                request.review());
    }

    @DeleteMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a book")
    @ApiResponse(responseCode = "204", description = "Book deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Book not found")
    public void delete(@PathVariable UUID bookId) {
        books.delete(bookId);
    }

    private static int rating(BookRequest request) {
        return request.rating() == null ? 0 : request.rating();
    }
}
