package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.CalendarPeriodUseCase;
import com.coloredsekai.dashboard.domain.planner.PeriodColor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/calendar-periods")
@Tag(name = "Calendar periods")
public class CalendarPeriodController {

    private final CalendarPeriodUseCase calendarPeriods;

    public CalendarPeriodController(CalendarPeriodUseCase calendarPeriods) {
        this.calendarPeriods = calendarPeriods;
    }

    @GetMapping
    @Operation(summary = "List the periods of a month", description = "Those that cover at least one day of the month")
    @ApiResponse(responseCode = "200", description = "Periods, sorted by start date then label")
    @ApiResponse(responseCode = "400", description = "Missing or invalid month")
    public List<CalendarPeriodResponse> listForMonth(
            @Parameter(description = "Month, format YYYY-MM", example = "2026-12")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return calendarPeriods.listForMonth(month).stream().map(CalendarPeriodResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a period")
    @ApiResponse(responseCode = "201", description = "Period created")
    @ApiResponse(responseCode = "400", description = "Invalid label, color or dates")
    public CreatedResponse create(@Valid @RequestBody CalendarPeriodRequest request) {
        return new CreatedResponse(calendarPeriods.create(
                request.label(), PeriodColor.fromValue(request.color()), request.startDate(), request.endDate()));
    }

    @PutMapping("/{periodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a period", description = "Replaces all its fields")
    @ApiResponse(responseCode = "204", description = "Period updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label, color or dates")
    @ApiResponse(responseCode = "404", description = "Period not found")
    public void update(@PathVariable UUID periodId, @Valid @RequestBody CalendarPeriodRequest request) {
        calendarPeriods.update(
                periodId,
                request.label(),
                PeriodColor.fromValue(request.color()),
                request.startDate(),
                request.endDate());
    }

    @DeleteMapping("/{periodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a period")
    @ApiResponse(responseCode = "204", description = "Period deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Period not found")
    public void delete(@PathVariable UUID periodId) {
        calendarPeriods.delete(periodId);
    }
}
