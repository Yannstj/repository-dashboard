package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;

import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;

public interface HabitRepository {

    // Crée l'habitude si son id est inconnu, la met à jour sinon (upsert)
    void save(Habit habit);

    Optional<Habit> findById(HabitId id);

    // Habitudes non archivées, triées par position croissante
    List<Habit> findAllActive();

    boolean existsActiveWithPosition(int position);
}
