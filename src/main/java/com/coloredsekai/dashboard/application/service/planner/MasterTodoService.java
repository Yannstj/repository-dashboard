package com.coloredsekai.dashboard.application.service.planner;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.MasterTodoUseCase;
import com.coloredsekai.dashboard.application.port.out.MasterTodoRepository;
import com.coloredsekai.dashboard.domain.planner.MasterTodo;

public class MasterTodoService implements MasterTodoUseCase {

    private final MasterTodoRepository masterTodoRepository;

    public MasterTodoService(MasterTodoRepository masterTodoRepository) {
        this.masterTodoRepository = masterTodoRepository;
    }

    @Override
    public List<MasterTodo> list() {
        return masterTodoRepository.findAll();
    }

    @Override
    public UUID create(String label) {
        MasterTodo todo = new MasterTodo(UUID.randomUUID(), label, false, masterTodoRepository.nextPosition());
        masterTodoRepository.save(todo);
        return todo.id();
    }

    @Override
    public void update(UUID id, String label, boolean done) {
        MasterTodo existing = find(id);
        masterTodoRepository.save(new MasterTodo(id, label, done, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        masterTodoRepository.delete(id);
    }

    private MasterTodo find(UUID id) {
        return masterTodoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Master todo", id));
    }
}
