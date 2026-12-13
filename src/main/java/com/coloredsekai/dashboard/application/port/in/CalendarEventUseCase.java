package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.CalendarEvent;
import com.coloredsekai.dashboard.domain.EventStatus;

public interface CalendarEventUseCase {

    List<CalendarEvent> listForMonth(YearMonth month);

    UUID create(LocalDate date, String title, EventStatus status, String comment);

    // La date d'un événement ne change pas : on le supprime et on en crée un autre
    void update(UUID id, String title, EventStatus status, String comment);

    void delete(UUID id);
}
