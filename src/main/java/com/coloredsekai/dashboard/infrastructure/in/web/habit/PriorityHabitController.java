package com.coloredsekai.dashboard.infrastructure.in.web.habit;

import com.coloredsekai.dashboard.domain.habit.Habit;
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

import com.coloredsekai.dashboard.application.port.in.PriorityHabitUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/priority-habits")
@Tag(name = "Priority habits")
public class PriorityHabitController {

    private final PriorityHabitUseCase priorityHabits;

    public PriorityHabitController(PriorityHabitUseCase priorityHabits) {
        this.priorityHabits = priorityHabits;
    }

    @GetMapping
    @Operation(summary = "List priority habits")
    @ApiResponse(responseCode = "200", description = "Habits sorted by position")
    public List<PriorityHabitResponse> list() {
        return priorityHabits.list().stream().map(PriorityHabitResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a priority habit to the end of the list")
    @ApiResponse(responseCode = "201", description = "Habit created")
    @ApiResponse(responseCode = "400", description = "Invalid emoji or text")
    public CreatedResponse create(@Valid @RequestBody PriorityHabitRequest request) {
        return new CreatedResponse(priorityHabits.create(request.emoji(), request.text()));
    }

    @PutMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a priority habit", description = "Replaces the emoji and text")
    @ApiResponse(responseCode = "204", description = "Habit updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, emoji or text")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    public void update(@PathVariable UUID habitId, @Valid @RequestBody PriorityHabitRequest request) {
        priorityHabits.update(habitId, request.emoji(), request.text());
    }

    @DeleteMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a priority habit")
    @ApiResponse(responseCode = "204", description = "Habit deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    public void delete(@PathVariable UUID habitId) {
        priorityHabits.delete(habitId);
    }
}
