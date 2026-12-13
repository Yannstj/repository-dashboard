package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Book;

import io.swagger.v3.oas.annotations.media.Schema;

public record BookResponse(
        @Schema(description = "Identifiant du livre") UUID id,
        @Schema(description = "Titre") String title,
        @Schema(description = "Auteur (vide si inconnu)") String author,
        @Schema(description = "Adresse de la couverture (vide si aucune)") String coverUrl,
        @Schema(description = "Genre (vide si aucun)") String genre,
        @Schema(description = "Note de 0 (pas de note) à 5") int rating,
        @Schema(description = "Jour de fin de lecture, null tant que le livre n'est pas lu") LocalDate finishedOn,
        @Schema(description = "Avis (vide si aucun)") String review) {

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
