package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.CalendarEvent;
import com.coloredsekai.dashboard.domain.CalendarKind;
import com.coloredsekai.dashboard.domain.EventStatus;

public interface CalendarEventUseCase {

    List<CalendarEvent> listForMonth(CalendarKind kind, YearMonth month);

    UUID create(CalendarKind kind, LocalDate date, String title, EventStatus status, String comment);

    // La date et le calendrier d'un événement ne changent pas : on le supprime et on en crée un autre
    void update(UUID id, String title, EventStatus status, String comment);

    void delete(UUID id);
}
