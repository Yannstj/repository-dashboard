package com.coloredsekai.dashboard.infrastructure.in.web.stats;

import com.coloredsekai.dashboard.domain.habit.Habit;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase.HabitRate;
import com.coloredsekai.dashboard.application.port.in.StatsUseCase.HabitStats;
import com.coloredsekai.dashboard.application.port.in.StatsUseCase.MonthRate;

import io.swagger.v3.oas.annotations.media.Schema;

public record HabitStatsResponse(
        @Schema(description = "Requested year") int year,
        @Schema(description = "Rate of all habits together, always 12 months") List<Month> monthlyRates,
        @Schema(description = "Active habits, all categories") List<Habit> habits) {

    public record Month(
            @Schema(description = "Month from 1 to 12") int month,
            @Schema(description = "Ticked days") int done,
            @Schema(description = "Days that could have been ticked") int possible,
            @Schema(description = "Whole percentage, 0 when nothing was possible") int rate) {
    }

    public record Habit(
            @Schema(description = "Habit ID") UUID id,
            @Schema(description = "Name") String name,
            @Schema(description = "Ticked days of the year") int done,
            @Schema(description = "Days of the year since its creation, up to today") int possible,
            @Schema(description = "Whole percentage, 0 when nothing was possible") int rate,
            @Schema(description = "Ticked days in a row up to today (or yesterday if today is not ticked yet)")
            int currentStreak,
            @Schema(description = "Longest run of ticked days, whole history") int bestStreak) {
    }

    static HabitStatsResponse from(HabitStats stats) {
        return new HabitStatsResponse(
                stats.year(),
                stats.monthlyRates().stream().map(HabitStatsResponse::month).toList(),
                stats.habits().stream().map(HabitStatsResponse::habit).toList());
    }

    private static Month month(MonthRate rate) {
        return new Month(rate.month(), rate.done(), rate.possible(), rate.rate());
    }

    private static Habit habit(HabitRate rate) {
        return new Habit(rate.id(), rate.name(), rate.done(), rate.possible(), rate.rate(),
                rate.currentStreak(), rate.bestStreak());
    }
}
