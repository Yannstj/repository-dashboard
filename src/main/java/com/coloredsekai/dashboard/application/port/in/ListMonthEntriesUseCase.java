package com.coloredsekai.dashboard.application.port.in;

import java.time.YearMonth;
import java.util.List;

import com.coloredsekai.dashboard.domain.HabitEntry;

public interface ListMonthEntriesUseCase {

    List<HabitEntry> listForMonth(YearMonth month);
}
