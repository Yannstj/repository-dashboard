package com.coloredsekai.dashboard.application.service.travel;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.BucketListItemUseCase;
import com.coloredsekai.dashboard.application.port.out.BucketListItemRepository;
import com.coloredsekai.dashboard.domain.travel.BucketListItem;

public class BucketListItemService implements BucketListItemUseCase {

    private final BucketListItemRepository bucketListItemRepository;

    public BucketListItemService(BucketListItemRepository bucketListItemRepository) {
        this.bucketListItemRepository = bucketListItemRepository;
    }

    @Override
    public List<BucketListItem> list() {
        return bucketListItemRepository.findAll();
    }

    @Override
    public UUID create(String label) {
        BucketListItem item =
                new BucketListItem(UUID.randomUUID(), label, false, bucketListItemRepository.nextPosition());
        bucketListItemRepository.save(item);
        return item.id();
    }

    @Override
    public void update(UUID id, String label, boolean done) {
        BucketListItem existing = find(id);
        bucketListItemRepository.save(new BucketListItem(id, label, done, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        bucketListItemRepository.delete(id);
    }

    private BucketListItem find(UUID id) {
        return bucketListItemRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bucket list item", id));
    }
}
