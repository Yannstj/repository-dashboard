package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.ReadingList;
import com.coloredsekai.dashboard.domain.ReadingListItem;

public interface ReadingListUseCase {

    List<ReadingListItem> list();

    // Added at the end of the list
    UUID create(ReadingList list, String emoji, String text);

    // A row's list does not change: delete it and create another
    void update(UUID id, String emoji, String text);

    void delete(UUID id);
}
