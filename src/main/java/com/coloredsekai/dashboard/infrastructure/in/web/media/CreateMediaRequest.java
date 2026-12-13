package com.coloredsekai.dashboard.infrastructure.in.web.media;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CreateMediaRequest(
        @Schema(description = "tv or movie", example = "tv")
        @NotNull String kind,

        @Schema(description = "Title (1 to 200 characters)", example = "Ted Lasso")
        @NotNull String title,

        @Schema(description = "http(s) poster URL, empty by default", example = "https://exemple.fr/affiche.jpg")
        String posterUrl,

        @Schema(description = "Genre (50 characters max), empty by default", example = "Comedy")
        String genre,

        @Schema(description = "Rating in half stars from 0 (no rating) to 10, 0 by default", example = "8")
        Integer rating,

        @Schema(description = "watchlist (default), up_next, watching or watched", example = "watched")
        String status,

        @Schema(description = "Day the title was watched, absent otherwise", example = "2026-12-12")
        LocalDate watchedOn,

        @Schema(description = "Review (5000 characters max), empty by default")
        String review) {
}
