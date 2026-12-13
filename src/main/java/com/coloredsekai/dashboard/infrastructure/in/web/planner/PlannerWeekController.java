package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.PlannerWeekUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/planner/weeks")
@Tag(name = "Planner weeks")
public class PlannerWeekController {

    private final PlannerWeekUseCase plannerWeeks;

    public PlannerWeekController(PlannerWeekUseCase plannerWeeks) {
        this.plannerWeeks = plannerWeeks;
    }

    @GetMapping("/{weekStart}")
    @Operation(
            summary = "Read the Planner week",
            description = "A week with no content returns two empty lists")
    @ApiResponse(responseCode = "200", description = "Week's tasks and highlights, sorted by day then position")
    @ApiResponse(responseCode = "400", description = "Invalid date or not a Monday")
    public PlannerWeekResponse get(
            @Parameter(description = "Monday of the week, format YYYY-MM-DD", example = "2026-12-07")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        return PlannerWeekResponse.from(plannerWeeks.get(weekStart));
    }
}
