package com.coloredsekai.dashboard.application.service.journal;

import com.coloredsekai.dashboard.application.port.in.NoteToSelfUseCase;
import com.coloredsekai.dashboard.application.port.out.NoteToSelfRepository;
import com.coloredsekai.dashboard.domain.journal.NoteToSelf;

public class NoteToSelfService implements NoteToSelfUseCase {

    private final NoteToSelfRepository noteToSelfRepository;

    public NoteToSelfService(NoteToSelfRepository noteToSelfRepository) {
        this.noteToSelfRepository = noteToSelfRepository;
    }

    @Override
    public NoteToSelf get() {
        return noteToSelfRepository.find().orElseGet(NoteToSelf::empty);
    }

    @Override
    public void save(String content) {
        noteToSelfRepository.save(new NoteToSelf(content));
    }
}
