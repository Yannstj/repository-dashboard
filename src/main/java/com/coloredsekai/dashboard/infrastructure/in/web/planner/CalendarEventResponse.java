package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarEvent;

import io.swagger.v3.oas.annotations.media.Schema;

public record CalendarEventResponse(
        @Schema(description = "Event ID") UUID id,
        @Schema(description = "general or workouts") String calendar,
        @Schema(description = "Event day", example = "2026-12-12") LocalDate date,
        @Schema(description = "Title") String title,
        @Schema(description = "planned, in_progress, done or not_started") String status,
        @Schema(description = "Comment (empty if none)") String comment) {

    static CalendarEventResponse from(CalendarEvent event) {
        return new CalendarEventResponse(
                event.id(), event.kind().value(), event.date(), event.title(), event.status().value(), event.comment());
    }
}
