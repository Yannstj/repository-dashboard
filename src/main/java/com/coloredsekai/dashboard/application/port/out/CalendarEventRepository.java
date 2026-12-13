package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.CalendarEvent;
import com.coloredsekai.dashboard.domain.CalendarKind;

public interface CalendarEventRepository {

    // Crée l'événement si son id est inconnu, le met à jour sinon (upsert)
    void save(CalendarEvent event);

    Optional<CalendarEvent> findById(UUID id);

    // Ceux du calendrier demandé, triés par date puis titre
    List<CalendarEvent> findByMonth(CalendarKind kind, YearMonth month);

    void delete(UUID id);
}
