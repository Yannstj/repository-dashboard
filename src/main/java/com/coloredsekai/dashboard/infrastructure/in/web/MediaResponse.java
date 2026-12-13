package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Media;

import io.swagger.v3.oas.annotations.media.Schema;

public record MediaResponse(
        @Schema(description = "Identifiant du titre") UUID id,
        @Schema(description = "tv ou movie") String kind,
        @Schema(description = "Titre") String title,
        @Schema(description = "Adresse de l'affiche (vide si aucune)") String posterUrl,
        @Schema(description = "Genre (vide si aucun)") String genre,
        @Schema(description = "Note en demi-étoiles de 0 (pas de note) à 10") int rating,
        @Schema(description = "watchlist, up_next, watching ou watched") String status,
        @Schema(description = "Jour où le titre a été vu, null sinon") LocalDate watchedOn,
        @Schema(description = "Critique (vide si aucune)") String review) {

    static MediaResponse from(Media media) {
        return new MediaResponse(
                media.id(),
                media.kind().value(),
                media.title(),
                media.posterUrl(),
                media.genre(),
                media.rating(),
                media.status().value(),
                media.watchedOn(),
                media.review());
    }
}
