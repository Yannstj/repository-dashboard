package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.ReadingList;
import com.coloredsekai.dashboard.domain.ReadingListItem;

public interface ReadingListUseCase {

    List<ReadingListItem> list();

    // Ajoutée en fin de liste
    UUID create(ReadingList list, String emoji, String text);

    // La liste d'une ligne ne change pas : on la supprime et on en crée une autre
    void update(UUID id, String emoji, String text);

    void delete(UUID id);
}
