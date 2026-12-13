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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.HabitUseCase;
import com.coloredsekai.dashboard.domain.habit.HabitCategory;
import com.coloredsekai.dashboard.domain.habit.HabitId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/habits")
@Tag(name = "Habits")
public class HabitController {

    private final HabitUseCase habits;

    public HabitController(HabitUseCase habits) {
        this.habits = habits;
    }

    @GetMapping
    @Operation(summary = "List the active habits of a category, sorted by position")
    @ApiResponse(responseCode = "200", description = "Non-archived habits of the category")
    @ApiResponse(responseCode = "400", description = "Missing or unknown category (tracker, morning, afternoon, evening, self_care or supplement)")
    public List<HabitResponse> listActive(@RequestParam String category) {
        return habits.listActive(HabitCategory.fromValue(category)).stream()
                .map(HabitResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a habit")
    @ApiResponse(responseCode = "201", description = "Habit created")
    @ApiResponse(responseCode = "400", description = "Invalid name, category or request")
    @ApiResponse(responseCode = "409", description = "Position already taken by an active habit in the category")
    public CreatedResponse create(@Valid @RequestBody CreateHabitRequest request) {
        HabitId id = habits.create(
                request.name(), request.position(), HabitCategory.fromValue(request.category()));
        return new CreatedResponse(id.value());
    }

    @PutMapping("/{habitId}/name")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Rename a habit")
    @ApiResponse(responseCode = "204", description = "Habit renamed")
    @ApiResponse(responseCode = "400", description = "Invalid name or ID")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    @ApiResponse(responseCode = "409", description = "Habit archived")
    public void rename(@PathVariable UUID habitId, @Valid @RequestBody RenameHabitRequest request) {
        habits.rename(habitId, request.name());
    }

    @PostMapping("/{habitId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Archive a habit",
            description = "Idempotent: archiving an already archived habit keeps the first archive date")
    @ApiResponse(responseCode = "204", description = "Habit archived")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    public void archive(@PathVariable UUID habitId) {
        habits.archive(habitId);
    }

    @DeleteMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Permanently delete a habit",
            description = "Irreversible: also deletes its whole history. To hide it while keeping the data, archive it.")
    @ApiResponse(responseCode = "204", description = "Habit deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Habit not found")
    public void delete(@PathVariable UUID habitId) {
        habits.delete(habitId);
    }
}
