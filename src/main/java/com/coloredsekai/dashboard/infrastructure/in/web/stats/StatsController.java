package com.coloredsekai.dashboard.infrastructure.in.web.stats;

import com.coloredsekai.dashboard.domain.habit.Habit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/stats")
@Tag(name = "Stats")
public class StatsController {

    private final StatsUseCase stats;

    public StatsController(StatsUseCase stats) {
        this.stats = stats;
    }

    @GetMapping("/habits")
    @Operation(summary = "Habit rates and streaks of a year")
    @ApiResponse(responseCode = "200", description = "Rate per month and per active habit, with streaks")
    @ApiResponse(responseCode = "400", description = "Missing year, or outside 2000-2100")
    public HabitStatsResponse habits(
            @Parameter(description = "Year, from 2000 to 2100", example = "2026") @RequestParam int year) {
        return HabitStatsResponse.from(stats.habits(year));
    }

    @GetMapping("/books")
    @Operation(summary = "Books finished during a year")
    @ApiResponse(responseCode = "200", description = "Total, average rating and count per month")
    @ApiResponse(responseCode = "400", description = "Missing year, or outside 2000-2100")
    public BookStatsResponse books(
            @Parameter(description = "Year, from 2000 to 2100", example = "2026") @RequestParam int year) {
        return BookStatsResponse.from(stats.books(year));
    }

    @GetMapping("/media")
    @Operation(summary = "Shows and movies watched during a year")
    @ApiResponse(responseCode = "200", description = "Movies, shows, average rating in stars and count per month")
    @ApiResponse(responseCode = "400", description = "Missing year, or outside 2000-2100")
    public MediaStatsResponse media(
            @Parameter(description = "Year, from 2000 to 2100", example = "2026") @RequestParam int year) {
        return MediaStatsResponse.from(stats.media(year));
    }

    @GetMapping("/planner")
    @Operation(summary = "Planner tasks of the last 8 weeks")
    @ApiResponse(responseCode = "200", description = "Total and checked tasks per week, oldest first")
    public PlannerStatsResponse planner() {
        return PlannerStatsResponse.from(stats.planner());
    }
}
