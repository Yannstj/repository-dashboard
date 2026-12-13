package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.JournalEntry;

public interface JournalUseCase {

    // Les plus récentes d'abord
    List<JournalEntry> list();

    JournalEntry get(UUID id);

    UUID create(String title, String content);

    void update(UUID id, String title, String content);

    void delete(UUID id);
}
