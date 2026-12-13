package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.CalendarEvent;

public interface CalendarEventRepository {

    // Crée l'événement si son id est inconnu, le met à jour sinon (upsert)
    void save(CalendarEvent event);

    Optional<CalendarEvent> findById(UUID id);

    // Triés par date puis titre
    List<CalendarEvent> findByMonth(YearMonth month);

    void delete(UUID id);
}
