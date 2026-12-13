package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.MealIdea;
import com.coloredsekai.dashboard.domain.MealType;

public interface MealPlanUseCase {

    List<MealIdea> list();

    // Ajoutée en fin de liste
    UUID create(MealType type, String name);

    // Le type d'un repas ne change pas : on le supprime et on en crée un autre
    void update(UUID id, String name);

    void delete(UUID id);
}
