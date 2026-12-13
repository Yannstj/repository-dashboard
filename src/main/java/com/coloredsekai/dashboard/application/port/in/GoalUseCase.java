package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.goal.Goal;
import com.coloredsekai.dashboard.domain.goal.GoalHorizon;
import com.coloredsekai.dashboard.domain.goal.GoalStatus;

public interface GoalUseCase {

    List<Goal> list();

    // Added at the end of the list
    UUID create(GoalHorizon horizon, String emoji, String title, String imageUrl, GoalStatus status);

    void update(UUID id, GoalHorizon horizon, String emoji, String title, String imageUrl, GoalStatus status);

    void delete(UUID id);
}
