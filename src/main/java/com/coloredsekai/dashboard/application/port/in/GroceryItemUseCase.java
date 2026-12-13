package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.food.GroceryCategory;
import com.coloredsekai.dashboard.domain.food.GroceryItem;

public interface GroceryItemUseCase {

    List<GroceryItem> list();

    // Added at the end of the list, unchecked
    UUID create(GroceryCategory category, String label);

    // An item's category does not change: delete it and create another
    void update(UUID id, String label, boolean done);

    void delete(UUID id);
}
