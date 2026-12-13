package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.CalendarEvent;

import io.swagger.v3.oas.annotations.media.Schema;

public record CalendarEventResponse(
        @Schema(description = "Identifiant de l'événement") UUID id,
        @Schema(description = "general ou workouts") String calendar,
        @Schema(description = "Jour de l'événement", example = "2026-12-12") LocalDate date,
        @Schema(description = "Titre") String title,
        @Schema(description = "planned, in_progress, done ou not_started") String status,
        @Schema(description = "Commentaire (vide si aucun)") String comment) {

    static CalendarEventResponse from(CalendarEvent event) {
        return new CalendarEventResponse(
                event.id(), event.kind().value(), event.date(), event.title(), event.status().value(), event.comment());
    }
}
