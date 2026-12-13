package com.coloredsekai.dashboard.application.port.out;

import java.util.List;

import com.coloredsekai.dashboard.domain.workout.WorkoutDay;

public interface WorkoutDayRepository {

    // Only the days already saved
    List<WorkoutDay> findAll();

    // Creates the day if it does not exist, replaces it otherwise (upsert)
    void save(WorkoutDay workoutDay);
}
