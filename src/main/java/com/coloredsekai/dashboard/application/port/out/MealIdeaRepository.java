package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.MealIdea;

public interface MealIdeaRepository {

    // Creates the idea if its id is unknown, updates it otherwise (upsert)
    void save(MealIdea mealIdea);

    Optional<MealIdea> findById(UUID id);

    // Sorted by position
    List<MealIdea> findAll();

    int nextPosition();

    void delete(UUID id);
}
