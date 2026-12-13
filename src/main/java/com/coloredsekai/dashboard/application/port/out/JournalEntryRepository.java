package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.JournalEntry;

public interface JournalEntryRepository {

    // Crée la page si son id est inconnu, la met à jour sinon (upsert)
    void save(JournalEntry entry);

    Optional<JournalEntry> findById(UUID id);

    // Triées de la plus récente à la plus ancienne
    List<JournalEntry> findAll();

    void delete(UUID id);
}
