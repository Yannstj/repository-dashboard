package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record TripRequest(
        @Schema(description = "Title (1 to 100 characters)", example = "Week-end à Lisbonne")
        @NotNull String title,

        @Schema(description = "http(s) image URL, empty by default", example = "https://exemple.fr/lisbonne.jpg")
        String imageUrl,

        @Schema(description = "First day of the trip", example = "2027-03-12")
        @NotNull LocalDate startDate,

        @Schema(description = "Last day of the trip, not before the start", example = "2027-03-15")
        @NotNull LocalDate endDate,

        @Schema(description = "family or work", example = "family")
        @NotNull String tag) {
}
