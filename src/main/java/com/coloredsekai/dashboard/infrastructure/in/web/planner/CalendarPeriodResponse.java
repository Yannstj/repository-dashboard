package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.CalendarPeriod;

import io.swagger.v3.oas.annotations.media.Schema;

public record CalendarPeriodResponse(
        @Schema(description = "Period ID") UUID id,
        @Schema(description = "Label") String label,
        @Schema(description = "pink, peach, yellow, green, blue or violet") String color,
        @Schema(description = "First day of the period") LocalDate startDate,
        @Schema(description = "Last day of the period") LocalDate endDate) {

    static CalendarPeriodResponse from(CalendarPeriod period) {
        return new CalendarPeriodResponse(
                period.id(), period.label(), period.color().value(), period.startDate(), period.endDate());
    }
}
