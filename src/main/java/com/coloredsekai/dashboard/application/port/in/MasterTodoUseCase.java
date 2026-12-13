package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.MasterTodo;

public interface MasterTodoUseCase {

    List<MasterTodo> list();

    // Added at the end of the list
    UUID create(String label);

    void update(UUID id, String label, boolean done);

    void delete(UUID id);
}
