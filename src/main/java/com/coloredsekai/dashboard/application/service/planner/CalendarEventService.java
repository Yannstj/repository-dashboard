package com.coloredsekai.dashboard.application.service.planner;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.CalendarEventUseCase;
import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.domain.planner.CalendarEvent;
import com.coloredsekai.dashboard.domain.planner.CalendarKind;
import com.coloredsekai.dashboard.domain.planner.EventStatus;

public class CalendarEventService implements CalendarEventUseCase {

    private final CalendarEventRepository calendarEventRepository;

    public CalendarEventService(CalendarEventRepository calendarEventRepository) {
        this.calendarEventRepository = calendarEventRepository;
    }

    @Override
    public List<CalendarEvent> listForMonth(CalendarKind kind, YearMonth month) {
        return calendarEventRepository.findByMonth(kind, month);
    }

    @Override
    public UUID create(
            CalendarKind kind,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String title,
            EventStatus status,
            String comment) {
        CalendarEvent event =
                new CalendarEvent(UUID.randomUUID(), kind, date, startTime, endTime, title, status, comment);
        calendarEventRepository.save(event);
        return event.id();
    }

    @Override
    public void update(
            UUID id, LocalTime startTime, LocalTime endTime, String title, EventStatus status, String comment) {
        CalendarEvent existing = find(id);
        calendarEventRepository.save(new CalendarEvent(
                id, existing.kind(), existing.date(), startTime, endTime, title, status, comment));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        calendarEventRepository.delete(id);
    }

    private CalendarEvent find(UUID id) {
        return calendarEventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Calendar event", id));
    }
}
