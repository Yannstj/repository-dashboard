package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.GroceryItem;

public interface GroceryItemRepository {

    // Crée l'article si son id est inconnu, le met à jour sinon (upsert)
    void save(GroceryItem item);

    Optional<GroceryItem> findById(UUID id);

    // Triés par position
    List<GroceryItem> findAll();

    int nextPosition();

    void delete(UUID id);
}
