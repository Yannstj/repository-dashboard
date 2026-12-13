package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.MasterTodo;

import io.swagger.v3.oas.annotations.media.Schema;

public record MasterTodoResponse(
        @Schema(description = "Task ID") UUID id,
        @Schema(description = "Label") String label,
        @Schema(description = "Task checked or not") boolean done) {

    static MasterTodoResponse from(MasterTodo todo) {
        return new MasterTodoResponse(todo.id(), todo.label(), todo.done());
    }
}
