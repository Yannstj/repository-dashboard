package com.coloredsekai.dashboard.application.service;

import java.util.Arrays;
import java.util.List;

import com.coloredsekai.dashboard.application.port.in.WorkoutRoutineUseCase;
import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.domain.WeekDay;
import com.coloredsekai.dashboard.domain.WorkoutDay;

public class WorkoutRoutineService implements WorkoutRoutineUseCase {

    private final WorkoutDayRepository workoutDayRepository;

    public WorkoutRoutineService(WorkoutDayRepository workoutDayRepository) {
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
