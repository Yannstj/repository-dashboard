package com.coloredsekai.dashboard.application.port.in;

import java.util.UUID;

public interface DeleteHabitUseCase {

    // Suppression définitive, historique compris (contrairement à l'archivage, qui garde les données)
    void delete(UUID habitId);
}
