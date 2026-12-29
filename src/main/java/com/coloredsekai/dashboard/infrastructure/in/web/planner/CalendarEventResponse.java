package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarEvent;

import io.swagger.v3.oas.annotations.media.Schema;

public record CalendarEventResponse(
        @Schema(description = "Event ID") UUID id,
        @Schema(description = "general or workouts") String calendar,
        @Schema(description = "Event day", example = "2026-12-12") LocalDate date,
        @Schema(description = "Start time HH:mm (null: all day)", example = "14:30") String startTime,
        @Schema(description = "End time HH:mm (null: none)", example = "15:30") String endTime,
        @Schema(description = "Title") String title,
        @Schema(description = "planned, in_progress, done or not_started") String status,
        @Schema(description = "Comment (empty if none)") String comment) {

    static CalendarEventResponse from(CalendarEvent event) {
        return new CalendarEventResponse(
                event.id(),
                event.kind().value(),
                event.date(),
                event.startTime() == null ? null : event.startTime().toString(),
                event.endTime() == null ? null : event.endTime().toString(),
                event.title(),
                event.status().value(),
                event.comment());
    }
}
