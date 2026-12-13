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
    @Operation(summary = "Lister la Master To Do List")
    @ApiResponse(responseCode = "200", description = "Tâches triées par position")
    public List<MasterTodoResponse> list() {
        return masterTodos.list().stream().map(MasterTodoResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une tâche en fin de liste")
    @ApiResponse(responseCode = "201", description = "Tâche créée")
    @ApiResponse(responseCode = "400", description = "Libellé manquant ou trop long")
    public CreatedResponse create(@Valid @RequestBody CreateMasterTodoRequest request) {
        return new CreatedResponse(masterTodos.create(request.label()));
    }

    @PutMapping("/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une tâche", description = "Remplace le libellé et l'état coché")
    @ApiResponse(responseCode = "204", description = "Tâche modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant, libellé ou état invalide")
    @ApiResponse(responseCode = "404", description = "Tâche inconnue")
    public void update(@PathVariable UUID todoId, @Valid @RequestBody MasterTodoRequest request) {
        masterTodos.update(todoId, request.label(), request.done());
    }

    @DeleteMapping("/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une tâche")
    @ApiResponse(responseCode = "204", description = "Tâche supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Tâche inconnue")
    public void delete(@PathVariable UUID todoId) {
        masterTodos.delete(todoId);
    }
}
