package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.BucketListItem;

public interface BucketListItemUseCase {

    List<BucketListItem> list();

    // Added at the end of the list
    UUID create(String label);

    void update(UUID id, String label, boolean done);

    void delete(UUID id);
}
