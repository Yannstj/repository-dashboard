package com.coloredsekai.dashboard.infrastructure.in.web;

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
    @Operation(summary = "Lister les livres", description = "Lus ou non, triés par position")
    @ApiResponse(responseCode = "200", description = "Livres avec leur fiche de lecture")
    public List<BookResponse> list() {
        return books.list().stream().map(BookResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un livre en fin de liste")
    @ApiResponse(responseCode = "201", description = "Livre créé")
    @ApiResponse(responseCode = "400", description = "Titre, auteur, couverture, genre, note ou avis invalide")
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
    @Operation(summary = "Modifier un livre", description = "Remplace tous ses champs")
    @ApiResponse(responseCode = "204", description = "Livre modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, titre, auteur, couverture, genre, note ou avis invalide")
    @ApiResponse(responseCode = "404", description = "Livre inconnu")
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
    @Operation(summary = "Supprimer un livre")
    @ApiResponse(responseCode = "204", description = "Livre supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Livre inconnu")
    public void delete(@PathVariable UUID bookId) {
        books.delete(bookId);
    }

    private static int rating(BookRequest request) {
        return request.rating() == null ? 0 : request.rating();
    }
}
