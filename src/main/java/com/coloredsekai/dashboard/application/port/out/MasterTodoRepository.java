package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.MasterTodo;

public interface MasterTodoRepository {

    // Crée la tâche si son id est inconnu, la met à jour sinon (upsert)
    void save(MasterTodo todo);

    Optional<MasterTodo> findById(UUID id);

    // Triées par position croissante
    List<MasterTodo> findAll();

    // Position qui place une nouvelle tâche en fin de liste
    int nextPosition();

    void delete(UUID id);
}
