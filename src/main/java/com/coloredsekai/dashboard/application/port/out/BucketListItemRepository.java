package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.BucketListItem;

public interface BucketListItemRepository {

    // Creates the item if its id is unknown, updates it otherwise (upsert)
    void save(BucketListItem item);

    Optional<BucketListItem> findById(UUID id);

    // Sorted by ascending position
    List<BucketListItem> findAll();

    // Position that places a new item at the end of the list
    int nextPosition();

    void delete(UUID id);
}
