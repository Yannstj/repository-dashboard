package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.ReadingListItem;

public interface ReadingListItemRepository {

    // Crée la ligne si son id est inconnu, la met à jour sinon (upsert)
    void save(ReadingListItem item);

    Optional<ReadingListItem> findById(UUID id);

    // Triées par position
    List<ReadingListItem> findAll();

    int nextPosition();

    void delete(UUID id);
}
