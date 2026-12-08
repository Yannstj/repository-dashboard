package com.coloredsekai.dashboard.application.port.out;

import com.coloredsekai.dashboard.domain.HabitEntry;

public interface HabitEntryRepository {

    // Une seule entrée par habitude et par jour : crée la ligne ou remplace celle qui existe (upsert)
    void save(HabitEntry entry);
}
