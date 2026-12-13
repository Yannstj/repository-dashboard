package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.MealIdea;

public interface MealIdeaRepository {

    // Crée l'idée si son id est inconnu, la met à jour sinon (upsert)
    void save(MealIdea mealIdea);

    Optional<MealIdea> findById(UUID id);

    // Triées par position
    List<MealIdea> findAll();

    int nextPosition();

    void delete(UUID id);
}
