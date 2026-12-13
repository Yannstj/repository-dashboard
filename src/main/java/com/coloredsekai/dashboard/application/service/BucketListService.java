package com.coloredsekai.dashboard.application.service;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.BucketListUseCase;
import com.coloredsekai.dashboard.application.port.out.BucketListItemRepository;
import com.coloredsekai.dashboard.domain.BucketListItem;

public class BucketListService implements BucketListUseCase {

    private final BucketListItemRepository bucketListItemRepository;

    public BucketListService(BucketListItemRepository bucketListItemRepository) {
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
