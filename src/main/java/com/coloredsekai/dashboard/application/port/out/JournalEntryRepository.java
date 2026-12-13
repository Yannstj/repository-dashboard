package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.journal.JournalEntry;

public interface JournalEntryRepository {

    // Creates the page if its id is unknown, updates it otherwise (upsert)
    void save(JournalEntry entry);

    Optional<JournalEntry> findById(UUID id);

    // Sorted from newest to oldest
    List<JournalEntry> findAll();

    void delete(UUID id);
}
