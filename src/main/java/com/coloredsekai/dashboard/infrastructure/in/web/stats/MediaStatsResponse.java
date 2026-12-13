package com.coloredsekai.dashboard.infrastructure.in.web.stats;

import java.util.List;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase.MediaStats;

import io.swagger.v3.oas.annotations.media.Schema;

public record MediaStatsResponse(
        @Schema(description = "Requested year") int year,
        @Schema(description = "Movies watched during the year") int movies,
        @Schema(description = "Shows watched during the year") int tvShows,
        @Schema(description = "Average of the ratings above 0 in stars, one decimal, null if none is rated")
        Double averageRating,
        @Schema(description = "Titles watched per month, 12 values from January") List<Integer> perMonth) {

    static MediaStatsResponse from(MediaStats stats) {
        return new MediaStatsResponse(
                stats.year(), stats.movies(), stats.tvShows(), stats.averageRating(), stats.perMonth());
    }
}
