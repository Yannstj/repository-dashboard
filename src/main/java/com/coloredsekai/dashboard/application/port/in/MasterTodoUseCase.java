package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.planner.MasterTodo;

public interface MasterTodoUseCase {

    List<MasterTodo> list();

    // Added at the end of the list
    UUID create(String label);

    void update(UUID id, String label, boolean done);

    // The listed tasks swap places among the positions they already occupy, in the given order
    void reorder(List<UUID> ids);

    void delete(UUID id);
}
