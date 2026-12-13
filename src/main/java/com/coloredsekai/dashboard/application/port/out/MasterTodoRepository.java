package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.MasterTodo;

public interface MasterTodoRepository {

    // Creates the task if its id is unknown, updates it otherwise (upsert)
    void save(MasterTodo todo);

    Optional<MasterTodo> findById(UUID id);

    // Sorted by ascending position
    List<MasterTodo> findAll();

    // Position that places a new task at the end of the list
    int nextPosition();

    void delete(UUID id);
}
