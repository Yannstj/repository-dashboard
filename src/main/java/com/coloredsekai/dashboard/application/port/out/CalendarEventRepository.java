package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarEvent;
import com.coloredsekai.dashboard.domain.planner.CalendarKind;

public interface CalendarEventRepository {

    // Creates the event if its id is unknown, updates it otherwise (upsert)
    void save(CalendarEvent event);

    Optional<CalendarEvent> findById(UUID id);

    // Those of the requested calendar, sorted by date, then start time (events without time last), then title
    List<CalendarEvent> findByMonth(CalendarKind kind, YearMonth month);

    void delete(UUID id);
}
