package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.MealIdea;
import com.coloredsekai.dashboard.domain.food.MealType;

public interface MealIdeaUseCase {

    List<MealIdea> list();

    // Added at the end of the list
    UUID create(MealType type, String name);

    // A meal's type does not change: delete it and create another
    void update(UUID id, String name);

    void delete(UUID id);
}
