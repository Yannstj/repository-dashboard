package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.ReadingListItem;

public interface ReadingListItemRepository {

    // Creates the row if its id is unknown, updates it otherwise (upsert)
    void save(ReadingListItem item);

    Optional<ReadingListItem> findById(UUID id);

    // Sorted by position
    List<ReadingListItem> findAll();

    int nextPosition();

    void delete(UUID id);
}
