package com.coloredsekai.dashboard.application.service.goal;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.GoalUseCase;
import com.coloredsekai.dashboard.application.port.out.GoalRepository;
import com.coloredsekai.dashboard.domain.goal.Goal;
import com.coloredsekai.dashboard.domain.goal.GoalHorizon;
import com.coloredsekai.dashboard.domain.goal.GoalStatus;

public class GoalService implements GoalUseCase {

    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    @Override
    public List<Goal> list() {
        return goalRepository.findAll();
    }

    @Override
    public UUID create(GoalHorizon horizon, String emoji, String title, String imageUrl, GoalStatus status) {
        Goal goal = new Goal(UUID.randomUUID(), horizon, emoji, title, imageUrl, status, goalRepository.nextPosition());
        goalRepository.save(goal);
        return goal.id();
    }

    @Override
    public void update(
            UUID id, GoalHorizon horizon, String emoji, String title, String imageUrl, GoalStatus status) {
        Goal existing = find(id);
        goalRepository.save(new Goal(id, horizon, emoji, title, imageUrl, status, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        goalRepository.delete(id);
    }

    private Goal find(UUID id) {
        return goalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Goal", id));
    }
}
