package com.coloredsekai.dashboard.application.service.planner;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.CalendarPeriodUseCase;
import com.coloredsekai.dashboard.application.port.out.CalendarPeriodRepository;
import com.coloredsekai.dashboard.domain.planner.CalendarPeriod;
import com.coloredsekai.dashboard.domain.planner.PeriodColor;

public class CalendarPeriodService implements CalendarPeriodUseCase {

    private final CalendarPeriodRepository calendarPeriodRepository;

    public CalendarPeriodService(CalendarPeriodRepository calendarPeriodRepository) {
        this.calendarPeriodRepository = calendarPeriodRepository;
    }

    @Override
    public List<CalendarPeriod> listForMonth(YearMonth month) {
        return calendarPeriodRepository.findByMonth(month);
    }

    @Override
    public UUID create(String label, PeriodColor color, LocalDate startDate, LocalDate endDate) {
        CalendarPeriod period = new CalendarPeriod(UUID.randomUUID(), label, color, startDate, endDate);
        calendarPeriodRepository.save(period);
        return period.id();
    }

    @Override
    public void update(UUID id, String label, PeriodColor color, LocalDate startDate, LocalDate endDate) {
        find(id);
        calendarPeriodRepository.save(new CalendarPeriod(id, label, color, startDate, endDate));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        calendarPeriodRepository.delete(id);
    }

    private CalendarPeriod find(UUID id) {
        return calendarPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Calendar period", id));
    }
}
