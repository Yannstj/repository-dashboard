package com.coloredsekai.dashboard.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.PlannerUseCase;
import com.coloredsekai.dashboard.application.port.out.PlannerHighlightRepository;
import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.PlannerHighlight;
import com.coloredsekai.dashboard.domain.PlannerTask;
import com.coloredsekai.dashboard.domain.PlannerWeek;
import com.coloredsekai.dashboard.domain.WeekPlan;

public class PlannerService implements PlannerUseCase {

    private final PlannerTaskRepository taskRepository;
    private final PlannerHighlightRepository highlightRepository;

    private final Clock clock;

    public PlannerService(
            PlannerTaskRepository taskRepository, PlannerHighlightRepository highlightRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.highlightRepository = highlightRepository;
        this.clock = clock;
    }

    @Override
    public WeekPlan week(LocalDate weekStart) {
        LocalDate monday = PlannerWeek.requireMonday(weekStart);
        return new WeekPlan(taskRepository.findByWeek(monday), highlightRepository.findByWeek(monday));
    }

    @Override
    public UUID addTask(LocalDate weekStart, PlannerDay day, String label) {
        PlannerWeek.requireMonday(weekStart);
        int position = taskRepository.nextPosition(weekStart, day);
        PlannerTask task = new PlannerTask(UUID.randomUUID(), weekStart, day, label, false, position, clock.instant());
        taskRepository.save(task);
        return task.id();
    }

    @Override
    public void updateTask(UUID id, String label, boolean done) {
        PlannerTask existing = findTask(id);
        taskRepository.save(
                new PlannerTask(id, existing.weekStart(), existing.day(), label, done, existing.position(), existing.createdAt()));
    }

    @Override
    public void deleteTask(UUID id) {
        findTask(id);
        taskRepository.delete(id);
    }

    @Override
    public UUID addHighlight(LocalDate weekStart, PlannerDay day, String emoji, String text) {
        PlannerWeek.requireMonday(weekStart);
        int position = highlightRepository.nextPosition(weekStart, day);
        PlannerHighlight highlight = new PlannerHighlight(UUID.randomUUID(), weekStart, day, emoji, text, position);
        highlightRepository.save(highlight);
        return highlight.id();
    }

    @Override
    public void updateHighlight(UUID id, String emoji, String text) {
        PlannerHighlight existing = findHighlight(id);
        highlightRepository.save(
                new PlannerHighlight(id, existing.weekStart(), existing.day(), emoji, text, existing.position()));
    }

    @Override
    public void deleteHighlight(UUID id) {
        findHighlight(id);
        highlightRepository.delete(id);
    }

    private PlannerTask findTask(UUID id) {
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Planner task", id));
    }

    private PlannerHighlight findHighlight(UUID id) {
        return highlightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Planner highlight", id));
    }
}
