package com.coloredsekai.dashboard.application.service.workout;

import java.util.Arrays;
import java.util.List;

import com.coloredsekai.dashboard.application.port.in.WorkoutDayUseCase;
import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.domain.workout.WeekDay;
import com.coloredsekai.dashboard.domain.workout.WorkoutDay;

public class WorkoutDayService implements WorkoutDayUseCase {

    private final WorkoutDayRepository workoutDayRepository;

    public WorkoutDayService(WorkoutDayRepository workoutDayRepository) {
        this.workoutDayRepository = workoutDayRepository;
    }

    @Override
    public List<WorkoutDay> get() {
        List<WorkoutDay> saved = workoutDayRepository.findAll();
        return Arrays.stream(WeekDay.values())
                .map(day -> saved.stream()
                        .filter(workoutDay -> workoutDay.day() == day)
                        .findFirst()
                        .orElseGet(() -> WorkoutDay.empty(day)))
                .toList();
    }

    @Override
    public void save(WeekDay day, String emoji, String text) {
        workoutDayRepository.save(new WorkoutDay(day, emoji, text));
    }
}
