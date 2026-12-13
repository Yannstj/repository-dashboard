package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.PlannerTaskUseCase;
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/planner/tasks")
@Tag(name = "Planner tasks")
public class PlannerTaskController {

    private final PlannerTaskUseCase plannerTasks;

    public PlannerTaskController(PlannerTaskUseCase plannerTasks) {
        this.plannerTasks = plannerTasks;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a task at the end of the day")
    @ApiResponse(responseCode = "201", description = "Task created")
    @ApiResponse(responseCode = "400", description = "Invalid week, day or label")
    public CreatedResponse create(@Valid @RequestBody CreatePlannerTaskRequest request) {
        return new CreatedResponse(
                plannerTasks.create(request.weekStart(), PlannerDay.fromValue(request.day()), request.label()));
    }

    @PutMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a task", description = "Replaces the label and the checked state")
    @ApiResponse(responseCode = "204", description = "Task updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label or state")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void update(@PathVariable UUID taskId, @Valid @RequestBody PlannerTaskRequest request) {
        plannerTasks.update(taskId, request.label(), request.done());
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a task")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void delete(@PathVariable UUID taskId) {
        plannerTasks.delete(taskId);
    }
}
