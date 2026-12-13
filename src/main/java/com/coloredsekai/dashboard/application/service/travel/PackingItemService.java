package com.coloredsekai.dashboard.application.service.travel;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.PackingItemUseCase;
import com.coloredsekai.dashboard.application.port.out.PackingItemRepository;
import com.coloredsekai.dashboard.domain.travel.PackingItem;

public class PackingItemService implements PackingItemUseCase {

    private final PackingItemRepository packingItemRepository;

    public PackingItemService(PackingItemRepository packingItemRepository) {
        this.packingItemRepository = packingItemRepository;
    }

    @Override
    public List<PackingItem> list() {
        return packingItemRepository.findAll();
    }

    @Override
    public UUID create(String label, String notes) {
        PackingItem item =
                new PackingItem(UUID.randomUUID(), label, notes, false, packingItemRepository.nextPosition());
        packingItemRepository.save(item);
        return item.id();
    }

    @Override
    public void update(UUID id, String label, String notes, boolean done) {
        PackingItem existing = find(id);
        packingItemRepository.save(new PackingItem(id, label, notes, done, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        packingItemRepository.delete(id);
    }

    private PackingItem find(UUID id) {
        return packingItemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Packing item", id));
    }
}
