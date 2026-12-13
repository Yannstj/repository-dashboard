package com.coloredsekai.dashboard.application.service.food;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.GroceryItemUseCase;
import com.coloredsekai.dashboard.application.port.out.GroceryItemRepository;
import com.coloredsekai.dashboard.domain.food.GroceryCategory;
import com.coloredsekai.dashboard.domain.food.GroceryItem;

public class GroceryItemService implements GroceryItemUseCase {

    private final GroceryItemRepository groceryItemRepository;

    public GroceryItemService(GroceryItemRepository groceryItemRepository) {
        this.groceryItemRepository = groceryItemRepository;
    }

    @Override
    public List<GroceryItem> list() {
        return groceryItemRepository.findAll();
    }

    @Override
    public UUID create(GroceryCategory category, String label) {
        GroceryItem item =
                new GroceryItem(UUID.randomUUID(), category, label, false, groceryItemRepository.nextPosition());
        groceryItemRepository.save(item);
        return item.id();
    }

    @Override
    public void update(UUID id, String label, boolean done) {
        GroceryItem existing = find(id);
        groceryItemRepository.save(new GroceryItem(id, existing.category(), label, done, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        groceryItemRepository.delete(id);
    }

    private GroceryItem find(UUID id) {
        return groceryItemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Grocery item", id));
    }
}
