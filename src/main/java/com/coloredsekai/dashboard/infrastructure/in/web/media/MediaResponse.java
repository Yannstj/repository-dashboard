package com.coloredsekai.dashboard.infrastructure.in.web.media;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.Media;

import io.swagger.v3.oas.annotations.media.Schema;

public record MediaResponse(
        @Schema(description = "Title ID") UUID id,
        @Schema(description = "tv or movie") String kind,
        @Schema(description = "Title") String title,
        @Schema(description = "Poster URL (empty if none)") String posterUrl,
        @Schema(description = "Genre (empty if none)") String genre,
        @Schema(description = "Rating in half stars from 0 (no rating) to 10") int rating,
        @Schema(description = "watchlist, up_next, watching or watched") String status,
        @Schema(description = "Day the title was watched, null otherwise") LocalDate watchedOn,
        @Schema(description = "Review (empty if none)") String review) {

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
