package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.GroceryItem;

public interface GroceryItemRepository {

    // Creates the item if its id is unknown, updates it otherwise (upsert)
    void save(GroceryItem item);

    Optional<GroceryItem> findById(UUID id);

    // Sorted by position
    List<GroceryItem> findAll();

    int nextPosition();

    void delete(UUID id);
}
