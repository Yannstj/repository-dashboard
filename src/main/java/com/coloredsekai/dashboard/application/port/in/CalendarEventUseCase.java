package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarEvent;
import com.coloredsekai.dashboard.domain.planner.CalendarKind;
import com.coloredsekai.dashboard.domain.planner.EventStatus;

public interface CalendarEventUseCase {

    List<CalendarEvent> listForMonth(CalendarKind kind, YearMonth month);

    UUID create(
            CalendarKind kind,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String title,
            EventStatus status,
            String comment);

    // An event's date and calendar do not change: delete it and create another
    void update(UUID id, LocalTime startTime, LocalTime endTime, String title, EventStatus status, String comment);

    void delete(UUID id);
}
