package com.coloredsekai.dashboard.application.service.planner;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.PlannerTaskUseCase;
import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerTask;
import com.coloredsekai.dashboard.domain.planner.PlannerWeek;

public class PlannerTaskService implements PlannerTaskUseCase {

    private final PlannerTaskRepository taskRepository;
    private final Clock clock;

    public PlannerTaskService(PlannerTaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @Override
    public UUID create(LocalDate weekStart, PlannerDay day, String label) {
        PlannerWeek.requireMonday(weekStart);
        int position = taskRepository.nextPosition(weekStart, day);
        PlannerTask task = new PlannerTask(UUID.randomUUID(), weekStart, day, label, false, position, clock.instant());
        taskRepository.save(task);
        return task.id();
    }

    @Override
    public void update(UUID id, String label, boolean done) {
        PlannerTask existing = find(id);
        taskRepository.save(
                new PlannerTask(id, existing.weekStart(), existing.day(), label, done, existing.position(), existing.createdAt()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        taskRepository.delete(id);
    }

    private PlannerTask find(UUID id) {
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Planner task", id));
    }
}
