package com.coloredsekai.dashboard.application.service.journal;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.JournalEntryUseCase;
import com.coloredsekai.dashboard.application.port.out.JournalEntryRepository;
import com.coloredsekai.dashboard.domain.journal.JournalEntry;

public class JournalEntryService implements JournalEntryUseCase {

    private final JournalEntryRepository journalEntryRepository;
    private final Clock clock;

    public JournalEntryService(JournalEntryRepository journalEntryRepository, Clock clock) {
        this.journalEntryRepository = journalEntryRepository;
        this.clock = clock;
    }

    @Override
    public List<JournalEntry> list() {
        return journalEntryRepository.findAll();
    }

    @Override
    public JournalEntry get(UUID id) {
        return journalEntryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Journal entry", id));
    }

    @Override
    public UUID create(String title, String content) {
        Instant now = clock.instant();
        JournalEntry entry = new JournalEntry(UUID.randomUUID(), title, content, now, now);
        journalEntryRepository.save(entry);
        return entry.id();
    }

    @Override
    public void update(UUID id, String title, String content) {
        JournalEntry existing = get(id);
        journalEntryRepository.save(new JournalEntry(id, title, content, existing.createdAt(), clock.instant()));
    }

    @Override
    public void delete(UUID id) {
        get(id);
        journalEntryRepository.delete(id);
    }
}
