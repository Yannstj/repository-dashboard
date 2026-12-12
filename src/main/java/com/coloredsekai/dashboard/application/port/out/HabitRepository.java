package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;

import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitCategory;
import com.coloredsekai.dashboard.domain.HabitId;

public interface HabitRepository {

    // Crée l'habitude si son id est inconnu, la met à jour sinon (upsert)
    void save(Habit habit);

    Optional<Habit> findById(HabitId id);

    // Supprime l'habitude et, en cascade, toutes ses entrées
    void delete(HabitId id);

    // Habitudes non archivées d'une catégorie, triées par position croissante
    List<Habit> findAllActive(HabitCategory category);

    // La position est unique par catégorie parmi les habitudes actives
    boolean existsActiveWithPosition(int position, HabitCategory category);
}
