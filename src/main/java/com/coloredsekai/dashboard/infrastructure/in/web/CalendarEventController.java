package com.coloredsekai.dashboard.infrastructure.in.web;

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
import com.coloredsekai.dashboard.domain.CalendarKind;
import com.coloredsekai.dashboard.domain.EventStatus;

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
    @Operation(summary = "Lister les événements d'un mois")
    @ApiResponse(responseCode = "200", description = "Événements du mois, triés par date puis titre")
    @ApiResponse(responseCode = "400", description = "Mois manquant ou invalide, calendrier inconnu")
    public List<CalendarEventResponse> listForMonth(
            @Parameter(description = "Mois concerné, format AAAA-MM", example = "2026-12")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @Parameter(description = "general (défaut) ou workouts", example = "general")
            @RequestParam(required = false) String calendar) {
        return calendarEvents.listForMonth(kind(calendar), month).stream().map(CalendarEventResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un événement")
    @ApiResponse(responseCode = "201", description = "Événement créé")
    @ApiResponse(responseCode = "400", description = "Date, titre, statut ou commentaire invalide")
    public CreatedResponse create(@Valid @RequestBody CreateCalendarEventRequest request) {
        UUID id = calendarEvents.create(
                kind(request.calendar()), request.date(), request.title(), status(request.status()), request.comment());
        return new CreatedResponse(id);
    }

    @PutMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier un événement", description = "Remplace le titre, le statut et le commentaire")
    @ApiResponse(responseCode = "204", description = "Événement modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, titre, statut ou commentaire invalide")
    @ApiResponse(responseCode = "404", description = "Événement inconnu")
    public void update(@PathVariable UUID eventId, @Valid @RequestBody CalendarEventRequest request) {
        calendarEvents.update(eventId, request.title(), status(request.status()), request.comment());
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un événement")
    @ApiResponse(responseCode = "204", description = "Événement supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Événement inconnu")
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
