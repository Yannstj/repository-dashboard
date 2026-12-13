package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.journal.JournalEntry;

public interface JournalEntryUseCase {

    // Newest first
    List<JournalEntry> list();

    JournalEntry get(UUID id);

    UUID create(String title, String content);

    void update(UUID id, String title, String content);

    void delete(UUID id);
}
