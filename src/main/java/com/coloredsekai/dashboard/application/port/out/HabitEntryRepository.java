package com.coloredsekai.dashboard.application.port.out;

import java.time.YearMonth;
import java.util.List;

import com.coloredsekai.dashboard.domain.HabitEntry;

public interface HabitEntryRepository {

    // Une seule entrée par habitude et par jour : crée la ligne ou remplace celle qui existe (upsert)
    void save(HabitEntry entry);

    // Entrées de tous les jours du mois, triées par date
    List<HabitEntry> findByMonth(YearMonth month);
}
