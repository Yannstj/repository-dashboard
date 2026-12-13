package com.coloredsekai.dashboard.infrastructure.in.web;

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

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase.CreateHabitCommand;
import com.coloredsekai.dashboard.application.port.in.ArchiveHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.DeleteHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase.RenameHabitCommand;
import com.coloredsekai.dashboard.domain.HabitCategory;
import com.coloredsekai.dashboard.domain.HabitId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/habits")
@Tag(name = "Habits")
public class HabitController {

    private final CreateHabitUseCase createHabit;
    private final ListActiveHabitsUseCase listActiveHabits;
    private final RenameHabitUseCase renameHabit;
    private final ArchiveHabitUseCase archiveHabit;
    private final DeleteHabitUseCase deleteHabit;

    public HabitController(
            CreateHabitUseCase createHabit,
            ListActiveHabitsUseCase listActiveHabits,
            RenameHabitUseCase renameHabit,
            ArchiveHabitUseCase archiveHabit,
            DeleteHabitUseCase deleteHabit) {
        this.createHabit = createHabit;
        this.listActiveHabits = listActiveHabits;
        this.renameHabit = renameHabit;
        this.archiveHabit = archiveHabit;
        this.deleteHabit = deleteHabit;
    }

    @GetMapping
    @Operation(summary = "List the active habits of a category, sorted by position")
    @ApiResponse(responseCode = "200", description = "Non-archived habits of the category")
    @ApiResponse(responseCode = "400", description = "Missing or unknown category (tracker, morning, afternoon, evening, self_care or supplement)")
    public List<HabitResponse> listActive(@RequestParam String category) {
        return listActiveHabits.listActive(HabitCategory.fromValue(category)).stream()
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
        HabitId id = createHabit.create(new CreateHabitCommand(
                request.name(), request.position(), HabitCategory.fromValue(request.category())));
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
        renameHabit.rename(new RenameHabitCommand(habitId, request.name()));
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
        archiveHabit.archive(habitId);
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
        deleteHabit.delete(habitId);
    }
}
