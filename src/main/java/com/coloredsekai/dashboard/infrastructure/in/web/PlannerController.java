package com.coloredsekai.dashboard.infrastructure.in.web;

import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.PlannerUseCase;
import com.coloredsekai.dashboard.domain.PlannerDay;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/planner")
@Tag(name = "Planner")
public class PlannerController {

    private final PlannerUseCase planner;

    public PlannerController(PlannerUseCase planner) {
        this.planner = planner;
    }

    @GetMapping("/weeks/{weekStart}")
    @Operation(
            summary = "Read the Planner week",
            description = "A week with no content returns two empty lists")
    @ApiResponse(responseCode = "200", description = "Week's tasks and highlights, sorted by day then position")
    @ApiResponse(responseCode = "400", description = "Invalid date or not a Monday")
    public WeekPlanResponse week(
            @Parameter(description = "Monday of the week, format YYYY-MM-DD", example = "2026-12-07")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        return WeekPlanResponse.from(planner.week(weekStart));
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a task at the end of the day")
    @ApiResponse(responseCode = "201", description = "Task created")
    @ApiResponse(responseCode = "400", description = "Invalid week, day or label")
    public CreatedResponse createTask(@Valid @RequestBody PlannerTaskRequests.Create request) {
        return new CreatedResponse(
                planner.addTask(request.weekStart(), PlannerDay.fromValue(request.day()), request.label()));
    }

    @PutMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a task", description = "Replaces the label and the checked state")
    @ApiResponse(responseCode = "204", description = "Task updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label or state")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void updateTask(@PathVariable UUID taskId, @Valid @RequestBody PlannerTaskRequests.Update request) {
        planner.updateTask(taskId, request.label(), request.done());
    }

    @DeleteMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a task")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void deleteTask(@PathVariable UUID taskId) {
        planner.deleteTask(taskId);
    }

    @PostMapping("/highlights")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a highlight at the end of the day")
    @ApiResponse(responseCode = "201", description = "Highlight created")
    @ApiResponse(responseCode = "400", description = "Invalid week, day, emoji or text")
    public CreatedResponse createHighlight(@Valid @RequestBody PlannerHighlightRequests.Create request) {
        return new CreatedResponse(planner.addHighlight(
                request.weekStart(), PlannerDay.fromValue(request.day()), request.emoji(), request.text()));
    }

    @PutMapping("/highlights/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a highlight", description = "Replaces the emoji and text")
    @ApiResponse(responseCode = "204", description = "Highlight updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, emoji or text")
    @ApiResponse(responseCode = "404", description = "Highlight not found")
    public void updateHighlight(
            @PathVariable UUID highlightId, @Valid @RequestBody PlannerHighlightRequests.Update request) {
        planner.updateHighlight(highlightId, request.emoji(), request.text());
    }

    @DeleteMapping("/highlights/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a highlight")
    @ApiResponse(responseCode = "204", description = "Highlight deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Highlight not found")
    public void deleteHighlight(@PathVariable UUID highlightId) {
        planner.deleteHighlight(highlightId);
    }
}
