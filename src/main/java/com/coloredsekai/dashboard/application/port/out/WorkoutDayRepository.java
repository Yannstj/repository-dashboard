package com.coloredsekai.dashboard.application.port.out;

import java.util.List;

import com.coloredsekai.dashboard.domain.WorkoutDay;

public interface WorkoutDayRepository {

    // Seulement les jours déjà enregistrés
    List<WorkoutDay> findAll();

    // Crée le jour s'il n'existe pas, le remplace sinon (upsert)
    void save(WorkoutDay workoutDay);
}
