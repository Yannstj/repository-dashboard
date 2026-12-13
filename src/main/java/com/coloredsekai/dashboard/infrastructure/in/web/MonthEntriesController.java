package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.YearMonth;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.ListMonthEntriesUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/habits/entries")
@Tag(name = "Habit entries")
public class MonthEntriesController {

    private final ListMonthEntriesUseCase listMonthEntries;

    public MonthEntriesController(ListMonthEntriesUseCase listMonthEntries) {
        this.listMonthEntries = listMonthEntries;
    }

    @GetMapping
    @Operation(summary = "List the entries for every day of a month")
    @ApiResponse(responseCode = "200", description = "Month entries, sorted by date")
    @ApiResponse(responseCode = "400", description = "Missing or invalid month")
    public List<HabitEntryResponse> listForMonth(
            @Parameter(description = "Month, format YYYY-MM", example = "2026-12")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return listMonthEntries.listForMonth(month).stream().map(HabitEntryResponse::from).toList();
    }
}
