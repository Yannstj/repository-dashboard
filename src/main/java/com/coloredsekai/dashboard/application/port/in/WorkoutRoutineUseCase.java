package com.coloredsekai.dashboard.application.port.in;

import java.util.List;

import com.coloredsekai.dashboard.domain.WeekDay;
import com.coloredsekai.dashboard.domain.WorkoutDay;

public interface WorkoutRoutineUseCase {

    // Toujours les sept jours, du lundi au dimanche ; un jour jamais rempli est vide
    List<WorkoutDay> get();

    void save(WeekDay day, String emoji, String text);
}
