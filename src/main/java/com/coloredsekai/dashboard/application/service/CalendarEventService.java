package com.coloredsekai.dashboard.application.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.CalendarEventUseCase;
import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.domain.CalendarEvent;
import com.coloredsekai.dashboard.domain.EventStatus;

public class CalendarEventService implements CalendarEventUseCase {

    private final CalendarEventRepository calendarEventRepository;

    public CalendarEventService(CalendarEventRepository calendarEventRepository) {
        this.calendarEventRepository = calendarEventRepository;
    }

    @Override
    public List<CalendarEvent> listForMonth(YearMonth month) {
        return calendarEventRepository.findByMonth(month);
    }

    @Override
    public UUID create(LocalDate date, String title, EventStatus status, String comment) {
        CalendarEvent event = new CalendarEvent(UUID.randomUUID(), date, title, status, comment);
        calendarEventRepository.save(event);
        return event.id();
    }

    @Override
    public void update(UUID id, String title, EventStatus status, String comment) {
        CalendarEvent existing = find(id);
        calendarEventRepository.save(new CalendarEvent(id, existing.date(), title, status, comment));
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
