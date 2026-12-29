package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.CalendarEventUseCase;
import com.coloredsekai.dashboard.domain.planner.CalendarKind;
import com.coloredsekai.dashboard.domain.planner.EventStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/calendar-events")
@Tag(name = "Calendar events")
public class CalendarEventController {

    private final CalendarEventUseCase calendarEvents;

    public CalendarEventController(CalendarEventUseCase calendarEvents) {
        this.calendarEvents = calendarEvents;
    }

    @GetMapping
    @Operation(summary = "List the events of a month")
    @ApiResponse(responseCode = "200", description = "Month events, sorted by date, then start time (all-day events last), then title")
    @ApiResponse(responseCode = "400", description = "Missing or invalid month, unknown calendar")
    public List<CalendarEventResponse> listForMonth(
            @Parameter(description = "Month, format YYYY-MM", example = "2026-12")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @Parameter(description = "general (default) or workouts", example = "general")
            @RequestParam(required = false) String calendar) {
        return calendarEvents.listForMonth(kind(calendar), month).stream().map(CalendarEventResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an event")
    @ApiResponse(responseCode = "201", description = "Event created")
    @ApiResponse(responseCode = "400", description = "Invalid date, times, title, status or comment")
    public CreatedResponse create(@Valid @RequestBody CreateCalendarEventRequest request) {
        UUID id = calendarEvents.create(
                kind(request.calendar()),
                request.date(),
                request.startTime(),
                request.endTime(),
                request.title(),
                status(request.status()),
                request.comment());
        return new CreatedResponse(id);
    }

    @PutMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update an event", description = "Replaces the times, title, status and comment")
    @ApiResponse(responseCode = "204", description = "Event updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, times, title, status or comment")
    @ApiResponse(responseCode = "404", description = "Event not found")
    public void update(@PathVariable UUID eventId, @Valid @RequestBody CalendarEventRequest request) {
        calendarEvents.update(
                eventId,
                request.startTime(),
                request.endTime(),
                request.title(),
                status(request.status()),
                request.comment());
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an event")
    @ApiResponse(responseCode = "204", description = "Event deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Event not found")
    public void delete(@PathVariable UUID eventId) {
        calendarEvents.delete(eventId);
    }

    private static CalendarKind kind(String value) {
        return value == null ? CalendarKind.GENERAL : CalendarKind.fromValue(value);
    }

    private static EventStatus status(String value) {
        return value == null ? EventStatus.PLANNED : EventStatus.fromValue(value);
    }
}
