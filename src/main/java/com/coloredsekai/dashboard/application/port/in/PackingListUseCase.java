package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.PackingItem;

public interface PackingListUseCase {

    List<PackingItem> list();

    // Added at the end of the list
    UUID create(String label, String notes);

    void update(UUID id, String label, String notes, boolean done);

    void delete(UUID id);
}
