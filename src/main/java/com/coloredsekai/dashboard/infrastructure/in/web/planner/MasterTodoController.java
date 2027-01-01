package com.coloredsekai.dashboard.infrastructure.in.web.planner;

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

import com.coloredsekai.dashboard.application.port.in.MasterTodoUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/master-todos")
@Tag(name = "Master todos")
public class MasterTodoController {

    private final MasterTodoUseCase masterTodos;

    public MasterTodoController(MasterTodoUseCase masterTodos) {
        this.masterTodos = masterTodos;
    }

    @GetMapping
    @Operation(summary = "List the Master To Do List")
    @ApiResponse(responseCode = "200", description = "Tasks sorted by position")
    public List<MasterTodoResponse> list() {
        return masterTodos.list().stream().map(MasterTodoResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a task to the end of the list")
    @ApiResponse(responseCode = "201", description = "Task created")
    @ApiResponse(responseCode = "400", description = "Missing or too long label")
    public CreatedResponse create(@Valid @RequestBody CreateMasterTodoRequest request) {
        return new CreatedResponse(masterTodos.create(request.label()));
    }

    @PutMapping("/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a task", description = "Replaces the label and the checked state")
    @ApiResponse(responseCode = "204", description = "Task updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, label or state")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void update(@PathVariable UUID todoId, @Valid @RequestBody MasterTodoRequest request) {
        masterTodos.update(todoId, request.label(), request.done());
    }

    @PutMapping("/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reorder tasks",
            description = "The listed tasks take the order given, in the positions they already occupy")
    @ApiResponse(responseCode = "204", description = "Tasks reordered")
    @ApiResponse(responseCode = "400", description = "Missing ids, invalid ID or duplicate")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void reorder(@Valid @RequestBody ReorderMasterTodosRequest request) {
        masterTodos.reorder(request.ids());
    }

    @DeleteMapping("/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a task")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public void delete(@PathVariable UUID todoId) {
        masterTodos.delete(todoId);
    }
}
