package com.coloredsekai.dashboard.infrastructure.in.web.stats;

import java.util.List;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase.BookStats;

import io.swagger.v3.oas.annotations.media.Schema;

public record BookStatsResponse(
        @Schema(description = "Requested year") int year,
        @Schema(description = "Books finished during the year") int total,
        @Schema(description = "Average of the ratings above 0, one decimal, null if no book is rated")
        Double averageRating,
        @Schema(description = "Books finished per month, 12 values from January") List<Integer> perMonth) {

    static BookStatsResponse from(BookStats stats) {
        return new BookStatsResponse(stats.year(), stats.total(), stats.averageRating(), stats.perMonth());
    }
}
