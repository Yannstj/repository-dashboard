package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarPeriod;
import com.coloredsekai.dashboard.domain.planner.PeriodColor;

public interface CalendarPeriodUseCase {

    // The periods that cover at least one day of the month, sorted by start date then label
    List<CalendarPeriod> listForMonth(YearMonth month);

    UUID create(String label, PeriodColor color, LocalDate startDate, LocalDate endDate);

    void update(UUID id, String label, PeriodColor color, LocalDate startDate, LocalDate endDate);

    void delete(UUID id);
}
