package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.Trip;

import io.swagger.v3.oas.annotations.media.Schema;

public record TripResponse(
        @Schema(description = "Trip ID") UUID id,
        @Schema(description = "Title") String title,
        @Schema(description = "Image URL (empty if none)") String imageUrl,
        @Schema(description = "First day of the trip") LocalDate startDate,
        @Schema(description = "Last day of the trip") LocalDate endDate,
        @Schema(description = "family or work") String tag) {

    static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.id(), trip.title(), trip.imageUrl(), trip.startDate(), trip.endDate(), trip.tag().value());
    }
}
