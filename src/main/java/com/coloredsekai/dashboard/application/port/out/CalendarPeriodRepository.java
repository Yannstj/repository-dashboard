package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarPeriod;

public interface CalendarPeriodRepository {

    // Creates the period if its id is unknown, updates it otherwise (upsert)
    void save(CalendarPeriod period);

    Optional<CalendarPeriod> findById(UUID id);

    // Those that cover at least one day of the month, sorted by start date then label
    List<CalendarPeriod> findByMonth(YearMonth month);

    void delete(UUID id);
}
