package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import com.coloredsekai.dashboard.domain.goal.Goal;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.util.List;
import java.util.UUID;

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

import com.coloredsekai.dashboard.application.port.in.GoalUseCase;
import com.coloredsekai.dashboard.domain.goal.GoalHorizon;
import com.coloredsekai.dashboard.domain.goal.GoalStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/goals")
@Tag(name = "Goals")
public class GoalController {

    private final GoalUseCase goals;

    public GoalController(GoalUseCase goals) {
        this.goals = goals;
    }

    @GetMapping
    @Operation(summary = "List goals", description = "Short and long term, sorted by position")
    @ApiResponse(responseCode = "200", description = "Goals")
    public List<GoalResponse> list() {
        return goals.list().stream().map(GoalResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a goal to the end of the list")
    @ApiResponse(responseCode = "201", description = "Goal created")
    @ApiResponse(responseCode = "400", description = "Invalid horizon, emoji, title, image or status")
    public CreatedResponse create(@Valid @RequestBody GoalRequest request) {
        return new CreatedResponse(goals.create(
                GoalHorizon.fromValue(request.horizon()),
                request.emoji(),
                request.title(),
                request.imageUrl(),
                status(request.status())));
    }

    @PutMapping("/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a goal", description = "Replaces all its fields")
    @ApiResponse(responseCode = "204", description = "Goal updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, horizon, emoji, title, image or status")
    @ApiResponse(responseCode = "404", description = "Goal not found")
    public void update(@PathVariable UUID goalId, @Valid @RequestBody GoalRequest request) {
        goals.update(
                goalId,
                GoalHorizon.fromValue(request.horizon()),
                request.emoji(),
                request.title(),
                request.imageUrl(),
                status(request.status()));
    }

    @DeleteMapping("/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a goal")
    @ApiResponse(responseCode = "204", description = "Goal deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Goal not found")
    public void delete(@PathVariable UUID goalId) {
        goals.delete(goalId);
    }

    private static GoalStatus status(String value) {
        return value == null ? GoalStatus.NOT_STARTED : GoalStatus.fromValue(value);
    }
}
