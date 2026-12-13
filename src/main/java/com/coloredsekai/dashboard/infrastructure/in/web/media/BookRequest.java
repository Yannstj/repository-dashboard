package com.coloredsekai.dashboard.infrastructure.in.web.media;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @Schema(description = "Title (1 to 200 characters)", example = "Things We Never Got Over")
        @NotNull String title,

        @Schema(description = "Author (100 characters max), empty by default", example = "Lucy Score")
        String author,

        @Schema(description = "http(s) cover URL, empty by default", example = "https://exemple.fr/couverture.jpg")
        String coverUrl,

        @Schema(description = "Genre (50 characters max), empty by default", example = "Romance")
        String genre,

        @Schema(description = "Rating from 0 (no rating) to 5, 0 by default", example = "4")
        Integer rating,

        @Schema(description = "Reading end day, absent until the book is read", example = "2026-12-12")
        LocalDate finishedOn,

        @Schema(description = "Review (5000 characters max), empty by default")
        String review) {
}
