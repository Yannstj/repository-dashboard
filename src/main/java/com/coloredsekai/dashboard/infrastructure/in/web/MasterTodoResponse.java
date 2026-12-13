package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.UUID;

import com.coloredsekai.dashboard.domain.MasterTodo;

import io.swagger.v3.oas.annotations.media.Schema;

public record MasterTodoResponse(
        @Schema(description = "Identifiant de la tâche") UUID id,
        @Schema(description = "Libellé") String label,
        @Schema(description = "Tâche cochée ou non") boolean done) {

    static MasterTodoResponse from(MasterTodo todo) {
        return new MasterTodoResponse(todo.id(), todo.label(), todo.done());
    }
}
