package com.coloredsekai.dashboard.application.service.media;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.ReadingListItemUseCase;
import com.coloredsekai.dashboard.application.port.out.ReadingListItemRepository;
import com.coloredsekai.dashboard.domain.media.ReadingList;
import com.coloredsekai.dashboard.domain.media.ReadingListItem;

public class ReadingListItemService implements ReadingListItemUseCase {

    private final ReadingListItemRepository readingListItemRepository;

    public ReadingListItemService(ReadingListItemRepository readingListItemRepository) {
        this.readingListItemRepository = readingListItemRepository;
    }

    @Override
    public List<ReadingListItem> list() {
        return readingListItemRepository.findAll();
    }

    @Override
    public UUID create(ReadingList list, String emoji, String text) {
        ReadingListItem item =
                new ReadingListItem(UUID.randomUUID(), list, emoji, text, readingListItemRepository.nextPosition());
        readingListItemRepository.save(item);
        return item.id();
    }

    @Override
    public void update(UUID id, String emoji, String text) {
        ReadingListItem existing = find(id);
        readingListItemRepository.save(new ReadingListItem(id, existing.list(), emoji, text, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        readingListItemRepository.delete(id);
    }

    private ReadingListItem find(UUID id) {
        return readingListItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reading list item", id));
    }
}
